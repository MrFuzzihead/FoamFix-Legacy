package pl.asie.foamfix.mixins.early;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.shader.TesselatorVertexState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Tessellator.class)
public abstract class TessellatorMixin {

    @Shadow
    protected int rawBufferIndex;

    @Shadow
    protected int vertexCount;

    @Shadow
    protected boolean hasTexture;

    @Shadow
    protected boolean hasBrightness;

    @Shadow
    protected boolean hasNormals;

    @Shadow
    protected boolean hasColor;

    @Inject(method = "getVertexState", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$emptyAlphaPass(float x, float y, float z, CallbackInfoReturnable<TesselatorVertexState> cir) {
        if (this.rawBufferIndex <= 0) {
            cir.setReturnValue(
                new TesselatorVertexState(
                    new int[0],
                    0,
                    this.vertexCount,
                    this.hasTexture,
                    this.hasBrightness,
                    this.hasNormals,
                    this.hasColor));
        }
    }
}
