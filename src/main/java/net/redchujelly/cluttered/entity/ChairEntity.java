package net.redchujelly.cluttered.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ChairEntity extends Entity {

    private BlockPos chairPos;

    public ChairEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.chairPos = BlockPos.ZERO;
    }

    public ChairEntity(EntityType<?> type, Level level, BlockPos pos) {
        super(type, level);
        this.chairPos = pos;
    }


    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("ChairX", chairPos.getX());
        tag.putInt("ChairY", chairPos.getY());
        tag.putInt("ChairZ", chairPos.getZ());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        chairPos = new BlockPos(
                tag.getInt("ChairX"),
                tag.getInt("ChairY"),
                tag.getInt("ChairZ")
        );
    }

    @Override
    protected void removePassenger(Entity passenger) {
        this.teleportTo(this.getX(), this.getY() + 0.5f, this.getZ());
        super.removePassenger(passenger);
        kill();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            BlockState state = level().getBlockState(chairPos);
            if (getPassengers().isEmpty() || !state.hasProperty(BlockStateProperties.OCCUPIED)) {
                kill();
            }
        }
    }

    @Override
    public void kill() {
        BlockState chair = level().getBlockState(chairPos);
        if (chair.hasProperty(BlockStateProperties.OCCUPIED)) {
            this.teleportTo(this.getX(), this.getY() + 0.5f, this.getZ());
            level().setBlock(chairPos, chair.setValue(BlockStateProperties.OCCUPIED, false), 2);
        }
        super.kill();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    public boolean canBeCollidedWith() { return false; }

    @Override
    public boolean isInvisible() { return true; }

    @Override
    public boolean isNoGravity() { return true; }
}