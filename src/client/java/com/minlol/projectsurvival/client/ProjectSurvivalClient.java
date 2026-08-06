package com.minlol.projectsurvival.client;

import com.minlol.projectsurvival.client.render.CookingPotRenderer;
import com.minlol.projectsurvival.client.render.RealisticCampfireRenderer;
import com.minlol.projectsurvival.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.BlockHitResult;
import java.util.Random;

public class ProjectSurvivalClient implements ClientModInitializer {
    private int ticksUntilBlink = 60;
    private int blinkTicks = 0;
    private int focusedTicks = 0;
    private final Random random = new Random(9121201L);

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(ModBlocks.REALISTIC_CAMPFIRE_ENTITY, RealisticCampfireRenderer::new);
        BlockEntityRendererRegistry.register(ModBlocks.COOKING_POT_ENTITY, CookingPotRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(this::tickBlinking);
        HudRenderCallback.EVENT.register(this::renderBlink);
    }

    private void tickBlinking(MinecraftClient client) {
        if (client.player == null || client.isPaused()) return;
        boolean focusedOnTask = client.options.attackKey.isPressed() && client.crosshairTarget instanceof BlockHitResult;
        if (focusedOnTask) {
            focusedTicks++;
            if (focusedTicks > 60) return; // Tunnel vision: blink is postponed while chopping/mining.
        } else if (focusedTicks > 60) {
            ticksUntilBlink = 40 + random.nextInt(140); // 2-9 seconds after the task ends.
            focusedTicks = 0;
        }
        if (blinkTicks > 0) { blinkTicks--; return; }
        ticksUntilBlink--;
        if (ticksUntilBlink <= 0) {
            blinkTicks = 4 + random.nextInt(5); // short black eyelid interval, deterministic but varied.
            ticksUntilBlink = 20 + random.nextInt(140); // 1-8 seconds.
        }
    }

    private void renderBlink(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || blinkTicks <= 0) return;
        int alpha = blinkTicks > 2 ? 230 : 170;
        int color = (alpha << 24);
        context.fill(0, 0, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight(), color);
    }
}
