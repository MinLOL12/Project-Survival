package com.minlol.projectsurvival;

import com.minlol.projectsurvival.client.HudState;
import com.minlol.projectsurvival.registry.ModItems;
import com.minlol.projectsurvival.system.CalorieSystem;
import com.minlol.projectsurvival.system.DiseaseSystem;
import com.minlol.projectsurvival.system.FoodDictionary;
import com.minlol.projectsurvival.system.HydrationSystem;
import com.minlol.projectsurvival.system.MacroNutrientSystem;
import com.minlol.projectsurvival.system.PlayerSurvivalData;
import com.minlol.projectsurvival.system.TemperatureSystem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProjectSurvival implements ModInitializer {
    public static final String MOD_ID = "project_survival";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.register();
        FoodDictionary.init();
        CalorieSystem.init();
        HydrationSystem.init();
        TemperatureSystem.init();
        DiseaseSystem.init();
        MacroNutrientSystem.init();

        LOGGER.info("Food dictionary loaded with entries for vanilla and Farmer's Delight foods.");

        // Networking: push survival stats to the client for the HUD.
        PayloadTypeRegistry.playS2C().register(HudState.ID, HudState.STREAM_CODEC);

        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager().getPlayerList().forEach(player -> {
            CalorieSystem.tick(player);
            HydrationSystem.tick(player);
            TemperatureSystem.tick(player);
            DiseaseSystem.tick(player);
            MacroNutrientSystem.tick(player);
        }));

        // Sync the HUD ~5 times per second, cheaply.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 4 == 0) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    ServerPlayNetworking.send(player, HudState.fromPlayer(player));
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                PlayerSurvivalData.remove(handler.player.getUuid()));

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (state.getFluidState().getFluid() == Fluids.WATER || world.getFluidState(pos.offset(hitResult.getSide())).getFluid() == Fluids.WATER) {
                HydrationSystem.drinkRawWater(serverPlayer);
                serverPlayer.sendMessage(Text.translatable("message.project_survival.drink_dirty_water"), true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        LOGGER.info("Project Survival loaded: calories, macros (protein/carbs/fat), hydration, temperature, disease, and blinking are enabled. Built on Farmer's Delight Refabricated.");
    }
}
