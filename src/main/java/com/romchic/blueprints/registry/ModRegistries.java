package com.romchic.blueprints.registry;

import com.romchic.blueprints.BluePrintsCustomScripted;
import com.romchic.blueprints.block.DraftingTableBlock;
import com.romchic.blueprints.block.entity.DraftingTableBlockEntity;
import com.romchic.blueprints.menu.DraftingTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRegistries {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BluePrintsCustomScripted.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BluePrintsCustomScripted.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BluePrintsCustomScripted.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, BluePrintsCustomScripted.MODID);

    // --- BLOCKS ---
    public static final DeferredBlock<Block> DRAFTING_TABLE = BLOCKS.register("drafting_table",
            () -> new DraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f)));

    public static final DeferredBlock<Block> DRAFTING_PEDESTAL = BLOCKS.register("drafting_pedestal",
            () -> new com.romchic.blueprints.block.DraftingPedestalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f).noOcclusion()));

    // --- BLOCK ENTITIES ---
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DraftingTableBlockEntity>> DRAFTING_TABLE_BE =
            BLOCK_ENTITIES.register("drafting_table_be", () ->
                    BlockEntityType.Builder.of(DraftingTableBlockEntity::new, DRAFTING_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.romchic.blueprints.block.entity.DraftingPedestalBlockEntity>> DRAFTING_PEDESTAL_BE =
            BLOCK_ENTITIES.register("drafting_pedestal_be", () ->
                    BlockEntityType.Builder.of(com.romchic.blueprints.block.entity.DraftingPedestalBlockEntity::new, DRAFTING_PEDESTAL.get()).build(null));

    // --- MENUS ---
    public static final DeferredHolder<MenuType<?>, MenuType<DraftingTableMenu>> DRAFTING_TABLE_MENU =
            MENUS.register("drafting_table_menu", () -> IMenuTypeExtension.create(DraftingTableMenu::new));

    // --- ITEMS ---
    public static final DeferredItem<BlockItem> DRAFTING_TABLE_ITEM = ITEMS.registerSimpleBlockItem("drafting_table", DRAFTING_TABLE);
    public static final DeferredItem<BlockItem> DRAFTING_PEDESTAL_ITEM = ITEMS.registerSimpleBlockItem("drafting_pedestal", DRAFTING_PEDESTAL);


    public static final DeferredItem<Item> BLUEPRINT = ITEMS.register("blueprint",
            () -> new com.romchic.blueprints.item.BlueprintItem(new Item.Properties().stacksTo(1), true));
    public static final DeferredItem<Item> SKETCH = ITEMS.register("sketch",
            () -> new com.romchic.blueprints.item.BlueprintItem(new Item.Properties().stacksTo(1), false));

    // Ruined Sketch = 1 Point | Blueprint Scrap = 5 Points (x5 from Sketch!)
    public static final DeferredItem<Item> RUINED_SKETCH = ITEMS.register("ruined_sketch",
            () -> new com.romchic.blueprints.item.InsightScrapItem(new Item.Properties(), 1, false));
    public static final DeferredItem<Item> BLUEPRINT_SCRAP = ITEMS.register("blueprint_scrap",
            () -> new com.romchic.blueprints.item.InsightScrapItem(new Item.Properties(), 5, false));
    public static final DeferredItem<Item> ENGINEER_BADGE = ITEMS.register("engineer_badge",
            () -> new com.romchic.blueprints.item.InsightScrapItem(new Item.Properties().stacksTo(1), 0, true));
}