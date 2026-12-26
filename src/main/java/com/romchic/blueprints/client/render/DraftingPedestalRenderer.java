package com.romchic.blueprints.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.romchic.blueprints.block.entity.DraftingPedestalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class DraftingPedestalRenderer implements BlockEntityRenderer<DraftingPedestalBlockEntity> {
    public DraftingPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DraftingPedestalBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack stack = blockEntity.getHeldItem();
        if (stack.isEmpty()) return;

        Level level = blockEntity.getLevel();
        if (level == null) return;

        poseStack.pushPose();
        double bob = Math.sin((level.getGameTime() + partialTick) * 0.1) * 0.05;
        poseStack.translate(0.5, 1.15 + bob, 0.5);
        float angle = (level.getGameTime() + partialTick) * 2.5f;
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.scale(0.65f, 0.65f, 0.65f);

        BlockPos abovePos = blockEntity.getBlockPos().above();
        int light = LightTexture.pack(
                level.getBrightness(LightLayer.BLOCK, abovePos),
                level.getBrightness(LightLayer.SKY, abovePos)
        );

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                light,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                level,
                0
        );
        poseStack.popPose();
    }
}