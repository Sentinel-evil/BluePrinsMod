package com.romchic.blueprints.registry;

import com.romchic.blueprints.BluePrintsCustomScripted;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, BluePrintsCustomScripted.MODID);

    public static final Supplier<DataComponentType<ResourceLocation>> STORED_RECIPE = COMPONENTS.register("stored_recipe",
            () -> DataComponentType.<ResourceLocation>builder()
                    .persistent(ResourceLocation.CODEC)
                    .build());
}