package pl.asie.foamfix.mixins.early;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import pl.asie.foamfix.ghostbuster.GhostBusterLogger;

@Mixin(ChunkProviderServer.class)
public abstract class ChunkProviderServerMixin {

    @Inject(method = "provideChunk", at = @At("HEAD"), require = 1)
    private void foamfix$logGhostChunk(int x, int z, CallbackInfoReturnable<Chunk> cir) {
        GhostBusterLogger.onProvideChunk((ChunkProviderServer) (Object) this, x, z);
    }
}
