package com.romchic.blueprints.client.screen;

import com.romchic.blueprints.data.PlayerInsightData;
import com.romchic.blueprints.network.SkillTreeNodes;
import com.romchic.blueprints.network.UnlockNodePayload;
import com.romchic.blueprints.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class InsightSkillTreeScreen extends Screen {
    private static final int WINDOW_W = 280;
    private static final int WINDOW_H = 190;

    public InsightSkillTreeScreen() {
        super(Component.literal("Blueprint Insight Skill Tree"));
    }

    @Override
    protected void init() {
        super.init();
        rebuildNodeButtons();
    }

    private void rebuildNodeButtons() {
        this.clearWidgets();
        if (Minecraft.getInstance().player == null) return;

        PlayerInsightData data = Minecraft.getInstance().player.getData(ModAttachments.PLAYER_INSIGHT.get());
        int startX = (this.width - WINDOW_W) / 2 + 20;
        int startY = (this.height - WINDOW_H) / 2 + 45;

        for (SkillTreeNodes.SkillNode node : SkillTreeNodes.NODES) {
            int bx = startX + node.gridX() * 125;
            int by = startY + node.gridY() * 45;

            boolean unlocked = data.hasUnlocked(node.targetItem());
            boolean parentMet = node.parent() == null || data.hasUnlocked(node.parent());
            int cost = data.getEffectiveCost(node.baseEngineerCost());

            String label = unlocked
                    ? "[UNLOCKED] " + node.title()
                    : node.title() + " (" + cost + " pts)";

            Button btn = Button.builder(Component.literal(label), b -> {
                PacketDistributor.sendToServer(new UnlockNodePayload(node.targetItem()));
            }).bounds(bx, by, 115, 24).build();

            btn.active = !unlocked && parentMet && data.getInsightPoints() >= cost;
            this.addRenderableWidget(btn);
        }
    }

    @Override
    public void tick() {
        super.tick();
        rebuildNodeButtons();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // 1. Let Minecraft blur and darken the world behind the UI first
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        int x = (this.width - WINDOW_W) / 2;
        int y = (this.height - WINDOW_H) / 2;

        // 2. Draw the sharp Industrial Dark Panel AFTER the blur shader
        graphics.fill(x - 2, y - 2, x + WINDOW_W + 2, y + WINDOW_H + 2, 0xFF89B4FA);
        graphics.fill(x, y, x + WINDOW_W, y + WINDOW_H, 0xFF1E1E2E);

        // 3. Draw sharp Title & Status Text
        graphics.drawString(this.font, this.title, x + 14, y + 10, 0xFFFFFFFF, false);

        if (Minecraft.getInstance().player != null) {
            PlayerInsightData data = Minecraft.getInstance().player.getData(ModAttachments.PLAYER_INSIGHT.get());
            String classText = data.isEngineer() ? "Class: Engineer (1x Cost)" : "Class: Non-Engineer (2x Cost)";
            int classColor = data.isEngineer() ? 0xFFA6E3A1 : 0xFFF38BA8;

            graphics.drawString(this.font, "Insight Points: " + data.getInsightPoints(), x + 14, y + 24, 0xFF89B4FA, false);
            graphics.drawString(this.font, classText, x + 125, y + 24, classColor, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // super.render() calls renderBackground() once and then renders all buttons on top
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}