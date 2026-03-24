package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class WillowVinesBlock extends Block implements BonemealableBlock {

    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private static final int MAX_GRADIENT = 6;
    public static final IntegerProperty GRADIENT = IntegerProperty.create("gradient", 1, MAX_GRADIENT);
    public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    public static final MapCodec<WillowVinesBlock> CODEC = simpleCodec(WillowVinesBlock::new);

    @Override
    protected MapCodec<? extends WillowVinesBlock> codec() {
        return CODEC;
    }

    public WillowVinesBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(BOTTOM, true).setValue(GRADIENT, 1));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos abovePos = context.getClickedPos().above();
        BlockPos belowPos = context.getClickedPos().below();
        BlockState aboveBlock = context.getLevel().getBlockState(abovePos);
        BlockState belowBlock = context.getLevel().getBlockState(belowPos);
        boolean shouldEnd = !belowBlock.is(this);
        int gradient = aboveBlock.is(this)
                ? Math.min(aboveBlock.getValue(GRADIENT) + 1, MAX_GRADIENT)
                : 1;
        return defaultBlockState().setValue(GRADIENT, gradient).setValue(BOTTOM, shouldEnd);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
                                     net.minecraft.world.level.ScheduledTickAccess tickAccess, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            tickAccess.scheduleTick(pos, this, 1);
        }
        int gradient = 1;
        BlockState aboveState = level.getBlockState(pos.above());
        if (aboveState.hasProperty(GRADIENT)) {
            gradient = Math.min(aboveState.getValue(GRADIENT) + 1, MAX_GRADIENT);
        }
        boolean shouldEnd = !level.getBlockState(pos.below()).is(this);
        return state.setValue(GRADIENT, gradient).setValue(BOTTOM, shouldEnd);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        return aboveState.is(this)
                || aboveState.isFaceSturdy(level, above, Direction.DOWN)
                || aboveState.getBlock() instanceof LeavesBlock
                || Block.canSupportCenter(level, above, Direction.DOWN);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GRADIENT, BOTTOM);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        while (level.getBlockState(pos.below()).is(this)) {
            pos = pos.below();
        }
        if (level.getBlockState(pos.below()).isAir()) {
            int gradient = Math.min(state.getValue(GRADIENT), MAX_GRADIENT);
            level.setBlock(pos.below(), state.setValue(GRADIENT, gradient).setValue(BOTTOM, true), 2);
            if (level.getBlockState(pos.below(2)).isAir() && random.nextFloat() < 0.2f) {
                level.setBlock(pos.below(2), state.setValue(GRADIENT, gradient).setValue(BOTTOM, true), 2);
            }
        }
    }
}