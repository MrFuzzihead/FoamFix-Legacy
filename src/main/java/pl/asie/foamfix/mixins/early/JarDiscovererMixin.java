package pl.asie.foamfix.mixins.early;

import java.io.IOException;
import java.io.InputStream;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import cpw.mods.fml.common.discovery.JarDiscoverer;
import pl.asie.foamfix.util.AutoClosingInputStream;

@Mixin(JarDiscoverer.class)
public abstract class JarDiscovererMixin {

    @Redirect(
        method = "discover",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/jar/JarFile;getInputStream(Ljava/util/zip/ZipEntry;)Ljava/io/InputStream;",
            ordinal = 1,
            remap = false),
        remap = false,
        require = 1)
    private InputStream foamfix$autoClose(JarFile jar, ZipEntry entry) throws IOException {
        return new AutoClosingInputStream(jar.getInputStream(entry));
    }
}
