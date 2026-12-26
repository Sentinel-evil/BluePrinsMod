package com.romchic.blueprints.client.screen;

import com.romchic.blueprints.menu.DraftingTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class DraftingTableScreen extends AbstractContainerScreen<DraftingTableMenu> {

    public DraftingTableScreen(DraftingTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 206;
        this.titleLabelX = 14;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 113;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // Draw Industrial Outer Frame & Background (Procedural, no PNG required yet)
        graphics.fill(x - 2, y - 2, x + this.imageWidth + 2, y + this.imageHeight + 2, 0xFF1E1E2E);
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF313244);

        // Draw every slot box
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;

            if (slot.index == 25) {
                // Blueprint Slot (Highlighted Blue Border)
                graphics.fill(sx - 1, sy - 1, sx + 19, sy + 19, 0xFF89B4FA);
                graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF181825);
            } else if (slot.index == 26) {
                // Output Slot (Highlighted Gold Border)
                graphics.fill(sx - 2, sy - 2, sx + 20, sy + 20, 0xFFF9E2AF);
                graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF181825);
            } else {
                // Standard 5x5 Grid & Inventory Slots
                graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF181825);
            }
        }

        // Label above Blueprint slot
        graphics.drawString(this.font, "BP", x + 117, y + 7, 0xFF89B4FA, false);
        // Arrow pointing to Output
        graphics.drawString(this.font, "->", x + 134, y + 58, 0xFFF9E2AF, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}