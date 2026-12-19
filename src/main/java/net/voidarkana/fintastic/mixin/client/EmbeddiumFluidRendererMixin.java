package net.voidarkana.fintastic.mixin.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.voidarkana.fintastic.util.FluidGlassCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Embeddium replaces vanilla's LiquidBlockRenderer, so the vanilla mixin never runs.
 * This hooks Embeddium's own occlusion check instead.
 * @Pseudo: silently skipped when Embeddium is not installed (no compile-time dependency).
 */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.FluidRenderer", remap = false)
public class EmbeddiumFluidRendererMixin {

    @Inject(method = "isFluidOccluded", at = @At("HEAD"), cancellable = true, remap = false)
    private void fintastic$isFluidOccluded(BlockAndTintGetter world, int x, int y, int z, Direction dir, Fluid fluid,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (FluidGlassCulling.hidesFace(world, new BlockPos(x, y, z), fluid, dir)) {
            cir.setReturnValue(true);
        }
    }
}
