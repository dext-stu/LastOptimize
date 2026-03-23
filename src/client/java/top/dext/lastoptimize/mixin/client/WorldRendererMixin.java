package top.dext.lastoptimize.mixin.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipWholeWorldRender(RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (ConfigManager.getTier() == OptimizationTier.STRICT) {
            ci.cancel();
        }
    }

    @Inject(method = "tickRainSplashing", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipRainSplash(Camera camera, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipWorldRendererTick(CallbackInfo ci) {
        if (ConfigManager.getTier() == OptimizationTier.STRICT) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipSky(Matrix4f positionMatrix, Matrix4f projectionMatrix, float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipClouds(MatrixStack matrices, Matrix4f positionMatrix, Matrix4f projectionMatrix, float tickDelta, double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "getViewDistance", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$capInternalViewDistance(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Double> cir) {
        OptimizationTier tier = ConfigManager.getTier();
        if (tier == OptimizationTier.PERFORMANCE) {
            cir.setReturnValue(1.0D);
        } else if (tier == OptimizationTier.STRICT) {
            cir.setReturnValue(1.0D);
        }
    }
}
