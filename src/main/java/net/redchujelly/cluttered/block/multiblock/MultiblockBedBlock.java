package net.redchujelly.cluttered.block.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class MultiblockBedBlock extends MultiblockBlock {

    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private static final VoxelShape BED_SHAPE = Block.box(0, 0, 0, 16, 9, 16);

    @Override
    public boolean isPossibleToRespawnInThis(BlockState state) {
        return true;
    }

    public MultiblockBedBlock(Properties properties, int maxPart, int[][][] shape,
                              Map<Integer, VoxelShape> partShapes) {
        super(properties, maxPart, shape, partShapes);
        this.registerDefaultState(this.defaultBlockState().setValue(OCCUPIED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BED_SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
        }

        if (!level.dimensionType().bedWorks()) {
            level.removeBlock(pos, false);
            level.explode(null, level.damageSources().badRespawnPointExplosion(pos.getCenter()),
                    null, pos.getCenter(), 5.0f, true,
                    Level.ExplosionInteraction.BLOCK);
            return InteractionResult.SUCCESS;
        }


        int clickedPart = state.getValue(getPartProp());
        Direction facing = state.getValue(FACING);
        BlockPos sleepPos = pos;
        BlockState sleepState = state;


        int maxPart = getMaxPart();
        if (maxPart == 6) {
            if (clickedPart <= 2) {
                sleepPos = pos.relative(facing, 2);
            } else if (clickedPart <= 4) {
                sleepPos = pos.relative(facing, 1);
            }
        } else if (maxPart == 2) {
            if (clickedPart == 1) {
                int xOff = getXOffset(facing, 0, 1);
                int zOff = getZOffset(facing, 0, 1);
                sleepPos = new BlockPos(pos.getX() + xOff, pos.getY(), pos.getZ() + zOff);
            }
        }

        sleepState = level.getBlockState(sleepPos);
        if (!sleepState.is(this)) {
            return InteractionResult.CONSUME;
        }

        if (sleepState.getValue(OCCUPIED)) {
            player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
            return InteractionResult.SUCCESS;
        }

        player.startSleepInBed(sleepPos).ifLeft(problem -> {
            player.displayClientMessage(problem.getMessage(), true);
        });

        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.setRespawnPosition(level.dimension(), sleepPos, player.getYRot(), true, false);
            net.redchujelly.cluttered.ClutteredMod.LOGGER.info("[Cluttered] Set forced respawn at {} dim={} forced={}",
                sleepPos, level.dimension().location(), serverPlayer.isRespawnForced());
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OCCUPIED);
    }
}