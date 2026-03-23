package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StorageBlock extends FurnitureBlock implements EntityBlock {

    private final int storageRows;

    public StorageBlock(Properties properties, VoxelShape shape, int storageRows) {
        super(properties, shape);
        this.storageRows = storageRows;
    }

    @Override
    protected MapCodec<? extends FurnitureBlock> codec() {
        return simpleCodec(p -> new StorageBlock(p, Block.box(0,0,0,16,16,16), 3));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StorageBlockEntity(pos, state, storageRows);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof StorageBlockEntity storage) {
                player.openMenu(storage);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
                         BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof StorageBlockEntity storage) {
                Containers.dropContents(level, pos, storage);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}