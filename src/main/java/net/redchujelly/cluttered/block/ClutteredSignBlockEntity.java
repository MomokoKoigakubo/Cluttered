package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.redchujelly.cluttered.registry.ModBlockEntities;

public class ClutteredSignBlockEntity extends SignBlockEntity {

    public ClutteredSignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIGN_BE, pos, state);
    }
}