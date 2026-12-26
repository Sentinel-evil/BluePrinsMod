package com.romchic.blueprints;

import com.mojang.logging.LogUtils;
import com.romchic.blueprints.registry.ModAttachments;
import com.romchic.blueprints.registry.ModDataComponents;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(BluePrintsCustomScripted.MODID)
public class BluePrintsCustomScripted {
    public static final String MODID = "blueprintscustomscripted";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLUEPRINTS_TAB = CREATIVE_MODE_TABS.register("blueprints_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.blueprintscustomscripted"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModRegistries.BLUEPRINT.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModRegistries.DRAFTING_TABLE_ITEM.get());
                output.accept(ModRegistries.DRAFTING_PEDESTAL_ITEM.get());
                output.accept(ModRegistries.BLUEPRINT.get());
                output.accept(ModRegistries.SKETCH.get());
                output.accept(ModRegistries.RUINED_SKETCH.get());
                output.accept(ModRegistries.BLUEPRINT_SCRAP.get());
                output.accept(ModRegistries.ENGINEER_BADGE.get());
            }).build());

    public BluePrintsCustomScripted(IEventBus modEventBus, ModContainer modContainer) {
        // Register our custom content to the NeoForge event bus
        ModRegistries.BLOCKS.register(modEventBus);
        ModRegistries.BLOCK_ENTITIES.register(modEventBus);
        ModRegistries.MENUS.register(modEventBus);
        ModRegistries.ITEMS.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::onPlayerJoin);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void registerPayloads(final net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        final var registrar = event.registrar("1");
        registrar.playToClient(
                com.romchic.blueprints.network.SyncInsightPayload.TYPE,
                com.romchic.blueprints.network.SyncInsightPayload.STREAM_CODEC,
                com.romchic.blueprints.network.SyncInsightPayload::handleOnClient
        );
        registrar.playToServer(
                com.romchic.blueprints.network.UnlockNodePayload.TYPE,
                com.romchic.blueprints.network.UnlockNodePayload.STREAM_CODEC,
                com.romchic.blueprints.network.UnlockNodePayload::handleOnServer
        );
    }

    private void onPlayerJoin(final net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
            var data = sp.getData(com.romchic.blueprints.registry.ModAttachments.PLAYER_INSIGHT.get());
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                    sp, com.romchic.blueprints.network.SyncInsightPayload.fromPlayerData(data)
            );
        }
    }
}