package pl.asie.foamfix.mixins.early;

import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import pl.asie.foamfix.repack.com.unascribed.ears.Ears;

@Mixin(RenderPlayer.class)
public abstract class RenderPlayerMixin {

    @Inject(method = "<init>", at = @At("TAIL"), require = 1)
    private void foamfix$amendPlayerRenderer(CallbackInfo ci) {
        Ears.amendPlayerRenderer((RenderPlayer) (Object) this);
    }

    @Inject(method = "renderFirstPersonArm", at = @At("HEAD"), require = 1)
    private void foamfix$earsBeforeRender(EntityPlayer player, CallbackInfo ci) {
        Ears.beforeRender((RenderPlayer) (Object) this, player);
    }

    @Inject(method = "renderFirstPersonArm", at = @At("RETURN"), require = 1)
    private void foamfix$earsRenderArm(EntityPlayer player, CallbackInfo ci) {
        Ears.renderFirstPersonArm((RenderPlayer) (Object) this, player);
    }
}
