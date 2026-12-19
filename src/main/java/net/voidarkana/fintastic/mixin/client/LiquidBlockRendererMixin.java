package net.voidarkana.fintastic.mixin.client;

import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.voidarkana.fintastic.util.FluidGlassCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla renderer path (used when Embeddium is NOT installed). */
@Mixin(LiquidBlockRenderer.class)
public class LiquidBlockRendererMixin {

    @Inject(method = "shouldRenderFace", cancellable = true, at = @At("TAIL"))
    private static void fintastic$shouldRenderFace(BlockAndTintGetter pLevel, BlockPos pPos, FluidState pFluidState,
                                                   BlockState pBlockState, Direction pSide, FluidState pNeighborFluid,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if (FluidGlassCulling.hidesFace(pLevel, pPos, pFluidState.getType(), pSide)) {
            cir.setReturnValue(false);
        }
    }
}
