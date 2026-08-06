package com.minlol.projectsurvival.system;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

/**
 * Body-temperature simulation. With the custom campfire removed, warmth comes
 * from vanilla heat sources (fire, lava, lit campfires) and from Farmer's
 * Delight's stove when present.
 */
public final class TemperatureSystem {
    public static void init() {}

    public static void tick(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        if (player.age % 20 != 0) return;
        double ambient = ambientCelsius(player);
        double fire = fireWarmth(player);
        double target = 37.0 + ((ambient + fire) - 20.0) * 0.018;
        if (player.isSubmergedInWater() || player.isWet()) target -= 0.45;
        if (DiseaseSystem.hasSymptom(player, DiseaseSystem.Symptom.FEVER)) target += 1.15;
        data.bodyTemperature += (target - data.bodyTemperature) * 0.12;

        if ((player.isWet() || player.isSubmergedInWater()) && data.bodyTemperature < 35.8 && player.age % 1200 == 0) {
            DiseaseSystem.expose(player, DiseaseSystem.IllnessType.RESPIRATORY, 0.18f);
        }
        if (data.bodyTemperature < 35.0) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, data.bodyTemperature < 33.5 ? 2 : 0, true, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0, true, false));
            if (data.bodyTemperature < 32.0 && player.age % 80 == 0) player.damage(player.getDamageSources().freeze(), 1.0f);
        }
        if (data.bodyTemperature > 38.6) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0, true, false));
            if (data.bodyTemperature > 40.5 && player.age % 80 == 0) player.damage(player.getDamageSources().onFire(), 1.0f);
        }
    }

    public static boolean isOverheated(ServerPlayerEntity player) {
        return PlayerSurvivalData.get(player).bodyTemperature > 38.2;
    }

    private static double ambientCelsius(ServerPlayerEntity player) {
        BlockPos pos = player.getBlockPos();
        RegistryEntry<Biome> biome = player.getWorld().getBiome(pos);
        double c = -8.0 + biome.value().getTemperature() * 42.0;
        if (player.getWorld().isRaining()) c -= 6.0;
        if (pos.getY() > 96) c -= (pos.getY() - 96) * 0.08;
        if (player.getWorld().getDimension().ultrawarm()) c += 28.0;
        return c;
    }

    private static double fireWarmth(ServerPlayerEntity player) {
        double warmth = 0.0;
        BlockPos origin = player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(origin.add(-6, -3, -6), origin.add(6, 3, 6))) {
            BlockState state = player.getWorld().getBlockState(pos);
            if (isHeatSource(state)) {
                double dist = Math.sqrt(pos.getSquaredDistance(origin));
                warmth += Math.max(0, 34.0 - dist * 5.0);
            }
        }
        return warmth;
    }

    private static boolean isHeatSource(BlockState state) {
        if (state.isOf(Blocks.FIRE) || state.isOf(Blocks.LAVA) || state.isOf(Blocks.MAGMA_BLOCK)) return true;
        if ((state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE)) && state.get(CampfireBlock.LIT)) return true;
        // Farmer's Delight stove ("farmersdelight:stove") is a lit directional
        // heat source used under cooking pots. Checked by ID so we don't need a
        // compile dependency on its block class. It also exposes the common
        // c:heat_sources block tag.
        Identifier id = net.minecraft.registry.Registries.BLOCK.getId(state.getBlock());
        if ("farmersdelight".equals(id.getNamespace()) && "stove".equals(id.getPath())) return true;
        return state.isIn(TagKey.of(RegistryKeys.BLOCK, new Identifier("c", "heat_sources")));
    }
}
