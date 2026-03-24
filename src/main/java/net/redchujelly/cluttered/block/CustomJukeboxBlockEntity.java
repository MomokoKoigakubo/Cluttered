package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!record.isEmpty()) {
            output.store("RecordItem", ItemStack.CODEC, record);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        record = input.read("RecordItem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }
}