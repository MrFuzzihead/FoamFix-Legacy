package pl.asie.foamfix.mixins.early;

import java.awt.image.BufferedImage;

import net.minecraft.client.renderer.ImageBufferDownload;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import pl.asie.foamfix.repack.com.unascribed.ears.Ears;

@Mixin(ImageBufferDownload.class)
public abstract class ImageBufferDownloadMixin {

    @Inject(method = "parseUserSkin", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$interceptParseUserSkin(BufferedImage image, CallbackInfoReturnable<BufferedImage> cir) {
        cir.setReturnValue(Ears.interceptParseUserSkin((ImageBufferDownload) (Object) this, image));
    }
}
