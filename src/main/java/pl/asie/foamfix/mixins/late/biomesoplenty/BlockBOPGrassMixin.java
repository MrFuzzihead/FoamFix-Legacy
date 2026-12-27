package pl.asie.foamfix.mixins.late.biomesoplenty;

import java.util.Random;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import biomesoplenty.common.blocks.BlockBOPGrass;
import pl.asie.foamfix.ghostbuster.GhostBusterSafeAccessors;

@Pseudo
@Mixin(value = BlockBOPGrass.class, remap = false)
public abstract class BlockBOPGrassMixin {

    @Inject(
        method = "func_149674_a(Lnet/minecraft/world/World;IIILjava/util/Random;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0)
    private void foamfix$skipUnloadedUpdateSrg(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!GhostBusterSafeAccessors.isAreaLoaded(world, x, y, z, 3)) ci.cancel();
    }

    @Inject(
        method = "updateTick(Lnet/minecraft/world/World;IIILjava/util/Random;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0)
    private void foamfix$skipUnloadedUpdateMcp(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!GhostBusterSafeAccessors.isAreaLoaded(world, x, y, z, 3)) ci.cancel();
    }
}
