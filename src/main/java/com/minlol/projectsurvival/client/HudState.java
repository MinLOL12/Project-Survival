package com.minlol.projectsurvival.client;

import com.minlol.projectsurvival.ProjectSurvival;
import com.minlol.projectsurvival.system.CalorieSystem;
import com.minlol.projectsurvival.system.HydrationSystem;
import com.minlol.projectsurvival.system.MacroNutrientSystem;
import com.minlol.projectsurvival.system.PlayerSurvivalData;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Server -> client snapshot of the survival values the HUD needs to render the
 * thirst and macro-nutrient bars. All fractions are normalised to 0..1.
 */
public record HudState(double calories, double hydration, double protein, double carbs, double fat)
        implements CustomPayload {

    public static final CustomPayload.Id<HudState> ID =
            new CustomPayload.Id<>(new Identifier(ProjectSurvival.MOD_ID, "hud_state"));

    public static final PacketCodec<RegistryByteBuf, HudState> STREAM_CODEC = PacketCodec.tuple(
            PacketCodecs.DOUBLE, HudState::calories,
            PacketCodecs.DOUBLE, HudState::hydration,
            PacketCodecs.DOUBLE, HudState::protein,
            PacketCodecs.DOUBLE, HudState::carbs,
            PacketCodecs.DOUBLE, HudState::fat,
            HudState::new);

    public static HudState fromPlayer(ServerPlayerEntity player) {
        PlayerSurvivalData data = PlayerSurvivalData.get(player);
        return new HudState(
                data.calories / CalorieSystem.MAX_CALORIES,
                data.hydration / HydrationSystem.MAX_HYDRATION,
                data.protein / MacroNutrientSystem.MAX_MACRO,
                data.carbs / MacroNutrientSystem.MAX_MACRO,
                data.fat / MacroNutrientSystem.MAX_MACRO);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
