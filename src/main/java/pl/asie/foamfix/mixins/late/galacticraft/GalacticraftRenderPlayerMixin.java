package pl.asie.foamfix.mixins.late.galacticraft;

import net.minecraft.client.renderer.entity.RenderPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import micdoodle8.mods.galacticraft.core.client.render.entities.RenderPlayerGC;
import pl.asie.foamfix.repack.com.unascribed.ears.Ears;

@Pseudo
@Mixin(value = RenderPlayerGC.class, remap = false)
public abstract class GalacticraftRenderPlayerMixin {

    @Inject(method = "<init>", at = @At("TAIL"), remap = false, require = 1)
    private void foamfix$amendPlayerRenderer(CallbackInfo ci) {
        Ears.amendPlayerRenderer((RenderPlayer) (Object) this);
    }
}
