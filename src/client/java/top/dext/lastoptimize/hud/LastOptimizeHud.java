package top.dext.lastoptimize.hud;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import top.dext.lastoptimize.LastOptimizeModClient;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

public final class LastOptimizeHud {
    private LastOptimizeHud() {
    }

    public static void render(DrawContext drawContext) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!MinecraftClient.isHudEnabled() || client.textRenderer == null) {
            return;
        }

        OptimizationTier tier = ConfigManager.getTier();
        if (tier == OptimizationTier.STRICT) {
            int width = client.getWindow().getScaledWidth();
            int height = client.getWindow().getScaledHeight();
            drawContext.fill(0, 0, width, height, 0xFF000000);
        }

        if (!ConfigManager.isHudEnabled()) {
            return;
        }

        String tierId = tier.id();
        int fps = client.getCurrentFps();
        double tps = LastOptimizeModClient.getDisplayedTps();
        String tpsText = tps < 0.0D ? "N/A" : String.format(Locale.ROOT, "%.1f", tps);

        drawContext.fill(6, 6, 140, 44, 0x90000000);
        drawContext.drawTextWithShadow(client.textRenderer, Text.literal("LastOptimize [" + tierId + "]"), 10, 10, 0xFFFFFF);
        drawContext.drawTextWithShadow(client.textRenderer, Text.literal("FPS " + fps), 10, 22, 0x7CFFB0);
        drawContext.drawTextWithShadow(client.textRenderer, Text.literal("TPS " + tpsText), 74, 22, 0xFFE082);
    }
}
