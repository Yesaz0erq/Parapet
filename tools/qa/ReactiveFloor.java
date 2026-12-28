package dev.parapet.qa;

import dev.parapet.block.ParrotCageBlock;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;

/** Simulate a server-side build restriction that clears a cell on the first neighbour update. */
public final class ReactiveFloor implements ModInitializer {
    public static Block INSTANCE;

    @Override
    public void onInitialize() {
        var key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("parapet_test", "floor"));
        INSTANCE = Registry.register(BuiltInRegistries.BLOCK, key, new Block(Block.Properties.of().setId(key)) {
            @Override
            protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block changed,
                                           Orientation orientation, boolean moved) {
                if (!level.isClientSide() && level.getBlockState(pos.above()).getBlock() instanceof ParrotCageBlock) {
                    BlockPos root = pos.above();
                    if (level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK)) {
                        level.setBlock(root.above(), Blocks.GOLD_BLOCK.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
                    } else if (level.getBlockState(pos.below()).is(Blocks.IRON_BLOCK)) {
                        level.destroyBlock(root.above(), true);
                    } else {
                        level.setBlockAndUpdate(root, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        });
    }
}
