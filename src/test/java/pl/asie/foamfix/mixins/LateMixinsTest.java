package pl.asie.foamfix.mixins;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.lang.reflect.Field;

import org.junit.Test;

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

    private static Object builderField(TargetModBuilder builder, String name) throws Exception {
        Field field = TargetModBuilder.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(builder);
    }
}
