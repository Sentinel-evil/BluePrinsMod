package com.romchic.blueprints.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlayerInsightData {
    public static final Codec<PlayerInsightData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("insight_points").forGetter(PlayerInsightData::getInsightPoints),
            Codec.BOOL.fieldOf("is_engineer").forGetter(PlayerInsightData::isEngineer),
            ResourceLocation.CODEC.listOf().fieldOf("unlocked_recipes").forGetter(d -> new ArrayList<>(d.unlockedRecipes))
    ).apply(instance, PlayerInsightData::new));

    private int insightPoints;
    private boolean isEngineer;
    private final Set<ResourceLocation> unlockedRecipes;

    public PlayerInsightData() {
        this.insightPoints = 0;
        this.isEngineer = false;
        this.unlockedRecipes = new HashSet<>();
    }

    public PlayerInsightData(int insightPoints, boolean isEngineer, List<ResourceLocation> unlockedList) {
        this.insightPoints = insightPoints;
        this.isEngineer = isEngineer;
        this.unlockedRecipes = new HashSet<>(unlockedList);
    }

    public int getInsightPoints() {
        return insightPoints;
    }

    public void setInsightPoints(int points) {
        this.insightPoints = points;
    }

    public void addPoints(int amount) {
        this.insightPoints += amount;
    }

    public boolean isEngineer() {
        return isEngineer;
    }

    public void setEngineer(boolean engineer) {
        this.isEngineer = engineer;
    }

    public Set<ResourceLocation> getUnlockedRecipes() {
        return unlockedRecipes;
    }

    public boolean hasUnlocked(ResourceLocation id) {
        return unlockedRecipes.contains(id);
    }

    public int getEffectiveCost(int baseEngineerCost) {
        // Non-engineers pay double!
        return isEngineer ? baseEngineerCost : (baseEngineerCost * 2);
    }

    public boolean tryUnlockNode(ResourceLocation recipeOrItemId, int baseEngineerCost) {
        if (unlockedRecipes.contains(recipeOrItemId)) return false;
        int actualCost = getEffectiveCost(baseEngineerCost);
        if (this.insightPoints >= actualCost) {
            this.insightPoints -= actualCost;
            this.unlockedRecipes.add(recipeOrItemId);
            return true;
        }
        return false;
    }
}