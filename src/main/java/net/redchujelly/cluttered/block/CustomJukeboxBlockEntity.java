package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.redchujelly.cluttered.registry.ModBlockEntities;

public class CustomJukeboxBlockEntity extends BlockEntity implements Clearable {

    private ItemStack record = ItemStack.EMPTY;

    public CustomJukeboxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.JUKEBOX_BE, pos, state);
    }

    public ItemStack getRecord() { return record; }

    public void setRecord(ItemStack stack) {
        this.record = stack;
        setChanged();
    }

    @Override
    public void clearContent() {
        record = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!record.isEmpty()) {
            tag.put("RecordItem", record.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("RecordItem")) {
            record = ItemStack.parse(registries, tag.getCompound("RecordItem")).orElse(ItemStack.EMPTY);
        }
    }
}