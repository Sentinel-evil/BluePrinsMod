package com.romchic.blueprints.block.entity;

import com.romchic.blueprints.menu.DraftingTableMenu;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DraftingTableBlockEntity extends BlockEntity implements MenuProvider {
    public static final int GRID_SIZE = 25; // 5x5
    public static final int BLUEPRINT_SLOT = 25;
    public static final int TOTAL_SLOTS = 26;

    private final List<DraftingTableMenu> openMenus = new ArrayList<>();

    private final ItemStackHandler inventory = new ItemStackHandler(TOTAL_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            for (DraftingTableMenu menu : openMenus) {
                menu.slotsChanged();
            }
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == BLUEPRINT_SLOT) {
                return stack.is(ModRegistries.BLUEPRINT.get()) || stack.is(ModRegistries.SKETCH.get());
            }
            return true;
        }
    };

    public DraftingTableBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModRegistries.DRAFTING_TABLE_BE.get(), pos, blockState);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public void addMenuListener(DraftingTableMenu menu) {
        openMenus.add(menu);
    }

    public void removeMenuListener(DraftingTableMenu menu) {
        openMenus.remove(menu);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.blueprintscustomscripted.drafting_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DraftingTableMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}