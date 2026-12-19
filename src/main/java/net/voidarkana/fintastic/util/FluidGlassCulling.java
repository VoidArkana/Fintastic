package net.voidarkana.fintastic.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.voidarkana.fintastic.common.block.custom.AquariumGlassPane;

/**
 * Single source of truth for "does an aquarium glass hide this fluid face?".
 * Shared by the vanilla LiquidBlockRenderer mixin and the Embeddium FluidRenderer mixin,
 * so both renderers behave identically. Each glass type only hides its own fluid.
 */
public final class FluidGlassCulling {

    private FluidGlassCulling() {}

    /**
     * @param level the world
     * @param pos   position of the block that CONTAINS the fluid
     * @param fluid the fluid being rendered
     * @param side  the face of that fluid block being considered
     * @return true if the face must NOT be rendered
     */
    public static boolean hidesFace(BlockGetter level, BlockPos pos, Fluid fluid, Direction side) {
        final boolean water = fluid.isSame(Fluids.WATER);
        final boolean lava = !water && fluid.isSame(Fluids.LAVA);
        final boolean acid = !water && !lava && fluid.is(FintyTags.Fluid.AC_ACID);
        final boolean soda = !water && !lava && !acid && fluid.is(FintyTags.Fluid.AC_SODA);

        if (!water && !lava && !acid && !soda) {
            return false;
        }

        BlockState neighbor = level.getBlockState(pos.relative(side));

        if (water) {
            BlockState self = level.getBlockState(pos);
            if (neighbor.is(FintyTags.Blocks.AQUARIUM_GLASS_PANES) || neighbor.is(FintyTags.Blocks.AQUARIUM_GLASS)
                    || self.is(FintyTags.Blocks.AQUARIUM_GLASS_PANES)) {
                if (neighbor.getBlock() instanceof AquariumGlassPane) {
                    return side == neighbor.getValue(AquariumGlassPane.FACING).getOpposite();
                } else if (self.getBlock() instanceof AquariumGlassPane) {
                    return side == self.getValue(AquariumGlassPane.FACING);
                } else {
                    return true;
                }
            }
            return false;
        }

        if (lava) {
            return matches(neighbor, null, FintyTags.Blocks.INFERNAL_AQUARIUM_GLASS, side);
        }

        if (acid) {
            return matches(neighbor, level.getBlockState(pos), FintyTags.Blocks.RADON_AQUARIUM_GLASS, side);
        }

        return matches(neighbor, level.getBlockState(pos), FintyTags.Blocks.SUGAR_AQUARIUM_GLASS, side);
    }

    private static boolean matches(BlockState neighbor, BlockState self,
                                   net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag, Direction side) {
        if (neighbor.is(tag) || (self != null && self.is(tag))) {
            if (neighbor.getBlock() instanceof AquariumGlassPane) {
                return side == neighbor.getValue(AquariumGlassPane.FACING).getOpposite();
            }
            return true;
        }
        return false;
    }
}
