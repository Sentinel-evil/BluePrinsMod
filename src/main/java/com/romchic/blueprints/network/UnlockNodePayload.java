package com.romchic.blueprints.network;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.data.PlayerInsightData;
import com.romchic.blueprints.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UnlockNodePayload(ResourceLocation targetId) implements CustomPacketPayload {
    public static final Type<UnlockNodePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BluePrintsCustomScripted.MODID, "unlock_node"));

    public static final StreamCodec<ByteBuf, UnlockNodePayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, UnlockNodePayload::targetId,
            UnlockNodePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(final UnlockNodePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                SkillTreeNodes.SkillNode node = SkillTreeNodes.getNode(payload.targetId());
                if (node == null) return;

                PlayerInsightData data = serverPlayer.getData(ModAttachments.PLAYER_INSIGHT.get());

                // Check parent requirement
                if (node.parent() != null && !data.hasUnlocked(node.parent())) {
                    return;
                }

                if (data.tryUnlockNode(node.targetItem(), node.baseEngineerCost())) {
                    serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.7f, 1.2f);
                    PacketDistributor.sendToPlayer(serverPlayer, SyncInsightPayload.fromPlayerData(data));
                }
            }
        });
    }
}