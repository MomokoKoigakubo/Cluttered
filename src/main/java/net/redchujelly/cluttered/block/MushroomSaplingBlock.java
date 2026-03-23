package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MushroomSaplingBlock extends SaplingBlock {

    protected static final VoxelShape SHAPE = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 6.0D, 11.0D);

    public MushroomSaplingBlock(TreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.MUSHROOM_GROW_BLOCK)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.SOUL_SOIL)
                || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (mushroomGrowOkay(level, pos)) {
            if (random.nextInt(25) == 0) {
                int i = 5;

                for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
                    if (level.getBlockState(checkPos).is(this)) {
                        --i;
                        if (i <= 0) return;
                    }
                }

                BlockPos spreadPos = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);

                for (int k = 0; k < 4; ++k) {
                    if (level.isEmptyBlock(spreadPos) && mushroomGrowOkay(level, spreadPos)) {
                        pos = spreadPos;
                    }
                    spreadPos = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
                }

                if (level.isEmptyBlock(spreadPos) && mushroomGrowOkay(level, spreadPos)) {
                    level.setBlock(spreadPos, state, 2);
                }
            }
        }
    }

    private boolean mushroomGrowOkay(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (belowState.is(BlockTags.MUSHROOM_GROW_BLOCK)) return true;
        return level.getRawBrightness(pos, 0) < 13 && belowState.isFaceSturdy(level, below, Direction.UP);
    }
}