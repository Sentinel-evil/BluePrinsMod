package com.romchic.blueprints.menu;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.block.entity.DraftingTableBlockEntity;
import com.romchic.blueprints.registry.ModDataComponents;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DraftingTableMenu extends AbstractContainerMenu {
    // Whitelist tag: items in #blueprintscustomscripted:free_crafting don't require a blueprint
    public static final TagKey<Item> FREE_CRAFTING_TAG = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(BluePrintsCustomScripted.MODID, "free_crafting")
    );

    private final DraftingTableBlockEntity blockEntity;
    private final Level level;
    private final Player player;
    private final ResultContainer resultContainer = new ResultContainer();

    public static final int RESULT_SLOT = 26;

    // Client constructor
    public DraftingTableMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, (DraftingTableBlockEntity) playerInv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    // Server constructor
    public DraftingTableMenu(int containerId, Inventory playerInv, DraftingTableBlockEntity blockEntity) {
        super(ModRegistries.DRAFTING_TABLE_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInv.player.level();
        this.player = playerInv.player;

        this.blockEntity.addMenuListener(this);
        IItemHandler handler = blockEntity.getInventory();

        // 1. Add 5x5 Crafting Grid Slots (Indices 0 - 24)
        int startX = 14;
        int startY = 18;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                this.addSlot(new SlotItemHandler(handler, col + row * 5, startX + col * 18, startY + row * 18));
            }
        }

        // 2. Add Blueprint / Sketch Slot (Index 25)
        this.addSlot(new SlotItemHandler(handler, DraftingTableBlockEntity.BLUEPRINT_SLOT, 114, 18));

        // 3. Add Output Slot (Index 26)
        this.addSlot(new Slot(resultContainer, 0, 148, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player takePlayer, ItemStack stack) {
                consumeCraftIngredientsAndSketch();
                super.onTake(takePlayer, stack);
            }
        });

        // 4. Add Player Inventory (Indices 27 - 53)
        int playerInvY = 124;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, playerInvY + row * 18));
            }
        }

        // 5. Add Player Hotbar (Indices 54 - 62)
        int hotbarY = 182;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, hotbarY));
        }

        updateCraftingResult();
    }

    public void slotsChanged() {
        updateCraftingResult();
    }

    private void updateCraftingResult() {
        if (level.isClientSide) return;

        IItemHandler handler = blockEntity.getInventory();
        List<ItemStack> gridItems = new ArrayList<>(25);
        for (int i = 0; i < 25; i++) {
            gridItems.add(handler.getStackInSlot(i));
        }

        CraftingInput input = CraftingInput.of(5, 5, gridItems);
        Optional<RecipeHolder<CraftingRecipe>> match = level.getServer()
                .getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, level);

        if (match.isPresent()) {
            RecipeHolder<CraftingRecipe> holder = match.get();
            ItemStack output = holder.value().assemble(input, level.registryAccess());

            if (!output.isEmpty() && canCraftRecipe(holder.id(), output, handler.getStackInSlot(DraftingTableBlockEntity.BLUEPRINT_SLOT))) {
                resultContainer.setItem(0, output);
                broadcastChanges();
                return;
            }
        }

        resultContainer.setItem(0, ItemStack.EMPTY);
        broadcastChanges();
    }

    private boolean canCraftRecipe(ResourceLocation recipeId, ItemStack output, ItemStack blueprintSlotStack) {
        // 1. Whitelist check: items tagged #blueprintscustomscripted:free_crafting don't need a blueprint
        if (output.is(FREE_CRAFTING_TAG)) {
            return true;
        }

        ResourceLocation outputItemId = BuiltInRegistries.ITEM.getKey(output.getItem());

        // 2. Skill Tree Perk check: Has the player permanently learned this recipe/item?
        var insightData = player.getData(com.romchic.blueprints.registry.ModAttachments.PLAYER_INSIGHT.get());
        if (insightData.hasUnlocked(recipeId) || insightData.hasUnlocked(outputItemId)) {
            return true;
        }

        // 3. Physical Blueprint/Sketch Slot check
        if (blueprintSlotStack.is(ModRegistries.BLUEPRINT.get()) || blueprintSlotStack.is(ModRegistries.SKETCH.get())) {
            ResourceLocation storedTarget = blueprintSlotStack.get(ModDataComponents.STORED_RECIPE.get());
            if (storedTarget != null) {
                return storedTarget.equals(recipeId) || storedTarget.equals(outputItemId);
            }
        }

        return false;
    }

    private void consumeCraftIngredientsAndSketch() {
        IItemHandler handler = blockEntity.getInventory();

        // Build input for remaining items (like empty buckets)
        List<ItemStack> gridItems = new ArrayList<>(25);
        for (int i = 0; i < 25; i++) {
            gridItems.add(handler.getStackInSlot(i));
        }
        CraftingInput.Positioned positioned = CraftingInput.ofPositioned(5, 5, gridItems);
        CraftingInput input = positioned.input();
        NonNullList<ItemStack> remaining = level.getRecipeManager()
                .getRemainingItemsFor(RecipeType.CRAFTING, input, level);

        // Shrink 5x5 grid items by 1
        for (int i = 0; i < 25; i++) {
            ItemStack slotStack = handler.getStackInSlot(i);
            if (!slotStack.isEmpty()) {
                handler.extractItem(i, 1, false);
            }
        }

        // Return any container remainders (e.g., buckets)
        for (int r = 0; r < input.height(); r++) {
            for (int c = 0; c < input.width(); c++) {
                ItemStack rem = remaining.get(c + r * input.width());
                if (!rem.isEmpty()) {
                    int gridIndex = (c + positioned.left()) + (r + positioned.top()) * 5;
                    ItemStack current = handler.getStackInSlot(gridIndex);
                    if (current.isEmpty()) {
                        handler.insertItem(gridIndex, rem, false);
                    } else if (ItemStack.isSameItemSameComponents(current, rem)) {
                        current.grow(rem.getCount());
                    } else {
                        player.getInventory().placeItemBackInInventory(rem);
                    }
                }
            }
        }

        // If a one-use Sketch was used, replace it with a Ruined Sketch!
        ItemStack bpStack = handler.getStackInSlot(DraftingTableBlockEntity.BLUEPRINT_SLOT);
        if (bpStack.is(ModRegistries.SKETCH.get())) {
            handler.extractItem(DraftingTableBlockEntity.BLUEPRINT_SLOT, 1, false);
            ItemStack ruined = new ItemStack(ModRegistries.RUINED_SKETCH.get());
            handler.insertItem(DraftingTableBlockEntity.BLUEPRINT_SLOT, ruined, false);
        }

        updateCraftingResult();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.blockEntity.removeMenuListener(this);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player,
                ModRegistries.DRAFTING_TABLE.get()
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack quickMovedStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack rawStack = slot.getItem();
            quickMovedStack = rawStack.copy();

            if (index == RESULT_SLOT) {
                if (!this.moveItemStackTo(rawStack, 27, 63, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(rawStack, quickMovedStack);
            } else if (index >= 27 && index < 63) {
                // If shift-clicking a Blueprint or Sketch from inventory, send to Blueprint slot first
                if (rawStack.is(ModRegistries.BLUEPRINT.get()) || rawStack.is(ModRegistries.SKETCH.get())) {
                    if (!this.moveItemStackTo(rawStack, DraftingTableBlockEntity.BLUEPRINT_SLOT, DraftingTableBlockEntity.BLUEPRINT_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(rawStack, 0, 25, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(rawStack, 27, 63, false)) {
                return ItemStack.EMPTY;
            }

            if (rawStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (rawStack.getCount() == quickMovedStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, rawStack);
        }

        return quickMovedStack;
    }
}