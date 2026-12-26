package com.romchic.blueprints.registry;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.data.PlayerInsightData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BluePrintsCustomScripted.MODID);

    public static final Supplier<AttachmentType<PlayerInsightData>> PLAYER_INSIGHT = ATTACHMENTS.register(
            "player_insight",
            () -> AttachmentType.builder(PlayerInsightData::new)
                    .serialize(PlayerInsightData.CODEC)
                    .copyOnDeath()
                    .build()
    );
}