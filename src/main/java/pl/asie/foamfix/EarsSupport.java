package pl.asie.foamfix;

import com.gtnewhorizon.gtnhmixins.core.GTNHMixinsCore;

import pl.asie.foamfix.bugfixmod.BugfixModSettings;

/**
 * Decides whether the bundled Ears 1.8-skin support should be enabled. The Ears mixins are selected
 * with the same conditions in {@code Mixins}, so both stay in sync.
 */
public final class EarsSupport {

    private EarsSupport() {}

    public static boolean isActive() {
        return isActive(GTNHMixinsCore.isObf());
    }

    public static boolean isActive(boolean obfuscated) {
        BugfixModSettings settings = FoamFixConfig.getSettings();
        if (settings == null || !settings.mc18SkinSupport || !obfuscated) return false;
        if (isClassPresent("com.unascribed.ears.Ears")) return false;
        if (isClassPresent("api.player.render.RenderPlayerAPI")) return false;
        return true;
    }

    public static boolean isClassPresent(String className) {
        String resource = className.replace('.', '/') + ".class";
        ClassLoader loader = EarsSupport.class.getClassLoader();
        return loader != null ? loader.getResource(resource) != null : ClassLoader.getSystemResource(resource) != null;
    }
}
