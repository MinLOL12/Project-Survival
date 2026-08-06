package com.minlol.projectsurvival;

import com.minlol.projectsurvival.registry.ModBlocks;
import com.minlol.projectsurvival.registry.ModItems;
import com.minlol.projectsurvival.system.CalorieSystem;
import com.minlol.projectsurvival.system.DiseaseSystem;
import com.minlol.projectsurvival.system.HydrationSystem;
import com.minlol.projectsurvival.system.TemperatureSystem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;

public class ProjectSurvival implements ModInitializer {
    public static final String MOD_ID = "project_survival";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        GeckoLib.initialize();
        ModBlocks.register();
        ModItems.register();
        CalorieSystem.init();
        HydrationSystem.init();
        TemperatureSystem.init();
        DiseaseSystem.init();

        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager().getPlayerList().forEach(player -> {
            CalorieSystem.tick(player);
            HydrationSystem.tick(player);
            TemperatureSystem.tick(player);
            DiseaseSystem.tick(player);
        }));

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
            // UseBlockCallback supplies a BlockHitResult, so no instanceof pattern is
            // needed here. Keeping this Java 17-compatible also avoids treating the
            // already-known type as an unconditional pattern.
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (state.getFluidState().getFluid() == Fluids.WATER || world.getFluidState(pos.offset(hitResult.getSide())).getFluid() == Fluids.WATER) {
                HydrationSystem.drinkRawWater(serverPlayer);
                serverPlayer.sendMessage(Text.translatable("message.project_survival.drink_dirty_water"), true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        LOGGER.info("Project Survival loaded: calories, thermoregulation, boiling, disease, fire, and blinking are enabled.");
    }
}
