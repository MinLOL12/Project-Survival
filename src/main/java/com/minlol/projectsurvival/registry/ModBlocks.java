package com.minlol.projectsurvival.registry;

import com.minlol.projectsurvival.ProjectSurvival;
import com.minlol.projectsurvival.block.CookingPotBlock;
import com.minlol.projectsurvival.block.CookingPotBlockEntity;
import com.minlol.projectsurvival.block.RealisticCampfireBlock;
import com.minlol.projectsurvival.block.RealisticCampfireBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
    public static final RealisticCampfireBlock REALISTIC_CAMPFIRE = registerBlock("realistic_campfire",
            new RealisticCampfireBlock(FabricBlockSettings.copyOf(Blocks.CAMPFIRE).luminance(state -> state.get(RealisticCampfireBlock.LIT) ? 15 : 0)));
    public static final CookingPotBlock COOKING_POT = registerBlock("cooking_pot",
            new CookingPotBlock(FabricBlockSettings.copyOf(Blocks.CAULDRON).nonOpaque()));

    public static BlockEntityType<RealisticCampfireBlockEntity> REALISTIC_CAMPFIRE_ENTITY;
    public static BlockEntityType<CookingPotBlockEntity> COOKING_POT_ENTITY;

    private static <T extends Block> T registerBlock(String name, T block) {
        Registry.register(Registries.BLOCK, ProjectSurvival.id(name), block);
        Registry.register(Registries.ITEM, ProjectSurvival.id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void register() {
        REALISTIC_CAMPFIRE_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, ProjectSurvival.id("realistic_campfire"),
                FabricBlockEntityTypeBuilder.create(RealisticCampfireBlockEntity::new, REALISTIC_CAMPFIRE).build());
        COOKING_POT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, ProjectSurvival.id("cooking_pot"),
                FabricBlockEntityTypeBuilder.create(CookingPotBlockEntity::new, COOKING_POT).build());
    }
}
