package pl.asie.foamfix.mixins.early;

import net.minecraft.block.BlockHopper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockHopper.class)
public abstract class BlockHopperMixin {

    @Redirect(
        method = "addCollisionBoxesToList",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockHopper;setBlockBounds(FFFFFF)V", ordinal = 5),
        require = 1)
    private void foamfix$skipFullBoundsReset(BlockHopper self, float x1, float y1, float z1, float x2, float y2,
        float z2) {}
}
