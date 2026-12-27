package pl.asie.foamfix.mixins.early;

import net.minecraft.block.BlockStairs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockStairs.class)
public abstract class BlockStairsMixin {

    @Redirect(
        method = "addCollisionBoxesToList",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockStairs;setBlockBounds(FFFFFF)V"),
        require = 1)
    private void foamfix$skipFullBoundsReset(BlockStairs self, float x1, float y1, float z1, float x2, float y2,
        float z2) {}
}
