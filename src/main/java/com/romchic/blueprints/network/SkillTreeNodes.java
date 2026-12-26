package com.romchic.blueprints.network;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SkillTreeNodes {
    public record SkillNode(
            ResourceLocation targetItem,
            String title,
            int baseEngineerCost,
            int gridX,
            int gridY,
            @Nullable ResourceLocation parent
    ) {}

    public static final List<SkillNode> NODES = List.of(
            new SkillNode(ResourceLocation.parse("minecraft:iron_pickaxe"), "Iron Tools", 2, 0, 0, null),
            new SkillNode(ResourceLocation.parse("minecraft:diamond_pickaxe"), "Diamond Tools", 5, 1, 0, ResourceLocation.parse("minecraft:iron_pickaxe")),
            new SkillNode(ResourceLocation.parse("minecraft:diamond_sword"), "Diamond Combat", 5, 1, 1, ResourceLocation.parse("minecraft:iron_pickaxe")),
            new SkillNode(ResourceLocation.parse("minecraft:piston"), "Basic Redstone", 3, 0, 1, null)
    );

    @Nullable
    public static SkillNode getNode(ResourceLocation targetId) {
        for (SkillNode node : NODES) {
            if (node.targetItem().equals(targetId)) return node;
        }
        return null;
    }
}