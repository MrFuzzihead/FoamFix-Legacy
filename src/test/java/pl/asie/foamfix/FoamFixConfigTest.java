package pl.asie.foamfix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import cpw.mods.fml.relauncher.FMLInjectionData;
import pl.asie.foamfix.bugfixmod.BugfixModSettings;

public class FoamFixConfigTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private File previousMinecraftHome;

    @Before
    public void setUp() throws Exception {
        previousMinecraftHome = (File) getInjectionField("minecraftHome");
        setInjectionField("minecraftHome", temporaryFolder.getRoot());
        FoamFixConfig.reset();
    }

    @After
    public void tearDown() throws Exception {
        FoamFixConfig.reset();
        setInjectionField("minecraftHome", previousMinecraftHome);
    }

    @Test
    public void defaultConfigLoadsClientDefaults() throws Exception {
        File root = temporaryFolder.newFolder("clientRoot");
        File configDir = new File(root, "config");
        assertTrue(configDir.mkdirs());
        assertTrue(new File(root, "saves").mkdirs());
        File configFile = new File(configDir, "foamfix.cfg");

        FoamFixConfig.load(configFile);
        BugfixModSettings settings = FoamFixConfig.getSettings();

        assertNotNull(settings);
        assertTrue(configFile.isFile());
        assertTrue(configFile.length() > 0L);
        assertEquals(configFile, FoamFixConfig.getSettingsFile());

        assertFalse(settings.gbEnableDebugger);
        assertEquals("", settings.gbDebuggerLogFilePath);
        assertNull(settings.gbDebuggerLogFile);
        assertTrue(settings.gbEnableFixes);
        assertTrue(settings.gbFixGrassVanilla);
        assertTrue(settings.gbFixGrassBOP);
        assertTrue(settings.gbFixFluidsVanilla);
        assertTrue(settings.gbFixFluidsModded);
        assertTrue(settings.gbFixVinesVanilla);

        assertTrue(settings.bfJarDiscovererMemoryLeakFixEnabled);
        assertTrue(settings.bfSoundSystemUnpauseFixEnabled);
        assertTrue(settings.bfEntityHeldItemNBTRenderFixEnabled);
        assertTrue(settings.bfAlphaPassTessellatorCrashFixEnabled);
        assertTrue(settings.lwWeakenResourceCache);
        assertTrue(settings.lwRemovePackageManifestMap);

        assertFalse(settings.ItemHopperBounceFixEnabled);
        assertFalse(settings.ItemStairBounceFixEnabled);
        assertTrue(settings.SnowballFixEnabled);
        assertFalse(settings.ArrowDingTweakEnabled);
        assertFalse(settings.ChickenLureTweakEnabled);
        assertFalse(settings.VillageAnvilTweakEnabled);
        assertTrue(settings.BoatDesyncFixEnabled);
        assertTrue(settings.HeartBlinkFixEnabled);
        assertTrue(settings.HeartFlashFixEnabled);
        assertTrue(settings.ToolDesyncFixEnabled);
        assertTrue(settings.bfBiblioRCEFixEnabled);
        assertTrue(settings.mc18SkinSupport);
        assertTrue(settings.clOpenUrlLinux);

        FoamFixConfig.load(configFile);
        assertSame(settings, FoamFixConfig.getSettings());
    }

    @Test
    public void dedicatedServerDisablesClientOnlyFixes() throws Exception {
        File root = temporaryFolder.newFolder("serverRoot");
        File configDir = new File(root, "config");
        assertTrue(configDir.mkdirs());

        FoamFixConfig.load(new File(configDir, "foamfix.cfg"));
        BugfixModSettings settings = FoamFixConfig.getSettings();

        assertFalse(settings.BoatDesyncFixEnabled);
        assertFalse(settings.HeartBlinkFixEnabled);
        assertFalse(settings.HeartFlashFixEnabled);
        assertTrue(settings.ToolDesyncFixEnabled);
        assertTrue(settings.SnowballFixEnabled);
        assertTrue(settings.bfJarDiscovererMemoryLeakFixEnabled);
    }

    @Test
    public void customValuesOverrideDefaults() throws Exception {
        File root = temporaryFolder.newFolder("customRoot");
        File configDir = new File(root, "config");
        assertTrue(configDir.mkdirs());
        assertTrue(new File(root, "saves").mkdirs());
        File configFile = new File(configDir, "foamfix.cfg");
        // Write the values in Forge's simple config format, then confirm the loader reads them.
        java.nio.file.Files.write(
            configFile.toPath(),
            ("bugfixes {\n" + "    B:snowballFix=false\n"
                + "    B:itemBounceHopperFix=true\n"
                + "}\n"
                + "tweaks {\n"
                + "    B:arrowDing=true\n"
                + "}\n"
                + "ghostbuster {\n"
                + "    B:enableDebugger=true\n"
                + "}\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));

        FoamFixConfig.load(configFile);
        BugfixModSettings settings = FoamFixConfig.getSettings();

        assertFalse(settings.SnowballFixEnabled);
        assertTrue(settings.ItemHopperBounceFixEnabled);
        assertTrue(settings.ArrowDingTweakEnabled);
        assertTrue(settings.gbEnableDebugger);
    }

    private static Object getInjectionField(String name) throws Exception {
        Field field = FMLInjectionData.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setInjectionField(String name, Object value) throws Exception {
        Field field = FMLInjectionData.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
