package pl.asie.foamfix.bugfixmod.coremod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Field;
import java.util.HashMap;

import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import pl.asie.foamfix.bugfixmod.BugfixModSettings;

public class MappingRegistryTest {

    private BugfixModClassTransformer previousInstance;
    private BugfixModClassTransformer transformer;
    private Logger logger;

    @Before
    public void setUp() throws Exception {
        previousInstance = BugfixModClassTransformer.instance;
        logger = mock(Logger.class);

        // Avoid the constructor guard in BugfixModClassTransformer; the registry only reads fields
        // from the singleton.
        transformer = mock(BugfixModClassTransformer.class);
        transformer.settings = new BugfixModSettings();
        transformer.logger = logger;
        BugfixModClassTransformer.instance = transformer;

        resetStaticState();
    }

    @After
    public void tearDown() throws Exception {
        resetStaticState();
        BugfixModClassTransformer.instance = previousInstance;
    }

    private static void resetStaticState() throws Exception {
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

    @Test
    public void deobfuscatedNamesReturnTheSuffix() {
        MappingRegistry.init(false);

        assertFalse(MappingRegistry.isObf());
        assertEquals("prevHealth", MappingRegistry.getFieldNameFor("EntityPlayer.prevHealth"));
        assertEquals("updateTick", MappingRegistry.getMethodNameFor("Block.updateTick"));
    }

    @Test
    public void obfuscatedMappingsFollowEnabledSettings() {
        BugfixModSettings settings = transformer.settings;
        settings.BoatDesyncFixEnabled = true;
        settings.ChickenLureTweakEnabled = true;
        settings.HeartBlinkFixEnabled = true;
        settings.HeartFlashFixEnabled = true;
        settings.ItemHopperBounceFixEnabled = true;
        settings.ItemStairBounceFixEnabled = true;
        settings.SnowballFixEnabled = true;
        settings.VillageAnvilTweakEnabled = true;
        settings.gbEnableDebugger = true;
        settings.gbFixFluidsVanilla = true;

        MappingRegistry.init(true);

        assertTrue(MappingRegistry.isObf());
        assertEquals("func_70056_a", MappingRegistry.getMethodNameFor("EntityBoat.setPositionAndRotation2"));
        assertEquals("func_70270_d", MappingRegistry.getMethodNameFor("EntityBoat.setIsBoatEmpty"));
        assertEquals("field_70714_bg", MappingRegistry.getFieldNameFor("EntityChicken.tasks"));
        assertEquals("func_75776_a", MappingRegistry.getMethodNameFor("EntityAITasks.addTask"));
        assertEquals("field_151080_bb", MappingRegistry.getFieldNameFor("Items.pumpkin_seeds"));
        assertEquals("func_71150_b", MappingRegistry.getMethodNameFor("EntityPlayerSP.setPlayerSPHealth"));
        assertEquals("field_70735_aL", MappingRegistry.getFieldNameFor("EntityClientPlayerMP.prevHealth"));
        assertEquals("func_70097_a", MappingRegistry.getMethodNameFor("EntityPlayer.attackEntityFrom"));
        assertEquals("func_149743_a", MappingRegistry.getMethodNameFor("BlockHopper.addCollisionBoxesToList"));
        assertEquals("func_149676_a", MappingRegistry.getMethodNameFor("BlockStairs.setBlockBounds"));
        assertEquals(
            "func_74875_a",
            MappingRegistry.getMethodNameFor("StructureVillagePieces$House2.addComponentParts"));
        assertEquals("field_150467_bQ", MappingRegistry.getFieldNameFor("Blocks.anvil"));
        assertEquals("func_73154_d", MappingRegistry.getMethodNameFor("ChunkProviderServer.provideChunk"));
        assertEquals("func_149817_o", MappingRegistry.getMethodNameFor("BlockStaticLiquid.isFlammable"));
        assertEquals("func_149674_a", MappingRegistry.getMethodNameFor("Block.updateTick"));
        assertEquals("func_147439_a", MappingRegistry.getMethodNameFor("IBlockAccess.getBlock"));
        assertEquals("func_147437_c", MappingRegistry.getMethodNameFor("IBlockAccess.isAirBlock"));
    }

    @Test
    public void disabledFeaturesAreNotMapped() {
        transformer.settings.BoatDesyncFixEnabled = false;

        MappingRegistry.init(true);

        assertNull(MappingRegistry.getMethodNameFor("EntityBoat.setPositionAndRotation2"));
        verify(logger).warn(contains("EntityBoat.setPositionAndRotation2"));
    }

    @Test
    public void unknownLookupsWarnAndReturnNull() {
        MappingRegistry.init(true);

        assertNull(MappingRegistry.getFieldNameFor("Unknown.field"));
        verify(logger).warn(contains("Unknown.field"));

        assertNull(MappingRegistry.getMethodNameFor("Unknown.method"));
        verify(logger).warn(contains("Unknown.method"));
    }

    @Test
    public void initializationIsOneShot() {
        MappingRegistry.init(false);
        transformer.settings.BoatDesyncFixEnabled = true;
        MappingRegistry.init(true);

        assertFalse(MappingRegistry.isObf());
        assertEquals("setPositionAndRotation2", MappingRegistry.getMethodNameFor("EntityBoat.setPositionAndRotation2"));
    }
}
