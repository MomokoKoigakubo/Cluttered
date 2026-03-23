package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.redchujelly.cluttered.registry.ModBlockEntities;
import net.redchujelly.cluttered.screen.ModScreenHandlers;
import net.redchujelly.cluttered.screen.StorageScreenHandler;

public class StorageBlockEntity extends BlockEntity implements Container, MenuProvider {

    private NonNullList<ItemStack> items;
    private int rows;

    public StorageBlockEntity(BlockPos pos, BlockState state, int rows) {
        super(ModBlockEntities.STORAGE_BE, pos, state);
        this.rows = rows;
        this.items = NonNullList.withSize(rows * 9, ItemStack.EMPTY);
    }

    public StorageBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, 3);
    }

    public int getRows() { return rows; }

    @Override public int getContainerSize() { return items.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override public void clearContent() { items.clear(); }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new StorageScreenHandler(ModScreenHandlers.getMenuType(rows), syncId, playerInventory, this, rows);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Rows", rows);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int loadedRows = tag.contains("Rows") ? tag.getInt("Rows") : 3;
        this.rows = loadedRows;
        items = NonNullList.withSize(loadedRows * 9, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }
}