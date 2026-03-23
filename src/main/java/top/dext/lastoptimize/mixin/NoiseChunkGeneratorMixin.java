package top.dext.lastoptimize.mixin;

import java.util.concurrent.CompletableFuture;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;
import top.dext.lastoptimize.logic.LastOptimizeChunkGenerator;

@Mixin(NoiseChunkGenerator.class)
public abstract class NoiseChunkGeneratorMixin {
    @Inject(method = "populateNoise", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$replaceNoiseGeneration(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk, CallbackInfoReturnable<CompletableFuture<Chunk>> cir) {
        OptimizationTier tier = ConfigManager.getTier();
        if (!tier.atLeast(OptimizationTier.PERFORMANCE)) {
            return;
        }

        LastOptimizeChunkGenerator.generateOptimizedTerrain(chunk, chunk.getPos().toLong(), tier);
        cir.setReturnValue(CompletableFuture.completedFuture(chunk));
    }

    @Inject(method = "buildSurface(Lnet/minecraft/world/ChunkRegion;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/gen/noise/NoiseConfig;Lnet/minecraft/world/chunk/Chunk;)V", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipSurfaceBuild(net.minecraft.world.ChunkRegion region, StructureAccessor structureAccessor, NoiseConfig noiseConfig, Chunk chunk, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "carve", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipCarvers(net.minecraft.world.ChunkRegion region, long seed, NoiseConfig noiseConfig, net.minecraft.world.biome.source.BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, net.minecraft.world.gen.GenerationStep.Carver carverStep, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }

    @Inject(method = "populateEntities", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipEntityPopulation(net.minecraft.world.ChunkRegion region, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }
}
