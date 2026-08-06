package com.minlol.projectsurvival.system;

import com.minlol.projectsurvival.ProjectSurvival;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;

public final class CalorieSystem {
    public static final double MAX_CALORIES = 3500.0;
    private static final Map<Item, Integer> FOOD_KCAL = new HashMap<>();

    public static void init() {
        registerFoodCalories();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (player instanceof ServerPlayerEntity serverPlayer) {
                Item tool = serverPlayer.getMainHandStack().getItem();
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

    public static boolean consumeFood(ServerPlayerEntity player, ItemStack stack) {
        Integer kcal = FOOD_KCAL.get(stack.getItem());
        if (kcal == null) return false;
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.calories = Math.min(MAX_CALORIES, data.calories + kcal);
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
                || stack.isOf(Items.PUFFERFISH) || (stack.hasNbt() && stack.getOrCreateNbt().getBoolean("ProjectSurvivalSpoiled"));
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
                || stack.isOf(Items.COOKED_COD) || stack.isOf(Items.COOKED_SALMON);
    }

    private static void registerFoodCalories() {
        FOOD_KCAL.put(Items.APPLE, 95); FOOD_KCAL.put(Items.BAKED_POTATO, 160); FOOD_KCAL.put(Items.BEETROOT, 35);
        FOOD_KCAL.put(Items.BEETROOT_SOUP, 120); FOOD_KCAL.put(Items.BREAD, 260); FOOD_KCAL.put(Items.CARROT, 30);
        FOOD_KCAL.put(Items.CHORUS_FRUIT, 45); FOOD_KCAL.put(Items.COOKED_BEEF, 650); FOOD_KCAL.put(Items.COOKED_CHICKEN, 335);
        FOOD_KCAL.put(Items.COOKED_COD, 210); FOOD_KCAL.put(Items.COOKED_MUTTON, 590); FOOD_KCAL.put(Items.COOKED_PORKCHOP, 710);
        FOOD_KCAL.put(Items.COOKED_RABBIT, 220); FOOD_KCAL.put(Items.COOKED_SALMON, 410); FOOD_KCAL.put(Items.COOKIE, 75);
        FOOD_KCAL.put(Items.DRIED_KELP, 15); FOOD_KCAL.put(Items.ENCHANTED_GOLDEN_APPLE, 250); FOOD_KCAL.put(Items.GOLDEN_APPLE, 250);
        FOOD_KCAL.put(Items.GOLDEN_CARROT, 125); FOOD_KCAL.put(Items.HONEY_BOTTLE, 300); FOOD_KCAL.put(Items.MELON_SLICE, 45);
        FOOD_KCAL.put(Items.MUSHROOM_STEW, 190); FOOD_KCAL.put(Items.POISONOUS_POTATO, 110); FOOD_KCAL.put(Items.POTATO, 110);
        FOOD_KCAL.put(Items.PUFFERFISH, 45); FOOD_KCAL.put(Items.PUMPKIN_PIE, 320); FOOD_KCAL.put(Items.RABBIT_STEW, 520);
        FOOD_KCAL.put(Items.BEEF, 430); FOOD_KCAL.put(Items.CHICKEN, 220); FOOD_KCAL.put(Items.COD, 150);
        FOOD_KCAL.put(Items.MUTTON, 380); FOOD_KCAL.put(Items.PORKCHOP, 520); FOOD_KCAL.put(Items.RABBIT, 115);
        FOOD_KCAL.put(Items.SALMON, 280); FOOD_KCAL.put(Items.ROTTEN_FLESH, 180); FOOD_KCAL.put(Items.SPIDER_EYE, 25);
        FOOD_KCAL.put(Items.SUSPICIOUS_STEW, 150); FOOD_KCAL.put(Items.SWEET_BERRIES, 45); FOOD_KCAL.put(Items.GLOW_BERRIES, 45);
        FOOD_KCAL.put(Items.TROPICAL_FISH, 70);
        ProjectSurvival.LOGGER.info("Registered {} vanilla food calorie values.", FOOD_KCAL.size());
    }
}
