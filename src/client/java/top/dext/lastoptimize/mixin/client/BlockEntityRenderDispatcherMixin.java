package top.dext.lastoptimize.mixin.client;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.dext.lastoptimize.LastOptimizeModClient;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void lastoptimize$skipBlockEntityRender(E blockEntity, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        if (!LastOptimizeModClient.shouldRenderBlockEntity(blockEntity)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void lastoptimize$skipBlockEntityRenderEntity(E blockEntity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, CallbackInfoReturnable<Boolean> cir) {
        if (!LastOptimizeModClient.shouldRenderBlockEntity(blockEntity)) {
            cir.setReturnValue(false);
        }
    }
}
