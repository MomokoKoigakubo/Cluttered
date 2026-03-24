package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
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

public class ChairBlock extends FurnitureBlock {

    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private final float seatOffset;


    public ChairBlock(Properties properties, VoxelShape shape, float seatOffset) {
        super(properties, shape);
        this.seatOffset = seatOffset;
        this.registerDefaultState(this.defaultBlockState().setValue(OCCUPIED, false));
    }

    @Override
    protected MapCodec<? extends FurnitureBlock> codec() {
        return simpleCodec(p -> new ChairBlock(p, Block.box(0,0,0,16,16,16), 0.5f));
    }


    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!state.getValue(OCCUPIED) && !player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(OCCUPIED, true), 2);
                ChairEntity seat = new ChairEntity(ModEntities.CHAIR_ENTITY, level, pos);
                seat.setPos(pos.getX() + 0.5, pos.getY() - 1 + seatOffset, pos.getZ() + 0.5);
                level.addFreshEntity(seat);
                player.startRiding(seat);
            }
            return InteractionResult.SUCCESS.withoutItem();
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        List<ChairEntity> chairs = level.getEntitiesOfClass(ChairEntity.class, new AABB(pos));
        for (ChairEntity chair : chairs) {
            chair.kill(level);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OCCUPIED);
    }
}