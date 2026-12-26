package com.romchic.blueprints.item;

import com.romchic.blueprints.data.PlayerInsightData;
import com.romchic.blueprints.network.SyncInsightPayload;
import com.romchic.blueprints.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class InsightScrapItem extends Item {
    private final int pointValue;
    private final boolean grantsEngineer;

    public InsightScrapItem(Properties properties, int pointValue, boolean grantsEngineer) {
        super(properties);
        this.pointValue = pointValue;
        this.grantsEngineer = grantsEngineer;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            PlayerInsightData data = serverPlayer.getData(ModAttachments.PLAYER_INSIGHT.get());

            if (grantsEngineer) {
                if (data.isEngineer()) {
                    serverPlayer.displayClientMessage(Component.literal("You are already an Engineer!").withStyle(ChatFormatting.RED), true);
                    return InteractionResultHolder.fail(stack);
                }
                data.setEngineer(true);
                serverPlayer.displayClientMessage(Component.literal("You are now an Engineer! Skill Tree nodes cost 50% less!").withStyle(ChatFormatting.GREEN), true);
            } else {
                data.addPoints(this.pointValue);
                serverPlayer.displayClientMessage(
                        Component.literal("+" + this.pointValue + " Insight! (Total: " + data.getInsightPoints() + ")").withStyle(ChatFormatting.AQUA),
                        true
                );
            }

            level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.2f);
            stack.shrink(1);

            // Sync updated points & class to the player's client
            PacketDistributor.sendToPlayer(serverPlayer, SyncInsightPayload.fromPlayerData(data));
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (grantsEngineer) {
            tooltip.add(Component.literal("Right-Click to become an Engineer").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("Halves all Insight Skill Tree costs!").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("Right-Click to consume for +" + pointValue + " Insight Point(s)").withStyle(ChatFormatting.AQUA));
        }
    }
}