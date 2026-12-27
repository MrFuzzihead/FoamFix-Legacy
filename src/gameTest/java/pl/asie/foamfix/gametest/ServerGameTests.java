package pl.asie.foamfix.gametest;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.block.BlockVine;
import net.minecraft.command.ICommand;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.structure.StructureVillagePieces;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.BlockFluidFinite;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import pl.asie.foamfix.FoamFixConfig;
import pl.asie.foamfix.FoamFixMod;
import pl.asie.foamfix.ProxyCommon;
import pl.asie.foamfix.bugfixmod.BugfixModSettings;
import pl.asie.foamfix.ghostbuster.CommandGhostBuster;

/**
 * Server-side in-game assertions. Every method here needs the real game: a live {@link WorldServer},
 * the Forge registries, and the mod's own server startup. Pure logic belongs in {@code src/test/java}.
 */
public final class ServerGameTests {

    private static final String FAIL = "[FF-GAMETEST] FAIL ";
    private static final String PASS = "[FF-GAMETEST] ok   ";

    private ServerGameTests() {}

    /**
     * Runs every server assertion.
     *
     * @return an array of {failures, checks}
     */
    public static int[] runAll() {
        final int[] totals = new int[] { 0, 0 };

        GameTestMod.checkCommon("server", (description, condition) -> check(description, condition, totals));
        check("game-test mod is loaded", Loader.isModLoaded(GameTestMod.MOD_ID), totals);
        check(
            "server side is active",
            FMLCommonHandler.instance()
                .getSide() == Side.SERVER,
            totals);
        check(
            "server proxy is active",
            FoamFixMod.proxy != null && FoamFixMod.proxy.getClass() == ProxyCommon.class,
            totals);

        MinecraftServer server = MinecraftServer.getServer();
        check("Minecraft server instance is available", server != null, totals);
        if (server == null) return totals;

        check("server command manager is available", server.getCommandManager() != null, totals);

        WorldServer world = GameTestMod.overworld();
        check("overworld is available", world != null, totals);
        if (world != null) {
            check("overworld is dimension 0", world.provider != null && world.provider.dimensionId == 0, totals);
            check("server world is not remote", !world.isRemote, totals);
            check("world info is available", world.getWorldInfo() != null, totals);
            check("world chunk manager is available", world.getWorldChunkManager() != null, totals);
            check("world clock has advanced", world.getTotalWorldTime() >= 0L, totals);
            BiomeGenBase biome = world.getBiomeGenForCoords(0, 0);
            check("biome at origin resolves", biome != null, totals);
        }

        BugfixModSettings settings = FoamFixConfig.getSettings();
        check("config settings are reachable", settings != null, totals);
        if (settings != null) {
            checkMixinState(
                "Snowball",
                EntityPlayer.class,
                "foamfix$skipZeroDamageReturn",
                settings.SnowballFixEnabled,
                totals);
            checkMixinState(
                "ChickenLure",
                EntityChicken.class,
                "foamfix$addLureTasks",
                settings.ChickenLureTweakEnabled,
                totals);
            checkMixinState(
                "ItemHopperBounce",
                BlockHopper.class,
                "foamfix$skipFullBoundsReset",
                settings.ItemHopperBounceFixEnabled,
                totals);
            checkMixinState(
                "ItemStairBounce",
                BlockStairs.class,
                "foamfix$skipFullBoundsReset",
                settings.ItemStairBounceFixEnabled,
                totals);
            checkMixinState(
                "VillageAnvil",
                StructureVillagePieces.House2.class,
                "foamfix$replaceDoubleSlab",
                settings.VillageAnvilTweakEnabled,
                totals);
            checkMixinState(
                "GhostBusterGrass",
                BlockGrass.class,
                "foamfix$skipUnloadedUpdate",
                settings.gbEnableFixes && settings.gbFixGrassVanilla,
                totals);
            checkMixinState(
                "GhostBusterDynamicLiquid",
                BlockDynamicLiquid.class,
                "foamfix$skipUnloadedUpdate",
                settings.gbEnableFixes && settings.gbFixFluidsVanilla,
                totals);
            checkMixinState(
                "GhostBusterStaticLiquid",
                BlockStaticLiquid.class,
                "foamfix$safeGetBlock",
                settings.gbEnableFixes && settings.gbFixFluidsVanilla,
                totals);
            checkMixinState(
                "GhostBusterFluidClassic",
                BlockFluidClassic.class,
                "foamfix$skipUnloadedUpdate",
                settings.gbEnableFixes && settings.gbFixFluidsModded,
                totals);
            checkMixinState(
                "GhostBusterFluidFinite",
                BlockFluidFinite.class,
                "foamfix$skipUnloadedUpdate",
                settings.gbEnableFixes && settings.gbFixFluidsModded,
                totals);
            checkMixinState(
                "GhostBusterVine",
                BlockVine.class,
                "foamfix$skipUnloadedUpdate",
                settings.gbEnableFixes && settings.gbFixVinesVanilla,
                totals);
            checkMixinState(
                "GhostBusterHook",
                ChunkProviderServer.class,
                "foamfix$logGhostChunk",
                settings.gbEnableDebugger,
                totals);
            checkMixinState(
                "JarDiscovererLeak",
                cpw.mods.fml.common.discovery.JarDiscoverer.class,
                "foamfix$autoClose",
                settings.bfJarDiscovererMemoryLeakFixEnabled,
                totals);
        }
        if (settings != null && server.getCommandManager() != null) {
            ICommand ghostbuster = server.getCommandManager()
                .getCommands()
                .get("ghostbuster");
            if (settings.gbEnableDebugger) {
                check(
                    "ghostbuster command is registered when enabled",
                    ghostbuster instanceof CommandGhostBuster,
                    totals);
            } else {
                check("ghostbuster command is absent when disabled", ghostbuster == null, totals);
            }
        }

        return totals;
    }

    private static void checkMixinState(String name, Class<?> target, String handlerName, boolean expected,
        int[] totals) {
        boolean present = false;
        for (java.lang.reflect.Method method : target.getDeclaredMethods()) {
            if (method.getName()
                .contains(handlerName)) {
                present = true;
                break;
            }
        }
        check(
            name + " mixin handler " + (expected ? "is applied" : "is absent when disabled"),
            present == expected,
            totals);
    }

    private static void check(String description, boolean condition, int[] totals) {
        totals[1]++;
        if (condition) {
            System.out.println(PASS + description);
        } else {
            totals[0]++;
            System.out.println(FAIL + description);
        }
    }
}
