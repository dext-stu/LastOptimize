package top.dext.lastoptimize;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;
import top.dext.lastoptimize.hud.LastOptimizeHud;

public final class LastOptimizeModClient implements ClientModInitializer {
    private static int tickCounter;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        ClientTickEvents.END_CLIENT_TICK.register(LastOptimizeModClient::onClientTick);
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> LastOptimizeHud.render(drawContext));
    }

    private static void onClientTick(MinecraftClient client) {
        tickCounter++;
        if (tickCounter % 20 == 0) {
            ConfigManager.reloadIfChanged();
        }

        if (client.options == null) {
            return;
        }

        applyClientCaps(client, ConfigManager.getTier());
    }

    private static void applyClientCaps(MinecraftClient client, OptimizationTier tier) {
        client.chunkCullingEnabled = true;
    }

    public static boolean shouldRenderEntity(Entity entity, double relativeX, double relativeY, double relativeZ) {
        OptimizationTier tier = ConfigManager.getTier();
        if (tier == OptimizationTier.LITE) {
            return true;
        }

        if (tier == OptimizationTier.STRICT && entity != MinecraftClient.getInstance().player) {
            return false;
        }

        double maxDistance = getEntityCullDistance();
        double distanceSquared = relativeX * relativeX + relativeY * relativeY + relativeZ * relativeZ;
        if (distanceSquared > maxDistance * maxDistance) {
            return false;
        }

        if (distanceSquared < 196.0D) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null) {
            return true;
        }

        Vec3d look = camera.getRotationVector();
        Vec3d toEntity = entity.getPos().subtract(camera.getPos());
        if (toEntity.lengthSquared() <= 1.0E-6D) {
            return true;
        }

        double alignment = look.normalize().dotProduct(toEntity.normalize());
        return alignment > -0.15D;
    }

    private static double getEntityCullDistance() {
        return switch (ConfigManager.getTier()) {
            case LITE -> Double.MAX_VALUE;
            case NORMAL -> 40.0D;
            case PERFORMANCE -> 24.0D;
            case STRICT -> 12.0D;
        };
    }

    public static double getDisplayedTps() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!client.isIntegratedServerRunning() || client.getServer() == null) {
            return -1.0D;
        }

        double mspt = Math.max(client.getServer().getAverageTickTime(), 0.01F);
        return Math.min(20.0D, 1000.0D / mspt);
    }
}
