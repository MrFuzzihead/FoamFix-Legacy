package pl.asie.foamfix.mixins;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import com.gtnewhorizon.gtnhmixins.builders.AbstractBuilder;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

public class LateMixinsTest {

    @Test
    public void lateModMixinsLiveInTheirOwnSubpackages() {
        ClassLoader loader = LateMixinsTest.class.getClassLoader();

        assertNotNull(loader.getResource("pl/asie/foamfix/mixins/late/biomesoplenty/BlockBOPGrassMixin.class"));
        assertNotNull(
            loader.getResource("pl/asie/foamfix/mixins/late/galacticraft/GalacticraftRenderPlayerMixin.class"));
        assertNotNull(loader.getResource("pl/asie/foamfix/mixins/late/bibliocraft/FileUtilMixin.class"));

        assertNull(loader.getResource("pl/asie/foamfix/mixins/late/BlockBOPGrassMixin.class"));
        assertNull(loader.getResource("pl/asie/foamfix/mixins/late/GalacticraftRenderPlayerMixin.class"));
        assertNull(loader.getResource("pl/asie/foamfix/mixins/late/FileUtilMixin.class"));
    }

    @Test
    public void galacticraftTargetUsesCoremodClassAndModId() throws Exception {
        TargetModBuilder builder = TargetMods.GALACTICRAFT.getBuilder();

        assertEquals("micdoodle8.mods.galacticraft.core.asm.GCLoadingPlugin", builderField(builder, "coreModClass"));
        assertEquals("GalacticraftCore", builderField(builder, "modId"));
    }

    @Test
    public void lateModTargetsUseLoadedModIds() throws Exception {
        assertEquals("BiomesOPlenty", builderField(TargetMods.BIOMESOPLENTY.getBuilder(), "modId"));
        assertEquals("BiblioCraft", builderField(TargetMods.BIBLIOCRAFT.getBuilder(), "modId"));
    }

    @Test
    public void hodgepodgeTargetUsesCoremodClassAndModId() throws Exception {
        TargetModBuilder builder = TargetMods.HODGEPODGE.getBuilder();

        assertEquals("com.mitchej123.hodgepodge.core.HodgepodgeCore", builderField(builder, "coreModClass"));
        assertEquals("hodgepodge", builderField(builder, "modId"));
    }

    @Test
    public void overlappingMixinsDeferToHodgepodge() throws Exception {
        List<Mixins> excludedMixins = Arrays.asList(
            Mixins.GHOSTBUSTER_GRASS_VANILLA,
            Mixins.GHOSTBUSTER_FLUIDS_VANILLA,
            Mixins.GHOSTBUSTER_FLUIDS_MODDED,
            Mixins.GHOSTBUSTER_VINES,
            Mixins.GHOSTBUSTER_HOOK,
            Mixins.LINUX_URL,
            Mixins.BIBLIO_RCE,
            Mixins.ITEM_HOPPER_BOUNCE,
            Mixins.ITEM_STAIR_BOUNCE);
        for (Mixins mixin : excludedMixins) {
            assertTrue(
                "Expected " + mixin + " to exclude Hodgepodge",
                excludedMods(mixin).contains(TargetMods.HODGEPODGE));
        }
        assertFalse(excludedMods(Mixins.TESSELLATOR_ALPHA).contains(TargetMods.HODGEPODGE));
        assertFalse(excludedMods(Mixins.JAR_DISCOVERER_LEAK).contains(TargetMods.HODGEPODGE));
    }

    private static Object builderField(TargetModBuilder builder, String name) throws Exception {
        Field field = TargetModBuilder.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(builder);
    }

    private static List<?> excludedMods(Mixins mixin) throws Exception {
        MixinBuilder builder = mixin.getBuilder();
        Field field = AbstractBuilder.class.getDeclaredField("excludedMods");
        field.setAccessible(true);
        List<?> excludedMods = (List<?>) field.get(builder);
        return excludedMods == null ? Collections.emptyList() : excludedMods;
    }
}
