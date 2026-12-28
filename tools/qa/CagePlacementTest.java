package dev.parapet.qa;

import dev.parapet.Parapet;
import dev.parapet.ParapetFurniture;
import dev.parapet.block.ParrotCageBlock;
import dev.parapet.cage.CageBirdCargo;
import dev.parapet.cage.CageDecorations;
import dev.parapet.cage.CageFittingsBlockEntity;
import dev.parapet.cage.CageRoost;
import dev.parapet.entity.PetParrotEntity;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Separate Fabric client test mod. Runs in a disposable singleplayer world. */
public final class CagePlacementTest implements FabricClientGameTest {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private static final List<ParrotCageBlock> CAGES = List.of(ParapetFurniture.PARROT_CAGE,
        ParapetFurniture.LARGE_PARROT_CAGE, ParapetFurniture.DELUXE_PARROT_CAGE,
        ParapetFurniture.SUPER_DELUXE_PARROT_CAGE, ParapetFurniture.GIANT_PARROT_CAGE);

    private enum Case { EMPTY, EAST, WEST, SOUTH, BIRD, DROP, BLOCKED, MOB, GRASS, CANCEL, PART, BREAK, CANCEL_BIRD }

    private static String inspect(Level level, BlockPos root, ParrotCageBlock cage, ItemStack held) {
        var state = level.getBlockState(root);
        return (state.is(cage) ? "cage/" + cage.complete(level, root, state.getValue(ParrotCageBlock.FACING)) :
            state.getBlock().toString()) + " count=" + held.getCount() + " cargo=" + CageBirdCargo.isOccupied(held);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var conn = world.getConnection();
            var server = world.getServer();
            conn.waitForChunksDownload();
            var start = server.computeOnServer(s -> conn.getServerPlayer().blockPosition().atY(180));
            int failures = 0;
            int index = 0;
            for (Case type : Case.values()) {
                for (var cage : CAGES) {
                    if (type.ordinal() > Case.BIRD.ordinal() && cage != ParapetFurniture.DELUXE_PARROT_CAGE) continue;
                    Direction facing = switch (type) {
                        case EAST -> Direction.EAST;
                        case WEST -> Direction.WEST;
                        case SOUTH -> Direction.SOUTH;
                        default -> Direction.NORTH;
                    };
                    var root = start.offset((index % 6) * 7, 0, index / 6 * 7);
                    var stand = Vec3.atBottomCenterOf(root.relative(facing, 3));
                    index++;
                    server.runOnServer(s -> {
                        var level = conn.getServerLevel();
                        var p = conn.getServerPlayer();
                        for (var pos : BlockPos.betweenClosed(root.offset(-3, -1, -3), root.offset(3, -1, 3))) {
                            level.setBlockAndUpdate(pos.immutable(), Blocks.STONE.defaultBlockState());
                        }
                        p.setGameMode(GameType.SURVIVAL);
                        p.teleportTo(level, stand.x, stand.y, stand.z, Set.of(), facing.getOpposite().toYRot(), 30, false);
                        var stack = new ItemStack(cage, type == Case.EMPTY ? 2 : 1);
                        boolean carried = type == Case.BIRD || type == Case.CANCEL_BIRD;
                        if (carried) CageDecorations.pack(stack, List.of(new ItemStack(ParapetFurniture.HANGING_BELL)));
                        p.setItemInHand(HAND, stack);
                        if (carried || type == Case.MOB) {
                            var bird = Parapet.BUDGERIGAR.create(level, EntitySpawnReason.COMMAND);
                            bird.tame(p);
                            bird.setNoAi(true);
                            bird.snapTo(Vec3.atBottomCenterOf(root));
                            level.addFreshEntity(bird);
                            if (carried) {
                                CageBirdCargo.capture(level, p, HAND, bird, cage);
                                if (!CageBirdCargo.isOccupied(p.getMainHandItem())) throw new AssertionError("Capture failed");
                            }
                        }
                        if (type == Case.DROP) {
                            var drop = new ItemEntity(level, root.getX()+.5, root.getY()+.25, root.getZ()+.5,
                                new ItemStack(Items.WHEAT_SEEDS), 0, 0, 0);
                            drop.setPickUpDelay(400);
                            level.addFreshEntity(drop);
                        }
                        if (type == Case.BLOCKED) level.setBlockAndUpdate(root.offset(2,1,1), Blocks.STONE.defaultBlockState());
                        if (type == Case.CANCEL || type == Case.CANCEL_BIRD || type == Case.PART || type == Case.BREAK) {
                            if (type == Case.PART) level.setBlockAndUpdate(root.below(2), Blocks.GOLD_BLOCK.defaultBlockState());
                            if (type == Case.BREAK) level.setBlockAndUpdate(root.below(2), Blocks.IRON_BLOCK.defaultBlockState());
                            level.setBlockAndUpdate(root.below(), ReactiveFloor.INSTANCE.defaultBlockState());
                        }
                        if (type == Case.GRASS) {
                            level.setBlockAndUpdate(root.below(), Blocks.DIRT.defaultBlockState());
                            level.setBlockAndUpdate(root, Blocks.SHORT_GRASS.defaultBlockState());
                        }
                    });
                    context.waitTicks(8);
                    conn.waitForClientboundPackets();
                    context.waitFor(m -> m.player.getMainHandItem().is(cage.asItem()) && !m.level.getBlockState(root.below()).isAir(), 100);
                    var hit = new BlockHitResult(Vec3.atBottomCenterOf(root), Direction.UP,
                        type == Case.GRASS ? root : root.below(), false);
                    var action = context.computeOnClient(m -> m.gameMode.useItemOn(m.player, HAND, hit));
                    conn.waitForServerboundPackets();
                    context.waitTicks(12);
                    conn.waitForClientboundPackets();
                    String client = context.computeOnClient(m -> inspect(m.level, root, cage, m.player.getMainHandItem()));
                    String actual = server.computeOnServer(s -> inspect(conn.getServerLevel(), root, cage, conn.getServerPlayer().getMainHandItem()));
                    boolean blocked = type == Case.BLOCKED || type == Case.MOB || type == Case.CANCEL || type == Case.CANCEL_BIRD
                        || type == Case.PART || type == Case.BREAK;
                    boolean ok = actual.equals(client) && (blocked ? actual.equals("Block{minecraft:air} count=1 cargo=" + (type == Case.CANCEL_BIRD)) :
                        actual.equals("cage/true count=" + (type == Case.EMPTY ? 1 : 0) + " cargo=false"));
                    if (type == Case.BIRD) ok &= server.computeOnServer(s -> CageRoost.occupantAt(conn.getServerLevel(), root) != null
                        && conn.getServerLevel().getBlockEntity(root) instanceof CageFittingsBlockEntity fittings && fittings.fittings().size() == 1);
                    if (!blocked) ok &= server.computeOnServer(s -> cage.complete(conn.getServerLevel(), root, facing));
                    if (blocked) ok &= server.computeOnServer(s -> {
                        var level = conn.getServerLevel();
                        for (var pos : BlockPos.betweenClosed(root, root.offset(2, 2, 1))) {
                            if (level.getBlockState(pos).is(cage)) return false;
                        }
                        return (type != Case.PART || level.getBlockState(root.above()).is(Blocks.GOLD_BLOCK))
                            && level.getEntitiesOfClass(ItemEntity.class, new AABB(root).inflate(3)).isEmpty();
                    });
                    if (type == Case.CANCEL_BIRD) {
                        ok &= server.computeOnServer(s -> conn.getServerLevel().getEntitiesOfClass(
                            PetParrotEntity.class, new AABB(root).inflate(3)).isEmpty());
                        server.runOnServer(s -> conn.getServerLevel().setBlockAndUpdate(root.below(), Blocks.STONE.defaultBlockState()));
                        context.waitTicks(5);
                        context.runOnClient(m -> m.gameMode.useItemOn(m.player, HAND, hit));
                        conn.waitForServerboundPackets();
                        context.waitTicks(20);
                        ok &= server.computeOnServer(s -> {
                            var level = conn.getServerLevel();
                            return cage.complete(level, root, facing) && conn.getServerPlayer().getMainHandItem().isEmpty()
                                && CageRoost.occupantAt(level, root) != null
                                && level.getEntitiesOfClass(PetParrotEntity.class, new AABB(root).inflate(3)).size() == 1
                                && level.getBlockEntity(root) instanceof CageFittingsBlockEntity store && store.fittings().size() == 1;
                        });
                    }
                    if (!ok) failures++;
                    System.out.println("CAGE_CHECK " + cage.size() + " " + type + " " + action + " client=" + client + " server=" + actual + " ok=" + ok);
                    if (type == Case.EMPTY && cage == ParapetFurniture.DELUXE_PARROT_CAGE) {
                        conn.waitForChunksRender();
                        context.takeScreenshot("deluxe");
                    }
                    if (type == Case.EMPTY) {
                        server.runOnServer(s -> {
                            var level = conn.getServerLevel();
                            level.destroyBlock(root.above(cage.size().height - 1), true);
                            var items = level.getEntitiesOfClass(ItemEntity.class, new AABB(root).inflate(3));
                            if (!level.getBlockState(root).isAir() || items.size() != 1
                                || !items.getFirst().getItem().is(cage.asItem()) || items.getFirst().getItem().getCount() != 1) {
                                throw new AssertionError("Expected one shell after breaking " + cage.size());
                            }
                        });
                    }
                }
            }
            FlockPreview.capture(context, world, start.offset(0, 10, -7));
            if (failures > 0) throw new AssertionError("Unexpected cage results: " + failures);
        }
    }
}
