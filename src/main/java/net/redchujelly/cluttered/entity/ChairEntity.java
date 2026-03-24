package net.redchujelly.cluttered.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("ChairX", chairPos.getX());
        output.putInt("ChairY", chairPos.getY());
        output.putInt("ChairZ", chairPos.getZ());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        chairPos = new BlockPos(
                input.getIntOr("ChairX", 0),
                input.getIntOr("ChairY", 0),
                input.getIntOr("ChairZ", 0)
        );
    }

    @Override
    protected void removePassenger(Entity passenger) {
        this.teleportTo(this.getX(), this.getY() + 0.5f, this.getZ());
        super.removePassenger(passenger);
        if (level() instanceof ServerLevel serverLevel) {
            kill(serverLevel);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            BlockState state = level().getBlockState(chairPos);
            if (getPassengers().isEmpty() || !state.hasProperty(BlockStateProperties.OCCUPIED)) {
                kill(serverLevel);
            }
        }
    }

    @Override
    public void kill(ServerLevel serverLevel) {
        BlockState chair = level().getBlockState(chairPos);
        if (chair.hasProperty(BlockStateProperties.OCCUPIED)) {
            this.teleportTo(this.getX(), this.getY() + 0.5f, this.getZ());
            level().setBlock(chairPos, chair.setValue(BlockStateProperties.OCCUPIED, false), 2);
        }
        super.kill(serverLevel);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isInvisible() { return true; }

    @Override
    public boolean isNoGravity() { return true; }
}