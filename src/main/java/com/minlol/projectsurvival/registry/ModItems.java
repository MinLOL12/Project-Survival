package com.minlol.projectsurvival.registry;

import com.minlol.projectsurvival.ProjectSurvival;
import com.minlol.projectsurvival.item.BandageItem;
import com.minlol.projectsurvival.item.WaterBottleItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item DIRTY_WATER_BOTTLE = register("dirty_water_bottle", new WaterBottleItem(false, new Item.Settings().maxCount(16)));
    public static final Item CLEAN_WATER_BOTTLE = register("clean_water_bottle", new WaterBottleItem(true, new Item.Settings().maxCount(16)));
    public static final Item BANDAGE = register("bandage", new BandageItem(new Item.Settings().maxCount(32)));
    public static final Item SPLINT = register("splint", new Item(new Item.Settings().maxCount(16)));

    public static final net.minecraft.item.ItemGroup GROUP = FabricItemGroup.builder()
            .icon(() -> new ItemStack(BANDAGE))
            .displayName(Text.translatable("itemGroup.project_survival.main"))
            .entries((context, entries) -> {
                entries.add(ModBlocks.REALISTIC_CAMPFIRE.asItem());
                entries.add(ModBlocks.COOKING_POT.asItem());
                entries.add(DIRTY_WATER_BOTTLE);
                entries.add(CLEAN_WATER_BOTTLE);
                entries.add(BANDAGE);
                entries.add(SPLINT);
            }).build();

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, ProjectSurvival.id(name), item);
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, ProjectSurvival.id("main"), GROUP);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(DIRTY_WATER_BOTTLE);
            entries.add(CLEAN_WATER_BOTTLE);
        });
    }
}
