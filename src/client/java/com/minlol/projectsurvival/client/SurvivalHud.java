package com.minlol.projectsurvival.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * Renders the Project Survival HUD: a thirst (water) bar plus three
 * macronutrient bars (protein / carbs / fat), drawn above the hotbar to the
 * right of the vanilla health/hunger armor area.
 */
final class SurvivalHud {
    private SurvivalHud() {}

    private static final int BAR_WIDTH = 70;
    private static final int BAR_HEIGHT = 5;
    private static final int GAP = 3;

    // Reused sprite-less colours.
    private static final int BACK = 0x80000000;
    private static final int THIRST = 0xFF3A9BE6;
    private static final int PROTEIN = 0xFFE06A5B; // red-ish (meat)
    private static final int CARBS = 0xFFE8C24B;   // gold (bread/grains)
    private static final int FAT = 0xFFF2E2B0;     // cream (fat/oil)

    static void render(DrawContext context, HudState state) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        TextRenderer tr = mc.textRenderer;

        // Anchor just above the hotbar on the right side, in the same column as
        // the vanilla hunger/armor/air bars.
        int barRight = width / 2 + 91; // vanilla right-edge of the hunger bar
        int y = height - 39;
        if (mc.player.getAir() < mc.player.getMaxAir()) y -= 10;

        // Thirst bar first, then the three macro bars stacked underneath. All
        // labels sit to the RIGHT so the bars line up vertically.
        drawBar(context, tr, barRight, y, Text.translatable("hud.project_survival.thirst"),
                state.hydration(), THIRST);
        y += BAR_HEIGHT + GAP;
        drawBar(context, tr, barRight, y, Text.translatable("hud.project_survival.protein"),
                state.protein(), PROTEIN);
        y += BAR_HEIGHT + GAP;
        drawBar(context, tr, barRight, y, Text.translatable("hud.project_survival.carbs"),
                state.carbs(), CARBS);
        y += BAR_HEIGHT + GAP;
        drawBar(context, tr, barRight, y, Text.translatable("hud.project_survival.fat"),
                state.fat(), FAT);
    }

    private static void drawBar(DrawContext context, TextRenderer tr, int barRight, int y,
                                Text label, double fraction, int color) {
        fraction = Math.max(0.0, Math.min(1.0, fraction));
        int barX = barRight - BAR_WIDTH;
        drawFilledBar(context, barX, y, fraction, color);
        // Label to the right of the bar, vertically centred on it.
        context.drawTextWithShadow(tr, label, barRight + GAP, y - 1, 0xFFFFFFFF);
    }

    private static void drawFilledBar(DrawContext context, int x, int y, double fraction, int color) {
        context.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, 0xFF000000);
        context.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BACK);
        int filled = (int) Math.round(BAR_WIDTH * fraction);
        if (filled > 0) {
            context.fill(x, y, x + filled, y + BAR_HEIGHT, color);
            // highlight line for a slight bevel
            context.fill(x, y, x + filled, y + 1, 0x40FFFFFF);
        }
    }
}
