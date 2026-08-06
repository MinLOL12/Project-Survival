package com.minlol.projectsurvival.system;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Tracks three macronutrient pools (protein, carbohydrates, fat) on top of the
 * calorie pool. Each pool is measured in "grams worth" up to {@link #MAX_MACRO}.
 *
 * <p>Pools drain slowly over time and refill when the player eats food with the
 * matching macro. A severely lopsided diet (any single pool running low) causes
 * escalating penalties, encouraging the player to eat a varied diet.
 */
public final class MacroNutrientSystem {
    /** Upper cap of each macro pool, roughly ~one in-game day of reserve. */
    public static final double MAX_MACRO = 1000.0;

    /** Below this fraction of max, a macro is considered "deficient". */
    private static final double LOW_THRESHOLD = 0.25 * MAX_MACRO;
    private static final double CRITICAL_THRESHOLD = 0.10 * MAX_MACRO;

    private MacroNutrientSystem() {}

    public static void init() {
        FoodDictionary.init();
    }

    public static void tick(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        if (player.age % 20 != 0) return;

        double drain = 1.6; // baseline ~5760 "gram units" per MC day of each macro
        if (player.isSprinting()) drain += 1.4;
        if (player.isSwimming()) drain += 1.0;
        if (DiseaseSystem.hasSymptom(player, DiseaseSystem.Symptom.FATIGUE)) drain += 0.6;

        data.protein = Math.max(0, data.protein - drain);
        data.carbs = Math.max(0, data.carbs - drain);
        data.fat = Math.max(0, data.fat - drain);

        applyDeficiencyEffects(player, data);
    }

    /** Adds a food's macros to the player's pools and returns the profile used. */
    public static Nutrition consume(ServerPlayerEntity player, Nutrition nutrition) {
        if (nutrition == null || !nutrition.isFood()) return Nutrition.ZERO;
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        // 1 gram of macro roughly fills 12 pool units; a balanced meal tops up
        // multiple pools without instantly maxing them.
        data.protein = Math.min(MAX_MACRO, data.protein + nutrition.protein() * 12.0);
        data.carbs = Math.min(MAX_MACRO, data.carbs + nutrition.carbs() * 12.0);
        data.fat = Math.min(MAX_MACRO, data.fat + nutrition.fat() * 12.0);
        return nutrition;
    }

    private static void applyDeficiencyEffects(ServerPlayerEntity player, PlayerSurvivalData data) {
        int criticalCount = 0;
        if (data.protein < CRITICAL_THRESHOLD) criticalCount++;
        if (data.carbs < CRITICAL_THRESHOLD) criticalCount++;
        if (data.fat < CRITICAL_THRESHOLD) criticalCount++;

        boolean anyLow = data.protein < LOW_THRESHOLD || data.carbs < LOW_THRESHOLD || data.fat < LOW_THRESHOLD;
        if (anyLow) {
            // Protein shortage -> weakness; carb shortage -> slowness/fatigue;
            // fat shortage -> general weakness & mining fatigue.
            if (data.protein < LOW_THRESHOLD) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60,
                        data.protein < CRITICAL_THRESHOLD ? 1 : 0, true, false));
            }
            if (data.carbs < LOW_THRESHOLD) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60,
                        data.carbs < CRITICAL_THRESHOLD ? 1 : 0, true, false));
            }
            if (data.fat < LOW_THRESHOLD) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 60,
                        data.fat < CRITICAL_THRESHOLD ? 1 : 0, true, false));
            }
        }
        if (criticalCount >= 2 && player.age % 100 == 0) {
            // Severe, prolonged malnutrition.
            player.damage(player.getDamageSources().starve(), 1.0f);
        }
    }
}
