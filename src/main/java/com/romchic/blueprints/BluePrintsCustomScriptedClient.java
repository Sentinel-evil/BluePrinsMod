package com.romchic.blueprints;

import com.mojang.blaze3d.platform.InputConstants;
import com.romchic.blueprints.client.screen.DraftingTableScreen;
import com.romchic.blueprints.client.screen.InsightSkillTreeScreen;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = BluePrintsCustomScripted.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = BluePrintsCustomScripted.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class BluePrintsCustomScriptedClient {
    public static final KeyMapping OPEN_SKILL_TREE_KEY = new KeyMapping(
            "key.blueprintscustomscripted.skill_tree",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.blueprintscustomscripted"
    );

    public BluePrintsCustomScriptedClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(BluePrintsCustomScriptedClient::onClientTick);
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistries.DRAFTING_TABLE_MENU.get(), DraftingTableScreen::new);
    }

    @SubscribeEvent
    static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SKILL_TREE_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_SKILL_TREE_KEY.consumeClick()) {
            if (Minecraft.getInstance().screen == null) {
                Minecraft.getInstance().setScreen(new InsightSkillTreeScreen());
            }
        }
    }
    @SubscribeEvent
    static void registerRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModRegistries.DRAFTING_PEDESTAL_BE.get(),
                com.romchic.blueprints.client.renderer.DraftingPedestalRenderer::new
        );
    }
}