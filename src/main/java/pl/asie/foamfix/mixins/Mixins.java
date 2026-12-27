package pl.asie.foamfix.mixins;

import javax.annotation.Nonnull;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

import pl.asie.foamfix.EarsSupport;
import pl.asie.foamfix.FoamFixConfig;

public enum Mixins implements IMixins {

    BOAT_DESYNC(new MixinBuilder("Boat desync fixes").setPhase(Phase.EARLY)
        .addClientMixins("EntityBoatMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().BoatDesyncFixEnabled)),

    CHICKEN_LURE(new MixinBuilder("Chicken lure tweak").setPhase(Phase.EARLY)
        .addCommonMixins("EntityLivingAccessor", "EntityChickenMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().ChickenLureTweakEnabled)),

    HEART_BLINK(new MixinBuilder("Client heart blink fix").setPhase(Phase.EARLY)
        .addClientMixins("EntityPlayerSPMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().HeartBlinkFixEnabled)),

    HEART_FLASH(new MixinBuilder("Client heart flash fix").setPhase(Phase.EARLY)
        .addClientMixins("EntityClientPlayerMPMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().HeartFlashFixEnabled)),

    ITEM_HOPPER_BOUNCE(new MixinBuilder("Item hopper bounce fix").setPhase(Phase.EARLY)
        .addCommonMixins("BlockHopperMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(() -> FoamFixConfig.getSettings().ItemHopperBounceFixEnabled)),

    ITEM_STAIR_BOUNCE(new MixinBuilder("Item stair bounce fix").setPhase(Phase.EARLY)
        .addCommonMixins("BlockStairsMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(() -> FoamFixConfig.getSettings().ItemStairBounceFixEnabled)),

    SNOWBALL(new MixinBuilder("Snowball knockback fix").setPhase(Phase.EARLY)
        .addCommonMixins("EntityPlayerMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().SnowballFixEnabled)),

    VILLAGE_ANVIL(new MixinBuilder("Village anvil tweak").setPhase(Phase.EARLY)
        .addCommonMixins("StructureVillagePiecesHouse2Mixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().VillageAnvilTweakEnabled)),

    GHOSTBUSTER_GRASS_VANILLA(new MixinBuilder("GhostBuster vanilla grass fix").setPhase(Phase.EARLY)
        .addCommonMixins("BlockGrassMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(
            () -> {
                return FoamFixConfig.getSettings().gbEnableFixes && FoamFixConfig.getSettings().gbFixGrassVanilla;
            })),

    GHOSTBUSTER_FLUIDS_VANILLA(new MixinBuilder("GhostBuster vanilla fluid fixes").setPhase(Phase.EARLY)
        .addCommonMixins("BlockDynamicLiquidMixin", "BlockStaticLiquidMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(
            () -> {
                return FoamFixConfig.getSettings().gbEnableFixes && FoamFixConfig.getSettings().gbFixFluidsVanilla;
            })),

    GHOSTBUSTER_FLUIDS_MODDED(new MixinBuilder("GhostBuster modded fluid fixes").setPhase(Phase.EARLY)
        .addCommonMixins("BlockFluidClassicMixin", "BlockFluidFiniteMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(
            () -> {
                return FoamFixConfig.getSettings().gbEnableFixes && FoamFixConfig.getSettings().gbFixFluidsModded;
            })),

    GHOSTBUSTER_VINES(new MixinBuilder("GhostBuster vine fix").setPhase(Phase.EARLY)
        .addCommonMixins("BlockVineMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(
            () -> {
                return FoamFixConfig.getSettings().gbEnableFixes && FoamFixConfig.getSettings().gbFixVinesVanilla;
            })),

    GHOSTBUSTER_HOOK(new MixinBuilder("GhostBuster chunk provider hook").setPhase(Phase.EARLY)
        .addCommonMixins("ChunkProviderServerMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(() -> FoamFixConfig.getSettings().gbEnableDebugger)),

    JAR_DISCOVERER_LEAK(new MixinBuilder("JarDiscoverer stream leak fix").setPhase(Phase.EARLY)
        .addCommonMixins("JarDiscovererMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().bfJarDiscovererMemoryLeakFixEnabled)),

    SOUND_UNPAUSE(new MixinBuilder("Sound system unpause fix").setPhase(Phase.EARLY)
        .addClientMixins("SoundManagerMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().bfSoundSystemUnpauseFixEnabled)),

    ENTITY_HELD_NBT(new MixinBuilder("Entity held item NBT render fix").setPhase(Phase.EARLY)
        .addClientMixins("EntityLivingBaseMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().bfEntityHeldItemNBTRenderFixEnabled)),

    TESSELLATOR_ALPHA(new MixinBuilder("Tessellator alpha pass crash fix").setPhase(Phase.EARLY)
        .addClientMixins("TessellatorMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().bfAlphaPassTessellatorCrashFixEnabled)),

    LINUX_URL(new MixinBuilder("Linux URL open fix").setPhase(Phase.EARLY)
        .addClientMixins("GuiChatMixin")
        .addExcludedMod(TargetMods.HODGEPODGE)
        .setApplyIf(() -> FoamFixConfig.getSettings().clOpenUrlLinux)),

    TOOL_DESYNC(new MixinBuilder("Client tool desync fix").setPhase(Phase.EARLY)
        .addClientMixins("PlayerControllerMPAccessor")
        .setApplyIf(() -> FoamFixConfig.getSettings().ToolDesyncFixEnabled)),

    EARS(new MixinBuilder("Bundled Ears 1.8 skin support").setPhase(Phase.EARLY)
        .addClientMixins(
            "ImageBufferDownloadMixin",
            "ImageBufferDownloadAccessor",
            "RenderPlayerMixin",
            "ThreadDownloadImageDataMixin",
            "RendererLivingEntityAccessor")
        .setApplyIf(EarsSupport::isActive)),

    BOP_GRASS(new MixinBuilder("GhostBuster Biomes O' Plenty grass fix").setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.BIOMESOPLENTY)
        .addCommonMixins("biomesoplenty.BlockBOPGrassMixin")
        .setApplyIf(
            () -> { return FoamFixConfig.getSettings().gbEnableFixes && FoamFixConfig.getSettings().gbFixGrassBOP; })),

    BIBLIO_RCE(new MixinBuilder("Bibliocraft file RCE fix").setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.BIBLIOCRAFT)
        .addExcludedMod(TargetMods.HODGEPODGE)
        .addCommonMixins("bibliocraft.FileUtilMixin")
        .setApplyIf(() -> FoamFixConfig.getSettings().bfBiblioRCEFixEnabled)),

    EARS_GALACTICRAFT(new MixinBuilder("Bundled Ears Galacticraft compat").setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.GALACTICRAFT)
        .addClientMixins("galacticraft.GalacticraftRenderPlayerMixin")
        .setApplyIf(EarsSupport::isActive));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Nonnull
    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
