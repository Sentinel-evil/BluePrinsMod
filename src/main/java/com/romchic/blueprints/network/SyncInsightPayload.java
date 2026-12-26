package com.romchic.blueprints.network;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.data.PlayerInsightData;
import com.romchic.blueprints.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record SyncInsightPayload(int points, boolean isEngineer, List<ResourceLocation> unlocked) implements CustomPacketPayload {
    public static final Type<SyncInsightPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BluePrintsCustomScripted.MODID, "sync_insight"));

    public static final StreamCodec<ByteBuf, SyncInsightPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncInsightPayload::points,
            ByteBufCodecs.BOOL, SyncInsightPayload::isEngineer,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncInsightPayload::unlocked,
            SyncInsightPayload::new
    );

    public static SyncInsightPayload fromPlayerData(PlayerInsightData data) {
        return new SyncInsightPayload(data.getInsightPoints(), data.isEngineer(), new ArrayList<>(data.getUnlockedRecipes()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(final SyncInsightPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            if (player != null) {
                PlayerInsightData data = new PlayerInsightData(payload.points(), payload.isEngineer(), payload.unlocked());
                player.setData(ModAttachments.PLAYER_INSIGHT.get(), data);
            }
        });
    }
}