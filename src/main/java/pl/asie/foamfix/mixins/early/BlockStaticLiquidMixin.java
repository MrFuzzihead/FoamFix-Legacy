package pl.asie.foamfix.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import pl.asie.foamfix.ghostbuster.GhostBusterSafeAccessors;

@Mixin(BlockStaticLiquid.class)
public abstract class BlockStaticLiquidMixin {

    @Redirect(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"),
        require = 1)
    private Block foamfix$safeGetBlock(World world, int x, int y, int z) {
        return GhostBusterSafeAccessors.getBlock(world, x, y, z);
    }

    @Redirect(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isAirBlock(III)Z"),
        require = 1)
    private boolean foamfix$safeIsAirBlock(World world, int x, int y, int z) {
        return GhostBusterSafeAccessors.isAirBlock(world, x, y, z);
    }

    @Redirect(
        method = "isFlammable",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"),
        require = 1)
    private Block foamfix$safeGetFlammableBlock(World world, int x, int y, int z) {
        return GhostBusterSafeAccessors.getBlock(world, x, y, z);
    }
}
