package pl.asie.foamfix.bugfixmod.coremod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.util.HashMap;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import cpw.mods.fml.relauncher.FMLInjectionData;

public class BugfixModClassTransformerTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private BugfixModClassTransformer previousInstance;
    private File previousMinecraftHome;

    @Before
    public void setUp() throws Exception {
        previousInstance = BugfixModClassTransformer.instance;
        BugfixModClassTransformer.instance = null;
        previousMinecraftHome = (File) getInjectionField("minecraftHome");
        // Forge's Configuration constructor resolves paths against FMLInjectionData's minecraft home.
        setInjectionField("minecraftHome", temporaryFolder.getRoot());
        resetMappingRegistry();
    }

    @After
    public void tearDown() throws Exception {
        BugfixModClassTransformer.instance = previousInstance;
        setInjectionField("minecraftHome", previousMinecraftHome);
        resetMappingRegistry();
    }

    @Test
    public void defaultConfigLoadsClientDefaults() throws Exception {
        File root = temporaryFolder.newFolder("clientRoot");
        File configDir = new File(root, "config");
        assertTrue(configDir.mkdirs());
        assertTrue(new File(root, "saves").mkdirs());

        BugfixModClassTransformer transformer = new BugfixModClassTransformer();
        transformer.settingsFile = new File(configDir, "foamfix.cfg");
        transformer.initialize(false);

        assertNotNull(transformer.settings);
        assertTrue(transformer.settingsFile.isFile());
        assertTrue(transformer.settingsFile.length() > 0L);

        assertFalse(transformer.settings.gbEnableDebugger);
        assertEquals("", transformer.settings.gbDebuggerLogFilePath);
        assertNull(transformer.settings.gbDebuggerLogFile);
        assertTrue(transformer.settings.gbEnableFixes);
        assertTrue(transformer.settings.gbFixGrassVanilla);
        assertTrue(transformer.settings.gbFixGrassBOP);
        assertTrue(transformer.settings.gbFixFluidsVanilla);
        assertTrue(transformer.settings.gbFixFluidsModded);
        assertTrue(transformer.settings.gbFixVinesVanilla);

        assertTrue(transformer.settings.bfJarDiscovererMemoryLeakFixEnabled);
        assertTrue(transformer.settings.bfSoundSystemUnpauseFixEnabled);
        assertTrue(transformer.settings.bfEntityHeldItemNBTRenderFixEnabled);
        assertTrue(transformer.settings.bfAlphaPassTessellatorCrashFixEnabled);
        assertTrue(transformer.settings.lwWeakenResourceCache);
        assertTrue(transformer.settings.lwRemovePackageManifestMap);

        assertFalse(transformer.settings.ItemHopperBounceFixEnabled);
        assertFalse(transformer.settings.ItemStairBounceFixEnabled);
        assertTrue(transformer.settings.SnowballFixEnabled);
        assertFalse(transformer.settings.ArrowDingTweakEnabled);
        assertFalse(transformer.settings.ChickenLureTweakEnabled);
        assertFalse(transformer.settings.VillageAnvilTweakEnabled);
        assertTrue(transformer.settings.BoatDesyncFixEnabled);
        assertTrue(transformer.settings.HeartBlinkFixEnabled);
        assertTrue(transformer.settings.HeartFlashFixEnabled);
        assertTrue(transformer.settings.ToolDesyncFixEnabled);
        assertTrue(transformer.settings.bfLog4JExploitFixEnabled);
        assertTrue(transformer.settings.bfBiblioRCEFixEnabled);
        assertTrue(transformer.settings.mc18SkinSupport);
        assertTrue(transformer.settings.clOpenUrlLinux);

        assertFalse(MappingRegistry.isObf());
        assertFalse(transformer.applyEarsPatch());
    }

    @Test
    public void dedicatedServerDisablesClientOnlyFixes() throws Exception {
        File root = temporaryFolder.newFolder("serverRoot");
        File configDir = new File(root, "config");
        assertTrue(configDir.mkdirs());

        BugfixModClassTransformer transformer = new BugfixModClassTransformer();
        transformer.settingsFile = new File(configDir, "foamfix.cfg");
        transformer.initialize(false);

        assertFalse(transformer.settings.BoatDesyncFixEnabled);
        assertFalse(transformer.settings.HeartBlinkFixEnabled);
        assertFalse(transformer.settings.HeartFlashFixEnabled);
        assertTrue(transformer.settings.ToolDesyncFixEnabled);
        assertTrue(transformer.settings.SnowballFixEnabled);
    }

    @Test
    public void transformIsPassThroughBeforeInitialization() {
        BugfixModClassTransformer transformer = new BugfixModClassTransformer();
        byte[] bytes = new byte[] { 1, 2, 3 };

        assertSame(bytes, transformer.transform("example.Test", "example.Test", bytes));
    }

    private static void resetMappingRegistry() throws Exception {
        setStatic("fieldMap", new HashMap<String, String>());
        setStatic("methodMap", new HashMap<String, String>());
        setStatic("hasInit", false);
        setStatic("isObf", false);
    }

    private static void setStatic(String name, Object value) throws Exception {
        Field field = MappingRegistry.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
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
