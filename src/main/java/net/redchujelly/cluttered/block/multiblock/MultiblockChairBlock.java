package net.redchujelly.cluttered.block.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.redchujelly.cluttered.entity.ChairEntity;
import net.redchujelly.cluttered.registry.ModEntities;

import java.util.List;
import java.util.Map;

public class MultiblockChairBlock extends MultiblockBlock {

    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private final float seatOffset;

    public MultiblockChairBlock(Properties properties, int maxPart, int[][][] shape,
                                Map<Integer, VoxelShape> partShapes, float seatOffset) {
        super(properties, maxPart, shape, partShapes);
        this.seatOffset = seatOffset;
        this.registerDefaultState(this.defaultBlockState().setValue(OCCUPIED, false));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (trySit(state, level, pos, player)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (trySit(state, level, pos, player)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private boolean trySit(BlockState state, Level level, BlockPos pos, Player player) {
        int part = state.getValue(getPartProp());
        Direction facing = state.getValue(FACING);
        BlockPos seatPos = pos;
        BlockState seatState = state;

        if (part != 1) {
            seatPos = getOtherHalfPos(pos, facing, part);
            seatState = level.getBlockState(seatPos);
            if (!seatState.is(this)) return false;
        }

        if (!seatState.getValue(OCCUPIED) && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                level.setBlock(seatPos, seatState.setValue(OCCUPIED, true), 2);
                BlockPos otherPos = getOtherHalfPos(seatPos, facing, 1);
                BlockState otherState = level.getBlockState(otherPos);
                if (otherState.is(this) && otherState.hasProperty(OCCUPIED)) {
                    level.setBlock(otherPos, otherState.setValue(OCCUPIED, true), 2);
                }

                float[] xzOffset = getSeatXZOffset(facing, 1);

                ChairEntity seat = new ChairEntity(ModEntities.CHAIR_ENTITY, level, seatPos);
                seat.setPos(
                        seatPos.getX() + 0.5 + xzOffset[0],
                        seatPos.getY() - 1 + seatOffset,
                        seatPos.getZ() + 0.5 + xzOffset[1]
                );
                level.addFreshEntity(seat);
                player.startRiding(seat);
            }
            return true;
        }
        return false;
    }

    private BlockPos getOtherHalfPos(BlockPos pos, Direction facing, int part) {
        return switch (facing) {
            case NORTH -> part == 1 ? pos.east() : pos.west();
            case EAST -> part == 1 ? pos.south() : pos.north();
            case SOUTH -> part == 1 ? pos.west() : pos.east();
            case WEST -> part == 1 ? pos.north() : pos.south();
            default -> pos;
        };
    }

    private float[] getSeatXZOffset(Direction facing, int part) {
        return switch (facing) {
            case NORTH -> part == 1 ? new float[]{0.5f, 0f} : new float[]{-0.5f, 0f};
            case EAST -> part == 1 ? new float[]{0f, 0.5f} : new float[]{0f, -0.5f};
            case SOUTH -> part == 1 ? new float[]{-0.5f, 0f} : new float[]{0.5f, 0f};
            case WEST -> part == 1 ? new float[]{0f, -0.5f} : new float[]{0f, 0.5f};
            default -> new float[]{0f, 0f};
        };
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
                         BlockState newState, boolean movedByPiston) {
        List<ChairEntity> chairs = level.getEntitiesOfClass(ChairEntity.class, new AABB(pos));
        for (ChairEntity chair : chairs) {
            chair.kill();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OCCUPIED);
    }
}