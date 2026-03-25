package top.dext.lastoptimize;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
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
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (client.inGameHud != null) {
                client.inGameHud.getChatHud().addMessage(Text.literal("LastOptimize: /lastoptimize set <lite|normal|performance|strict>  |  /lastoptimize hud <on|off>"));
            }
        }));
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
        if (tier == OptimizationTier.STRICT && entity != MinecraftClient.getInstance().player) {
            return false;
        }

        double maxDistance = getEntityCullDistance();
        double distanceSquared = relativeX * relativeX + relativeY * relativeY + relativeZ * relativeZ;
        if (distanceSquared > maxDistance * maxDistance) {
            return false;
        }

        if (entity.isGlowing() || entity.hasPassengers() || entity.hasVehicle()) {
            return true;
        }

        double keepRadius = switch (tier) {
            case LITE -> 32.0D;
            case NORMAL -> 20.0D;
            case PERFORMANCE -> 14.0D;
            case STRICT -> 6.0D;
        };
        if (distanceSquared <= keepRadius * keepRadius) {
            return true;
        }

        return isFacingCamera(entity.getPos(), getRearCullAlignment(tier));
    }

    private static double getEntityCullDistance() {
        return switch (ConfigManager.getTier()) {
            case LITE -> 96.0D;
            case NORMAL -> 40.0D;
            case PERFORMANCE -> 24.0D;
            case STRICT -> 12.0D;
        };
    }

    public static boolean shouldRenderBlockEntity(BlockEntity blockEntity) {
        OptimizationTier tier = ConfigManager.getTier();
        if (tier.atLeast(OptimizationTier.PERFORMANCE)) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.getCameraEntity() == null) {
            return true;
        }

        Vec3d target = Vec3d.ofCenter(blockEntity.getPos());
        double distanceSquared = target.squaredDistanceTo(client.getCameraEntity().getPos());
        double maxDistance = switch (tier) {
            case LITE -> 72.0D;
            case NORMAL -> 40.0D;
            case PERFORMANCE -> 0.0D;
            case STRICT -> 0.0D;
        };
        if (distanceSquared > maxDistance * maxDistance) {
            return false;
        }

        double keepRadius = tier == OptimizationTier.LITE ? 20.0D : 14.0D;
        if (distanceSquared <= keepRadius * keepRadius) {
            return true;
        }

        return isFacingCamera(target, tier == OptimizationTier.LITE ? -0.45D : -0.2D);
    }

    public static boolean shouldSpawnParticle(double x, double y, double z) {
        OptimizationTier tier = ConfigManager.getTier();
        if (tier.atLeast(OptimizationTier.NORMAL)) {
            return false;
        }
        if (tier != OptimizationTier.LITE) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null) {
            return true;
        }

        double distanceSquared = camera.squaredDistanceTo(x, y, z);
        if (distanceSquared <= 12.0D * 12.0D) {
            return true;
        }

        int divisor = distanceSquared <= 24.0D * 24.0D ? 2 : 4;
        long hash = Double.doubleToLongBits(x * 31.0D + y * 17.0D + z * 13.0D) ^ tickCounter;
        return Math.floorMod(hash, divisor) == 0L;
    }

    private static double getRearCullAlignment(OptimizationTier tier) {
        return switch (tier) {
            case LITE -> -0.55D;
            case NORMAL -> -0.2D;
            case PERFORMANCE -> -0.15D;
            case STRICT -> 1.0D;
        };
    }

    private static boolean isFacingCamera(Vec3d targetPos, double minimumAlignment) {
        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null) {
            return true;
        }

        Vec3d look = camera.getRotationVector();
        Vec3d toTarget = targetPos.subtract(camera.getPos());
        if (toTarget.lengthSquared() <= 1.0E-6D) {
            return true;
        }

        double alignment = look.normalize().dotProduct(toTarget.normalize());
        return alignment > minimumAlignment;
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
