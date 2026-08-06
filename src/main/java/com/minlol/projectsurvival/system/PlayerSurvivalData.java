package com.minlol.projectsurvival.system;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerSurvivalData {
    private static final Map<UUID, PlayerSurvivalData> DATA = new HashMap<>();
    public double calories = 2200.0;
    public double hydration = 2600.0;
    public double bodyTemperature = 37.0;

    // Macronutrient pools (0..MacroNutrientSystem.MAX_MACRO). Each food refills
    // some mix of the three; they drain continuously and an unbalanced diet
    // (one pool far below the others) applies penalties.
    public double protein = MacroNutrientSystem.MAX_MACRO * 0.6;
    public double carbs = MacroNutrientSystem.MAX_MACRO * 0.6;
    public double fat = MacroNutrientSystem.MAX_MACRO * 0.6;

    public int stamina = 1000;
    public int openWounds = 0;
    public int untreatedWoundTicks = 0;
    public Vec3d lastPos = Vec3d.ZERO;
    public int lastDimensionHash = 0;
    public int tickCounter = 0;

    public static PlayerSurvivalData get(ServerPlayerEntity player) {
        PlayerSurvivalData data = DATA.computeIfAbsent(player.getUuid(), uuid -> new PlayerSurvivalData());
        if (data.lastPos == Vec3d.ZERO) data.lastPos = player.getPos();
        return data;
    }

    public static void remove(UUID uuid) { DATA.remove(uuid); }
}
