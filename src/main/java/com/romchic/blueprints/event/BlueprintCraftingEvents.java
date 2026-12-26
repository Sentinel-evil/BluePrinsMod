package com.romchic.blueprints.event;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.block.entity.DraftingPedestalBlockEntity;
import com.romchic.blueprints.data.PlayerInsightData;
import com.romchic.blueprints.menu.DraftingTableMenu;
import com.romchic.blueprints.registry.ModAttachments;
import com.romchic.blueprints.registry.ModDataComponents;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Field;

@EventBusSubscriber(modid = BluePrintsCustomScripted.MODID)
public class BlueprintCraftingEvents {

    private static final ResourceLocation CREATE_CRAFTER_ID = ResourceLocation.parse("create:mechanical_crafter");

    /**
     * Locks regular 3x3 Crafting Tables (CraftingMenu) and 2x2 Inventory Grids (InventoryMenu).
     * If the output item is NOT in #blueprintscustomscripted:free_crafting and NOT unlocked
     * in the player's Skill Tree, the output slot (Slot 0) is cleared immediately.
     */
    @SubscribeEvent
    public static void lockVanillaCraftingGrids(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        AbstractContainerMenu menu = serverPlayer.containerMenu;
        // In both CraftingMenu (3x3 table) and InventoryMenu (2x2 inventory), Slot 0 is the ResultSlot
        if (menu instanceof CraftingMenu || menu instanceof InventoryMenu) {
            Slot resultSlot = menu.getSlot(0);
            ItemStack output = resultSlot.getItem();

            if (!output.isEmpty()) {
                if (!isAllowedWithoutBlueprint(serverPlayer, output)) {
                    resultSlot.set(ItemStack.EMPTY);
                    menu.broadcastChanges();
                }
            }
        }
    }

    private static boolean isAllowedWithoutBlueprint(ServerPlayer player, ItemStack output) {
        // 1. Allowed if the item is in src/main/resources/data/blueprintscustomscripted/tags/item/free_crafting.json
        if (output.is(DraftingTableMenu.FREE_CRAFTING_TAG)) {
            return true;
        }

        // 2. Allowed if the player unlocked this item permanently in the Insight Skill Tree
        ResourceLocation outputItemId = BuiltInRegistries.ITEM.getKey(output.getItem());
        PlayerInsightData insightData = player.getData(ModAttachments.PLAYER_INSIGHT.get());
        return insightData.hasUnlocked(outputItemId);
    }

    /**
     * Intercepts outputs spawned by Create Mechanical Crafters.
     */
    @SubscribeEvent
    public static void onItemSpawnFromMechanicalCrafter(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }

        ServerLevel level = (ServerLevel) event.getLevel();
        BlockPos spawnPos = itemEntity.blockPosition();

        if (!isNearMechanicalCrafter(level, spawnPos)) {
            return;
        }

        ItemStack craftedStack = itemEntity.getItem();
        if (craftedStack.isEmpty() || craftedStack.is(DraftingTableMenu.FREE_CRAFTING_TAG)) {
            return;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(craftedStack.getItem());
        DraftingPedestalBlockEntity matchedPedestal = findMatchingPedestalNearby(level, spawnPos, itemId);

        if (matchedPedestal != null) {
            ItemStack held = matchedPedestal.getHeldItem();
            if (held.is(ModRegistries.SKETCH.get())) {
                matchedPedestal.setHeldItem(new ItemStack(ModRegistries.RUINED_SKETCH.get()));
                level.playSound(null, matchedPedestal.getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.3f);
            }
        }
    }

    private static boolean isNearMechanicalCrafter(ServerLevel level, BlockPos center) {
        for (Direction dir : Direction.values()) {
            BlockPos check = center.relative(dir);
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(check).getBlock());
            if (id.equals(CREATE_CRAFTER_ID)) {
                return true;
            }
        }
        ResourceLocation selfId = BuiltInRegistries.BLOCK.getKey(level.getBlockState(center).getBlock());
        return selfId.equals(CREATE_CRAFTER_ID);
    }

    private static DraftingPedestalBlockEntity findMatchingPedestalNearby(ServerLevel level, BlockPos center, ResourceLocation targetItemId) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -4, -4), center.offset(4, 4, 4))) {
            if (level.getBlockEntity(pos) instanceof DraftingPedestalBlockEntity pedestal) {
                if (pedestal.getOwnerUuid() != null) {
                    ServerPlayer owner = level.getServer().getPlayerList().getPlayer(pedestal.getOwnerUuid());
                    if (owner != null) {
                        PlayerInsightData data = owner.getData(ModAttachments.PLAYER_INSIGHT.get());
                        if (data.hasUnlocked(targetItemId)) {
                            return pedestal;
                        }
                    }
                }

                ItemStack held = pedestal.getHeldItem();
                if (held.is(ModRegistries.BLUEPRINT.get()) || held.is(ModRegistries.SKETCH.get())) {
                    ResourceLocation stored = held.get(ModDataComponents.STORED_RECIPE.get());
                    if (stored != null && stored.equals(targetItemId)) {
                        return pedestal;
                    }
                }
            }
        }
        return null;
    }
}