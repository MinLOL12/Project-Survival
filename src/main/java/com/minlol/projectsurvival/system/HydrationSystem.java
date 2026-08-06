package com.minlol.projectsurvival.system;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

public final class HydrationSystem {
    public static final double MAX_HYDRATION = 3000.0;

    private HydrationSystem() {}

    public static void init() {}

    public static void tick(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        if (player.age % 20 == 0) {
            double drain = 0.9;
            if (player.isSprinting()) drain += 1.2;
            if (TemperatureSystem.isOverheated(player)) drain += 1.1;
            if (DiseaseSystem.hasSymptom(player, DiseaseSystem.Symptom.INCREASED_THIRST)) drain += 2.0;
            data.hydration = Math.max(0, data.hydration - drain);
            if (data.hydration < 900) player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 60, data.hydration < 400 ? 1 : 0, true, false));
            if (data.hydration < 600) player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0, true, false));
            if (data.hydration <= 0 && player.age % 80 == 0) player.damage(player.getDamageSources().dryOut(), 1.0f);
        }
    }

    public static void drinkRawWater(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.hydration = Math.min(MAX_HYDRATION, data.hydration + 500);
        DiseaseSystem.expose(player, DiseaseSystem.IllnessType.WATERBORNE, 0.22f);
    }

    public static void drinkCleanWater(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.hydration = Math.min(MAX_HYDRATION, data.hydration + 650);
    }

    public static void drain(ServerPlayerEntity player, double amount) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.hydration = Math.max(0, data.hydration - amount);
    }
}
