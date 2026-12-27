package pl.asie.foamfix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import cpw.mods.fml.relauncher.FMLInjectionData;

public class EarsSupportTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private File previousMinecraftHome;

    @Before
    public void setUp() throws Exception {
        previousMinecraftHome = (File) getInjectionField("minecraftHome");
        setInjectionField("minecraftHome", temporaryFolder.getRoot());
        FoamFixConfig.reset();
        File configDir = new File(temporaryFolder.getRoot(), "config");
        assertTrue(configDir.mkdirs());
        FoamFixConfig.load(new File(configDir, "foamfix.cfg"));
    }

    @After
    public void tearDown() throws Exception {
        FoamFixConfig.reset();
        setInjectionField("minecraftHome", previousMinecraftHome);
    }

    @Test
    public void classPresenceCheckUsesClassloaderResources() {
        assertTrue(EarsSupport.isClassPresent("java.lang.String"));
        assertTrue(EarsSupport.isClassPresent("net.minecraft.client.renderer.ImageBufferDownload"));
        assertFalse(EarsSupport.isClassPresent("com.example.DoesNotExistAnywhere"));
    }

    @Test
    public void disabledInDeobfuscatedEnvironment() {
        assertFalse(EarsSupport.isActive(false));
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
