package top.dext.lastoptimize.mixin;

import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorStructureMixin {
    @Inject(method = "setStructureStarts", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$stopStructureStarts(
        DynamicRegistryManager registryManager,
        StructurePlacementCalculator structurePlacementCalculator,
        StructureAccessor structureAccessor,
        Chunk chunk,
        StructureTemplateManager structureTemplateManager,
        CallbackInfo ci
    ) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            chunk.setStructureStarts(java.util.Collections.emptyMap());
            ci.cancel();
        }
    }

    @Inject(method = "addStructureReferences", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$stopStructureReferences(StructureWorldAccess world, StructureAccessor structureAccessor, Chunk chunk, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.NORMAL)) {
            chunk.setStructureReferences(java.util.Collections.emptyMap());
            ci.cancel();
        }
    }

    @Inject(method = "generateFeatures", at = @At("HEAD"), cancellable = true)
    private void lastoptimize$skipFeatures(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor, CallbackInfo ci) {
        if (ConfigManager.getTier().atLeast(OptimizationTier.PERFORMANCE)) {
            ci.cancel();
        }
    }
}
