package com.minlol.projectsurvival.system;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DiseaseSystem {
    private static final Map<UUID, Map<IllnessType, Illness>> ILLNESSES = new HashMap<>();

    public enum IllnessType { FOOD_POISONING, WATERBORNE, RESPIRATORY, WOUND_INFECTION }
    public enum Symptom { FEVER, FATIGUE, INCREASED_THIRST, SLOWNESS }

    private static final class Illness {
        final IllnessType type;
        int incubationTicks;
        int symptomaticTicks;
        int severity;
        boolean announced;
        Illness(IllnessType type, int incubationTicks, int symptomaticTicks) {
            this.type = type;
            this.incubationTicks = incubationTicks;
            this.symptomaticTicks = symptomaticTicks;
            this.severity = 1;
        }
    }

    public static void init() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer && entity instanceof LivingEntity) {
                if (entity instanceof ServerPlayerEntity other && isContagious(other)) expose(serverPlayer, IllnessType.RESPIRATORY, 0.12f);
                if (entity instanceof AnimalEntity && serverPlayer.getRandom().nextFloat() < 0.04f) expose(serverPlayer, IllnessType.WOUND_INFECTION, 0.10f);
            }
            return ActionResult.PASS;
        });
    }

    public static void expose(ServerPlayerEntity player, IllnessType type, float chance) {
        Map<IllnessType, Illness> map = ILLNESSES.computeIfAbsent(player.getUuid(), uuid -> new HashMap<>());
        if (map.containsKey(type)) return;
        if (player.getRandom().nextFloat() <= chance) {
            int incubation = 6000 + player.getRandom().nextInt(42000); // 6-48 in-game hours.
            int duration = switch (type) {
                case FOOD_POISONING -> 24000 + player.getRandom().nextInt(24000);
                case WATERBORNE -> 18000 + player.getRandom().nextInt(18000);
                case RESPIRATORY -> 36000 + player.getRandom().nextInt(36000);
                case WOUND_INFECTION -> 48000 + player.getRandom().nextInt(48000);
            };
            map.put(type, new Illness(type, incubation, duration));
            player.sendMessage(Text.translatable("message.project_survival.exposed", readable(type)), true);
        }
    }

    public static void tick(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        if (data.openWounds > 0) {
            data.untreatedWoundTicks++;
            if (data.untreatedWoundTicks > 6000 && player.age % 2400 == 0) expose(player, IllnessType.WOUND_INFECTION, 0.22f);
        }
        Map<IllnessType, Illness> map = ILLNESSES.get(player.getUuid());
        if (map == null || map.isEmpty()) return;
        if (player.age % 20 != 0) return;
        Iterator<Illness> it = map.values().iterator();
        while (it.hasNext()) {
            Illness illness = it.next();
            if (illness.incubationTicks > 0) {
                illness.incubationTicks -= 20;
                if (illness.incubationTicks <= 0 && !illness.announced) {
                    illness.announced = true;
                    player.sendMessage(Text.translatable("message.project_survival.illness_started", readable(illness.type)), false);
                }
                continue;
            }
            applySymptoms(player, illness);
            double care = careScore(player, data);
            illness.symptomaticTicks -= care >= 3.0 ? 35 : care >= 2.0 ? 22 : 12;
            if (care < 1.4 && player.age % 2400 == 0) illness.severity = Math.min(5, illness.severity + 1);
            if (care >= 3.2 && player.age % 2400 == 0) illness.severity = Math.max(1, illness.severity - 1);
            if (illness.severity >= 5 && player.age % 160 == 0) player.damage(player.getDamageSources().generic(), 1.0f);
            if (illness.symptomaticTicks <= 0) {
                it.remove();
                player.sendMessage(Text.translatable("message.project_survival.illness_recovered", readable(illness.type)), false);
            }
        }
    }

    public static void registerWound(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        data.openWounds = Math.min(4, data.openWounds + 1);
        data.untreatedWoundTicks = 0;
    }

    public static boolean cleanWounds(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        if (data.openWounds <= 0) return false;
        data.openWounds = 0;
        data.untreatedWoundTicks = 0;
        Map<IllnessType, Illness> map = ILLNESSES.get(player.getUuid());
        if (map != null) {
            Illness wound = map.get(IllnessType.WOUND_INFECTION);
            if (wound != null) wound.symptomaticTicks -= 12000;
        }
        return true;
    }

    public static boolean hasSymptom(ServerPlayerEntity player, Symptom symptom) {
        Map<IllnessType, Illness> map = ILLNESSES.get(player.getUuid());
        if (map == null) return false;
        for (Illness illness : map.values()) {
            if (illness.incubationTicks <= 0 && symptoms(illness.type).contains(symptom)) return true;
        }
        return false;
    }

    private static boolean isContagious(ServerPlayerEntity player) { return hasSymptom(player, Symptom.FEVER); }

    private static void applySymptoms(ServerPlayerEntity player, Illness illness) {
        int amp = Math.max(0, illness.severity - 1);
        if (symptoms(illness.type).contains(Symptom.FATIGUE)) player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 80, Math.min(2, amp), true, false));
        if (symptoms(illness.type).contains(Symptom.SLOWNESS)) player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, Math.min(2, amp), true, false));
        if (illness.type == IllnessType.WATERBORNE) HydrationSystem.drain(player, 5.0 + illness.severity * 2.0);
    }

    private static double careScore(ServerPlayerEntity player, PlayerSurvivalData data) {
        double score = 0;
        if (data.bodyTemperature >= 36.1 && data.bodyTemperature <= 38.1) score += 1;
        if (data.hydration > 1600) score += 1;
        if (data.calories > 1500) score += 1;
        if (player.isSleeping() || !player.isSprinting()) score += 0.7;
        if (player.isWet()) score -= 0.5;
        return score;
    }

    private static EnumSet<Symptom> symptoms(IllnessType type) {
        return switch (type) {
            case FOOD_POISONING -> EnumSet.of(Symptom.FATIGUE, Symptom.INCREASED_THIRST);
            case WATERBORNE -> EnumSet.of(Symptom.FATIGUE, Symptom.INCREASED_THIRST);
            case RESPIRATORY -> EnumSet.of(Symptom.FEVER, Symptom.FATIGUE);
            case WOUND_INFECTION -> EnumSet.of(Symptom.FEVER, Symptom.FATIGUE, Symptom.SLOWNESS);
        };
    }

    private static String readable(IllnessType type) {
        return switch (type) {
            case FOOD_POISONING -> "food poisoning";
            case WATERBORNE -> "waterborne illness";
            case RESPIRATORY -> "respiratory infection";
            case WOUND_INFECTION -> "wound infection";
        };
    }
}
