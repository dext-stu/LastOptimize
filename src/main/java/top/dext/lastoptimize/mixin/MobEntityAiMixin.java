package top.dext.lastoptimize.mixin;

import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(MobEntity.class)
public abstract class MobEntityAiMixin {
    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$removeAi(CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            ci.cancel();
        }
    }
}
