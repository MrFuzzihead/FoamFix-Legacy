package pl.asie.foamfix.mixins.late.bibliocraft;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import jds.bibliocraft.FileUtil;
import pl.asie.foamfix.ProxyCommon;

@Pseudo
@Mixin(value = FileUtil.class, remap = false)
public abstract class FileUtilMixin {

    @Redirect(
        method = { "isBookSaved", "saveBook", "loadBook", "getSaveDir", "getAuthorList", "getPublistList",
            "addPublicPrivateFieldToBook", "deleteBook", "updatePublicFlag", "saveNBTtoFile", "saveBookMeta",
            "getBookType", "loadBookNBT" },
        at = @At(value = "NEW", target = "(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;", remap = false),
        remap = false,
        require = 1)
    private File foamfix$createSafeFile(File parent, String child) {
        return ProxyCommon.createFileSafe(parent, child);
    }

    @Redirect(
        method = { "isBookSaved", "saveBook", "loadBook", "getSaveDir", "getAuthorList", "getPublistList",
            "addPublicPrivateFieldToBook", "deleteBook", "updatePublicFlag", "saveNBTtoFile", "saveBookMeta",
            "getBookType", "loadBookNBT" },
        at = @At(value = "NEW", target = "(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;", remap = false),
        remap = false,
        require = 0)
    private File foamfix$createSafeFileFromStrings(String parent, String child) {
        return ProxyCommon.createFileSafe(parent, child);
    }
}
