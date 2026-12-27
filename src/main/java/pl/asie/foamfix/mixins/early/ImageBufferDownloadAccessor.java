package pl.asie.foamfix.mixins.early;

import net.minecraft.client.renderer.ImageBufferDownload;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ImageBufferDownload.class)
public interface ImageBufferDownloadAccessor {

    @Accessor("imageWidth")
    int foamfix$getImageWidth();

    @Accessor("imageWidth")
    void foamfix$setImageWidth(int width);

    @Accessor("imageHeight")
    int foamfix$getImageHeight();

    @Accessor("imageHeight")
    void foamfix$setImageHeight(int height);

    @Accessor("imageData")
    void foamfix$setImageData(int[] data);

    @Invoker("setAreaOpaque")
    void foamfix$setAreaOpaque(int x1, int y1, int x2, int y2);

    @Invoker("setAreaTransparent")
    void foamfix$setAreaTransparent(int x1, int y1, int x2, int y2);
}
