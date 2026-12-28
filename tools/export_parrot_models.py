"""Sync the bird projects' embedded PNGs, Java cubes and companion geometry.

Run after editing box geometry or painting in Blockbench. Keep the Java rigs'
bone names, pivots and rotations unchanged. The companion exporter also handles
changes to the companions' skeletons.
"""
import base64
import json
import re
import struct
from pathlib import Path

import export_companion_geometry as companions

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / "art"
JAVA = ROOT / "src/client/java/dev/parapet/client"
TEXTURES = ROOT / "src/main/resources/assets/parapet/textures/entity"
SHARED = {"cockatiel", "green_cheek_conure", "lovebird", "monk_parakeet"}


def java_cube(cube):
    if cube["mirror"]:
        raise ValueError("The Java rigs have no mirrored UVs")
    u, v = cube["uv"]
    values = [f"{float(n)}F" for n in cube["origin"] + cube["size"]]
    if cube["inflate"]:
        values.append(f"new CubeDeformation({cube['inflate']}F)")
    return f"\n                .texOffs({u}, {v}).addBox({', '.join(values)})"


def update_java(path, project):
    name = project["model_identifier"]
    if not re.fullmatch(r"[A-Za-z0-9_]+Model", name):
        raise ValueError(name)
    shared = path.stem in SHARED
    method = name[0].lower() + name[1:-5] if shared else "createBodyLayer"
    target = JAVA / ("ParrotShapes.java" if shared else name + ".java")
    text = target.read_text(encoding="utf-8")
    start = text.index(f"static LayerDefinition {method}()")
    end = text.index("\n    }", start)
    body = text[start:end]
    geometry = companions.convert(project)
    width, height = geometry["texture"]
    if f"LayerDefinition.create(mesh, {width}, {height})" not in body:
        raise ValueError(f"Unexpected atlas size in {target}")
    bones = {}

    def collect(bone):
        if bone["name"] in bones:
            raise ValueError(f"Duplicate bone in {path}")
        bones[bone["name"]] = bone
        for child in bone["children"]:
            collect(child)

    for root in geometry["bones"]:
        collect(root)

    def rebuild(match):
        bone = bones.pop(match["name"])
        if any(abs(a - b) > 0.0001 for a, b in zip(
                bone["pivot"] + bone["rotation"], [float(v) for v in match["pose"].replace("F", "").split(", ")] + [0]*3)):
            raise ValueError(f"{path} / {match['name']} moved. Update the Java rig first.")
        return match["before"] + "".join(map(java_cube, bone["cubes"])) + match["after"]

    body = re.sub(r'(?P<before>addOrReplaceChild\("(?P<name>\w+)", CubeListBuilder.create\(\))'
                  r'(?:\n +\.texOffs[^\n]+?)*(?P<after>,\n +PartPose.offset(?:AndRotation)?\((?P<pose>[^)]+)\))',
                  rebuild, body)
    if bones:
        raise ValueError(f"Missing Java bones for {path}: {list(bones)}")
    result = text[:start] + body + text[end:]
    if result != text:
        target.write_text(result, encoding="utf-8")


def main():
    files = sorted(path for path in ART.glob("*.bbmodel") if path.stem != "parrot_merchant")
    files += sorted(companions.SOURCE.glob("*.bbmodel"))
    textures = {}
    for path in files:
        data = json.loads(path.read_text(encoding="utf-8"))
        if path.parent == ART:
            update_java(path, data)
        folder = TEXTURES / ("macaw" if path.stem.startswith("macaw_") else path.stem)
        for texture in data["textures"]:
            name = texture["name"]
            if not re.fullmatch(r"[a-z0-9_]+\.png", name) or folder / name in textures:
                raise ValueError(f"Unexpected texture {name} in {path}")
            payload = base64.b64decode(texture["source"].removeprefix("data:image/png;base64,"), validate=True)
            size = data["resolution"]
            if not payload.startswith(b"\x89PNG\r\n\x1a\n") or struct.unpack(">II", payload[16:24]) != (size["width"], size["height"]):
                raise ValueError(f"Invalid PNG or UV scale for {name} in {path}")
            textures[folder / name] = payload
    companions.main()
    for target, png in textures.items():
        if not target.exists() or target.read_bytes() != png:
            target.write_bytes(png)
    print(f"Exported {len(files)} models and {len(textures)} textures.")


if __name__ == "__main__":
    main()
