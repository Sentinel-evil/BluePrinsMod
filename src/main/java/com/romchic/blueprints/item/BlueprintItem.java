package com.romchic.blueprints.item;

import com.romchic.blueprints.registry.ModDataComponents;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class BlueprintItem extends Item {
    private final boolean isMultiUse;

    public BlueprintItem(Properties properties, boolean isMultiUse) {
        super(properties);
        this.isMultiUse = isMultiUse;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Multi-use Blueprints can be torn into Blueprint Scraps by Shift + Right-Clicking
        if (this.isMultiUse && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 0.8f);
                ItemStack scrap = new ItemStack(ModRegistries.BLUEPRINT_SCRAP.get());
                stack.shrink(1);
                if (stack.isEmpty()) {
                    return InteractionResultHolder.sidedSuccess(scrap, level.isClientSide());
                } else {
                    player.getInventory().placeItemBackInInventory(scrap);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return InteractionResultHolder.pass(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation target = stack.get(ModDataComponents.STORED_RECIPE.get());
        String prefix = isMultiUse ? "Blueprint: " : "Sketch: ";
        if (target != null) {
            if (BuiltInRegistries.ITEM.containsKey(target)) {
                Component itemName = BuiltInRegistries.ITEM.get(target).getDescription();
                return Component.literal(prefix).append(itemName).withStyle(isMultiUse ? ChatFormatting.AQUA : ChatFormatting.YELLOW);
            }
            return Component.literal(prefix + target).withStyle(isMultiUse ? ChatFormatting.AQUA : ChatFormatting.YELLOW);
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation target = stack.get(ModDataComponents.STORED_RECIPE.get());
        if (target != null) {
            tooltip.add(Component.literal("Target Recipe: " + target).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("Empty / Unbound").withStyle(ChatFormatting.DARK_GRAY));
        }

        if (isMultiUse) {
            tooltip.add(Component.literal("Multi-Use Blueprint").withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.literal("Shift + Right-Click to tear into Blueprint Scrap (5 Insight)").withStyle(ChatFormatting.DARK_AQUA));
        } else {
            tooltip.add(Component.literal("One-Use Sketch (Becomes Ruined Sketch after craft)").withStyle(ChatFormatting.GOLD));
        }
    }
}