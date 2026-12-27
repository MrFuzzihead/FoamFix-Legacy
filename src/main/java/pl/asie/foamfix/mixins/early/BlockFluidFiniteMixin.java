package pl.asie.foamfix.mixins.early;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import pl.asie.foamfix.ghostbuster.GhostBusterSafeAccessors;

@Mixin(BlockFluidFinite.class)
public abstract class BlockFluidFiniteMixin {

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$skipUnloadedUpdate(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!GhostBusterSafeAccessors.isAreaLoaded(world, x, y, z, 1)) ci.cancel();
    }
}
