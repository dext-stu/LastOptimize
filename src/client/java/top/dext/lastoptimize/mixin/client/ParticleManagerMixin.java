package top.dext.lastoptimize.mixin.client;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.LastOptimizeModClient;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;)V", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelEmitter(Entity entity, ParticleEffect parameters, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }

    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelEmitterTimed(Entity entity, ParticleEffect parameters, int maxAge, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelEffectParticle(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        if (!LastOptimizeModClient.shouldSpawnParticle(x, y, z)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelBuiltParticle(Particle particle, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }

    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelBreakParticles(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }

    @Inject(method = "addBlockBreakingParticles", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$cancelHitParticles(BlockPos pos, Direction direction, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }
}
