package pl.asie.foamfix.mixins.early;

import java.awt.image.BufferedImage;

import net.minecraft.client.renderer.ThreadDownloadImageData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import pl.asie.foamfix.repack.com.unascribed.ears.Ears;

@Mixin(ThreadDownloadImageData.class)
public abstract class ThreadDownloadImageDataMixin {

    @Inject(method = "setBufferedImage", at = @At("HEAD"), require = 1)
    private void foamfix$checkSkin(BufferedImage image, CallbackInfo ci) {
        Ears.checkSkin((ThreadDownloadImageData) (Object) this, image);
    }
}
