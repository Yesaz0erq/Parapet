package dev.parapet.qa;

import dev.parapet.Parapet;
import dev.parapet.entity.CompanionParrotSpecies;
import dev.parapet.entity.MacawSpecies;
import dev.parapet.entity.PetParrotEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

final class FlockPreview {
    private static void fill(ServerLevel level, BlockPos p, int x, int y, int z, int dx, int dy, int dz, Block block) {
        for (var pos : BlockPos.betweenClosed(p.offset(x,y,z), p.offset(x+dx-1,y+dy-1,z+dz-1))) {
            level.setBlock(pos.immutable(), block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static PetParrotEntity bird(ServerLevel level, EntityType<? extends PetParrotEntity> type, BlockPos p,
                                        double x, double z, float yaw) {
        var bird = type.create(level, EntitySpawnReason.COMMAND);
        bird.setNoAi(true);
        bird.setPersistenceRequired();
        bird.snapTo(p.getX()+.5+x, p.getY(), p.getZ()+.5+z, yaw, 0);
        bird.setYHeadRot(yaw);
        bird.setYBodyRot(yaw);
        bird.setOnGround(true);
        if (!level.addFreshEntity(bird)) throw new AssertionError(type);
        return bird;
    }

    static void capture(ClientGameTestContext context, TestSingleplayerContext world, BlockPos p) {
        var conn = world.getConnection();
        var server = world.getServer();
        server.runOnServer(s -> {
            var level = conn.getServerLevel();
            fill(level,p,-9,-2,-9,19,1,17,Blocks.SMOOTH_SANDSTONE);
            fill(level,p,-9,-1,-9,19,1,5,Blocks.SMOOTH_SANDSTONE);
            fill(level,p,-6,-1,0,13,1,4,Blocks.STRIPPED_SPRUCE_LOG);
            fill(level,p,-8,-1,5,17,7,1,Blocks.WARPED_PLANKS);
            fill(level,p,-8,4,4,17,1,1,Blocks.SPRUCE_PLANKS);
            for (int sign : new int[]{-1,1}) {
                fill(level,p,sign*5,-1,3,1,6,1,Blocks.STRIPPED_SPRUCE_LOG);
                fill(level,p,sign*4,-1,2,1,2,2,Blocks.AZALEA_LEAVES);
                fill(level,p,sign*5,0,1,1,3,2,Blocks.FLOWERING_AZALEA_LEAVES);
                fill(level,p,sign*3,3,4,1,1,1,Blocks.LANTERN);
            }
            conn.getServerPlayer().teleportTo(level,p.getX()+.5,p.getY(),p.getZ()-6.5,Set.of(),0,4,false);
            conn.getServerPlayer().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
            bird(level,Parapet.MACAWS.get(MacawSpecies.BLUE_AND_YELLOW),p,2.29,.85,128);
            bird(level,Parapet.COCKATIEL,p,.62,-.1,-135);
            bird(level,Parapet.BUDGERIGAR,p,-.35,-.20,146);
            bird(level,Parapet.AFRICAN_GREY,p,-1.60,.21,-135);
            bird(level,Parapet.COMPANION_PARROTS.get(CompanionParrotSpecies.RAINBOW_LORIKEET),p,-2.96,.21,-120);
        });
        context.runOnClient(m -> { m.gui.hud.toggle(); m.options.fov().set(42); });
        conn.waitForChunksRender();
        context.waitTicks(28);
        context.runOnClient(m -> m.level.getEntitiesOfClass(PetParrotEntity.class, new AABB(p).inflate(7))
            .forEach(b -> b.setOnGround(true)));
        context.waitTicks(10);
        context.takeScreenshot("plumage");
        List<EntityType<? extends PetParrotEntity>> all = new ArrayList<>();
        all.addAll(List.of(Parapet.BUDGERIGAR, Parapet.COCKATIEL, Parapet.GREEN_CHEEK_CONURE, Parapet.LOVEBIRD,
            Parapet.MONK_PARAKEET, Parapet.CAIQUE, Parapet.SUN_CONURE, Parapet.ECLECTUS, Parapet.AFRICAN_GREY,
            Parapet.SULFUR_CRESTED_COCKATOO));
        all.addAll(Parapet.MACAWS.values());
        all.addAll(Parapet.COMPANION_PARROTS.values());
        AABB area = new AABB(p).inflate(7);
        for (int i = 0; i < all.size(); i += 4) {
            var group = all.subList(i, Math.min(i+4, all.size()));
            server.runOnServer(s -> {
                var level = conn.getServerLevel();
                level.getEntitiesOfClass(PetParrotEntity.class, area).forEach(PetParrotEntity::discard);
                for (int j = 0; j < group.size(); j++) bird(level,group.get(j),p,2.55-1.7*j,.7,j<2?140:-140);
            });
            context.waitFor(m -> m.level.getEntitiesOfClass(PetParrotEntity.class, area).stream()
                .map(b -> b.getType()).collect(java.util.stream.Collectors.toSet()).containsAll(group), 120);
            context.waitTicks(12);
            context.takeScreenshot("group_" + i);
        }
        System.out.println("PARAPET_CLIENT_BIRDS " + all.size());
        context.runOnClient(m -> { m.gui.hud.toggle(); m.options.fov().set(70); });
    }
}
