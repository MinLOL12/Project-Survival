package com.minlol.projectsurvival.system;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class CalorieSystem {
    public static final double MAX_CALORIES = 3500.0;

    public static void init() {
        FoodDictionary.init();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (player instanceof ServerPlayerEntity serverPlayer) {
                boolean chopping = state.isIn(net.minecraft.registry.tag.BlockTags.LOGS);
                burn(serverPlayer, chopping ? 4.5 : 2.0);
            }
        });
    }

    public static void tick(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.tickCounter++;
        Vec3d pos = player.getPos();
        double moved = pos.distanceTo(data.lastPos);
        data.lastPos = pos;
        if (data.tickCounter % 20 == 0) {
            burn(player, 0.55); // basal metabolism, ~660 kcal per MC day.
            if (moved > 0.02) burn(player, player.isSprinting() ? 2.8 : 0.75);
            if (player.isSwimming()) burn(player, 2.2);
            if (DiseaseSystem.hasSymptom(player, DiseaseSystem.Symptom.FEVER)) burn(player, 0.65);
            syncVanillaHunger(player, data);
            applyLowCalorieEffects(player, data);
        }
        if (data.tickCounter % 200 == 0) agePerishableFood(player);
    }

    /**
     * Applies the food dictionary entry for the stack: adds calories and macros.
     *
     * @return true if the stack was recognised as food (and should be consumed)
     */
    public static boolean consumeFood(ServerPlayerEntity player, ItemStack stack) {
        Nutrition nutrition = FoodDictionary.get(stack);
        if (!nutrition.isFood()) return false;
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.calories = Math.min(MAX_CALORIES, data.calories + nutrition.kcal());
        MacroNutrientSystem.consume(player, nutrition);
        if (isRiskyFood(stack)) DiseaseSystem.expose(player, DiseaseSystem.IllnessType.FOOD_POISONING, 0.32f);
        return true;
    }

    public static void burn(ServerPlayerEntity player, double amount) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.calories = Math.max(0, data.calories - amount);
    }

    private static void syncVanillaHunger(ServerPlayerEntity player, PlayerSurvivalData data) {
        int bars = Math.max(0, Math.min(20, (int)Math.round((data.calories / MAX_CALORIES) * 20.0)));
        player.getHungerManager().setFoodLevel(bars);
        player.getHungerManager().setSaturationLevel(Math.min(5.0f, bars / 4.0f));
    }

    private static void applyLowCalorieEffects(ServerPlayerEntity player, PlayerSurvivalData data) {
        if (data.calories < 900) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, data.calories < 450 ? 2 : 0, true, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, data.calories < 450 ? 1 : 0, true, false));
        }
        if (data.calories <= 0 && player.age % 80 == 0) {
            player.damage(player.getDamageSources().starve(), 1.0f);
        }
    }

    private static boolean isRiskyFood(ItemStack stack) {
        return stack.isOf(Items.ROTTEN_FLESH) || stack.isOf(Items.SPIDER_EYE) || stack.isOf(Items.POISONOUS_POTATO)
                || stack.isOf(Items.CHICKEN) || stack.isOf(Items.BEEF) || stack.isOf(Items.PORKCHOP) || stack.isOf(Items.MUTTON)
                || stack.isOf(Items.RABBIT) || stack.isOf(Items.COD) || stack.isOf(Items.SALMON) || stack.isOf(Items.TROPICAL_FISH)
                || stack.isOf(Items.PUFFERFISH)
                || stack.isOf(item("farmersdelight:bacon"))
                || stack.isOf(item("farmersdelight:ham"))
                || stack.isOf(item("farmersdelight:chicken_cuts"))
                || stack.isOf(item("farmersdelight:minced_beef"))
                || stack.isOf(item("farmersdelight:cod_slice"))
                || stack.isOf(item("farmersdelight:salmon_slice"))
                || stack.isOf(item("farmersdelight:mutton_chops"))
                || (stack.hasNbt() && stack.getOrCreateNbt().getBoolean("ProjectSurvivalSpoiled"));
    }

    private static void agePerishableFood(ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!isPerishable(stack)) continue;
            int age = stack.getOrCreateNbt().getInt("ProjectSurvivalFoodAge") + 200;
            stack.getOrCreateNbt().putInt("ProjectSurvivalFoodAge", age);
            if (age >= 72000) stack.getOrCreateNbt().putBoolean("ProjectSurvivalSpoiled", true);
        }
    }

    private static boolean isPerishable(ItemStack stack) {
        return stack.isOf(Items.CHICKEN) || stack.isOf(Items.BEEF) || stack.isOf(Items.PORKCHOP) || stack.isOf(Items.MUTTON)
                || stack.isOf(Items.RABBIT) || stack.isOf(Items.COD) || stack.isOf(Items.SALMON) || stack.isOf(Items.TROPICAL_FISH)
                || stack.isOf(Items.PUFFERFISH) || stack.isOf(Items.COOKED_CHICKEN) || stack.isOf(Items.COOKED_BEEF)
                || stack.isOf(Items.COOKED_PORKCHOP) || stack.isOf(Items.COOKED_MUTTON) || stack.isOf(Items.COOKED_RABBIT)
                || stack.isOf(Items.COOKED_COD) || stack.isOf(Items.COOKED_SALMON)
                || stack.isOf(item("farmersdelight:bacon"))
                || stack.isOf(item("farmersdelight:ham"))
                || stack.isOf(item("farmersdelight:chicken_cuts"))
                || stack.isOf(item("farmersdelight:minced_beef"))
                || stack.isOf(item("farmersdelight:cod_slice"))
                || stack.isOf(item("farmersdelight:salmon_slice"))
                || stack.isOf(item("farmersdelight:mutton_chops"));
    }

    private static Item item(String id) {
        // getOrEmpty avoids throwing if the item is somehow absent at runtime.
        return Registries.ITEM.getOrEmpty(new Identifier(id)).orElse(Items.AIR);
    }
}
