package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TVBlock extends FurnitureBlock {

    public static final IntegerProperty CHANNEL = IntegerProperty.create("channel", 0, 4);

    public TVBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.registerDefaultState(this.defaultBlockState().setValue(CHANNEL, 0));
    }

    @Override
    protected MapCodec<? extends FurnitureBlock> codec() {
        return simpleCodec(p -> new TVBlock(p, Block.box(0, 0, 0, 16, 16, 16)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            int next = (state.getValue(CHANNEL) + 1) % 5;
            level.setBlock(pos, state.setValue(CHANNEL, next), 3);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(CHANNEL);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CHANNEL);
    }
}