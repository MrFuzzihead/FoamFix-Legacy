package pl.asie.foamfix;

import java.io.File;
import java.util.Arrays;

import net.minecraftforge.common.config.Configuration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.relauncher.FMLInjectionData;
import pl.asie.foamfix.bugfixmod.BugfixModSettings;

/**
 * Loads and holds the FoamFix configuration. Loading is idempotent so early mixin condition checks,
 * the mod pre-initialization event, and tests can all request the same settings safely.
 */
public final class FoamFixConfig {

    private static final Logger LOGGER = LogManager.getLogger("foamfix");

    private static BugfixModSettings settings;
    private static File settingsFile;

    private FoamFixConfig() {}

    public static synchronized void load(File file) {
        if (settings != null && settingsFile != null && settingsFile.equals(file)) return;

        settingsFile = file;
        Configuration config = new Configuration(file);
        config.load();
        BugfixModSettings newSettings = new BugfixModSettings();

        newSettings.gbEnableDebugger = config
            .get(
                "ghostbuster",
                "enableDebugger",
                false,
                "Enable the /ghostbuster command used for logging ghost chunkloading events.")
            .getBoolean(false);
        newSettings.gbDebuggerLogFilePath = config
            .get(
                "ghostbuster",
                "debuggerLogFile",
                "",
                "Path of the log file for /ghostbuster logging; if empty, outputs to Minecraft log file.")
            .getString()
            .trim();
        newSettings.gbDebuggerLogFile = newSettings.gbDebuggerLogFilePath.isEmpty() ? null
            : new File(newSettings.gbDebuggerLogFilePath);
        newSettings.gbEnableFixes = config
            .get(
                "ghostbuster",
                "enableFixes",
                true,
                "Main toggle. If disabled, none of the ghost chunkloading fixes are applied.")
            .getBoolean(true);
        newSettings.gbFixGrassVanilla = config
            .get("ghostbuster", "fixGrassVanilla", true, "Fix ghost chunkloading caused by vanilla grass blocks.")
            .getBoolean(true);
        newSettings.gbFixGrassBOP = config
            .get("ghostbuster", "fixGrassBop", true, "Fix ghost chunkloading caused by Biomes O' Plenty grass blocks.")
            .getBoolean(true);
        newSettings.gbFixFluidsVanilla = config
            .get(
                "ghostbuster",
                "fixFluidsVanilla",
                true,
                "Partially fix ghost chunkloading caused by vanilla fluid flow.")
            .getBoolean(true);
        newSettings.gbFixFluidsModded = config
            .get("ghostbuster", "fixFluidsModded", true, "Fix ghost chunkloading caused by modded fluid blocks.")
            .getBoolean(true);
        newSettings.gbFixVinesVanilla = config
            .get("ghostbuster", "fixVinesVanilla", true, "Fix ghost chunkloading caused by vanilla vine blocks.")
            .getBoolean(true);

        newSettings.bfJarDiscovererMemoryLeakFixEnabled = config
            .get(
                "bugfixes",
                "jarDiscovererMemoryLeakFix",
                true,
                "Fix native memory leak in JarDiscoverer (from Forkage by immibis)")
            .getBoolean(true);
        newSettings.bfSoundSystemUnpauseFixEnabled = config
            .get(
                "bugfixes",
                "soundSystemUnpauseFix",
                true,
                "Fix sounds playing extra times when you close a GUI or unpause the game (from Forkage by immibis)")
            .getBoolean(true);
        newSettings.bfEntityHeldItemNBTRenderFixEnabled = config
            .get(
                "bugfixes",
                "entityHeldItemNBTRenderFix",
                true,
                "Fix items held by mobs not reflecting their NBT status (from Forkage by immibis)")
            .getBoolean(true);
        newSettings.bfAlphaPassTessellatorCrashFixEnabled = config
            .get(
                "bugfixes",
                "tessellatorAlphaPassCrashFix",
                true,
                "Fix PriorityQueue tessellator crash on empty alpha pass.")
            .getBoolean(true);

        newSettings.lwWeakenResourceCache = config
            .get(
                "launchwrapper",
                "weakenResourceCache",
                true,
                "Weaken LaunchWrapper's byte[] resource cache to make it cleanuppable by the GC. Safe.")
            .getBoolean(true);
        newSettings.lwRemovePackageManifestMap = config
            .get(
                "launchwrapper",
                "removePackageManifestMap",
                true,
                "Remove LaunchWrapper package manifest map (which is not used anyway).")
            .getBoolean(true);

        newSettings.ItemHopperBounceFixEnabled = config
            .get(
                "bugfixes",
                "itemBounceHopperFix",
                false,
                "Fix items bouncing around on locked hoppers. (from BugfixMod by williewillus)")
            .getBoolean(false);
        newSettings.ItemStairBounceFixEnabled = config
            .get(
                "bugfixes",
                "itemBounceStairFix",
                false,
                "Fix items bouncing around on stairs. (from BugfixMod by williewillus)")
            .getBoolean(false);
        newSettings.SnowballFixEnabled = config
            .get(
                "bugfixes",
                "snowballFix",
                true,
                "Fix projectiles that deal 0 damage not knocking back players. (from BugfixMod by williewillus)")
            .getBoolean(true);

        newSettings.ArrowDingTweakEnabled = config.get(
            "tweaks",
            "arrowDing",
            false,
            "Emits a 'ding' sound when mobs are hit by an arrow, not just players. (from BugfixMod by williewillus)")
            .getBoolean(false);
        newSettings.ChickenLureTweakEnabled = config.get(
            "tweaks",
            "chickenLureFix",
            false,
            "Adds AI tasks that make chickens attracted to all items they can breed with, not just seeds. (from BugfixMod by williewillus)")
            .getBoolean(false);
        newSettings.VillageAnvilTweakEnabled = config.get(
            "tweaks",
            "villageAnvils",
            false,
            "Blacksmith houses generate with an anvil where there was a double stone slab (which was supposed to be an \"anvil\" anyway). (from BugfixMod by williewillus)")
            .getBoolean(false);

        newSettings.BoatDesyncFixEnabled = config.get(
            "bugfixes",
            "clientBoatDesyncFix",
            true,
            "Reduce the amount of boat desynchronization between client and server. (from BugfixMod by williewillus)")
            .getBoolean(true);
        newSettings.HeartBlinkFixEnabled = config
            .get(
                "bugfixes",
                "clientHeartBlinkFix",
                true,
                "Restore rendering the client-side heart blink. (from BugfixMod by williewillus)")
            .getBoolean(true);
        newSettings.HeartFlashFixEnabled = config
            .get(
                "bugfixes",
                "clientHeartFlashFix",
                true,
                "Restore lost hearts flashing to indicate loss. (from BugfixMod by williewillus)")
            .getBoolean(true);
        newSettings.ToolDesyncFixEnabled = config.get(
            "bugfixes",
            "clientToolDesyncFix",
            true,
            "Fix client-side desynchronization of damaged tools related to Unbreaking enchantments. (from BugfixMod by williewillus)")
            .getBoolean(true);

        newSettings.bfBiblioRCEFixEnabled = config
            .get("bugfixes", "biblioRceExploitFix", true, "Fix BiblioRCE exploit.")
            .getBoolean(true);

        newSettings.mc18SkinSupport = config
            .get("tweaks", "mc18SkinSupport", true, "Add support for Minecraft 1.8+ skins.")
            .getBoolean(true);

        newSettings.clOpenUrlLinux = config
            .get("tweaks", "openUrlLinux", true, "Fix opening URLs on Linux-based installs.")
            .getBoolean(true);

        File gameDir = settingsFile.getParentFile() == null ? null
            : settingsFile.getParentFile()
                .getParentFile();
        String[] gameDirEntries = gameDir == null ? null : gameDir.list();
        if (gameDirEntries == null || !Arrays.asList(gameDirEntries)
            .contains("saves")) {
            LOGGER.info("You probably are on a dedicated server. Disabling client fixes");
            newSettings.BoatDesyncFixEnabled = false;
            newSettings.HeartBlinkFixEnabled = false;
            newSettings.HeartFlashFixEnabled = false;
        }

        config.save();
        settings = newSettings;
    }

    public static synchronized BugfixModSettings getSettings() {
        if (settings == null) {
            load(resolveGameConfigFile());
        }
        return settings;
    }

    public static synchronized File getSettingsFile() {
        getSettings();
        return settingsFile;
    }

    public static synchronized void reset() {
        settings = null;
        settingsFile = null;
    }

    private static File resolveGameConfigFile() {
        try {
            Object[] injectionData = FMLInjectionData.data();
            if (injectionData != null && injectionData.length > 6 && injectionData[6] instanceof File) {
                return new File((File) injectionData[6], "config/foamfix.cfg");
            }
        } catch (Throwable ignored) {
            // Outside FML (for example unit tests): fall back to the working directory.
        }
        return new File("config/foamfix.cfg");
    }
}
