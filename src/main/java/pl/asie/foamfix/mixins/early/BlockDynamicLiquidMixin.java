package pl.asie.foamfix.mixins.early;

import java.util.Random;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import pl.asie.foamfix.ghostbuster.GhostBusterSafeAccessors;

@Mixin(BlockDynamicLiquid.class)
public abstract class BlockDynamicLiquidMixin {

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$skipUnloadedUpdate(World worldIn, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!GhostBusterSafeAccessors.isAreaLoaded(worldIn, x, y, z, 4)) ci.cancel();
    }
}
