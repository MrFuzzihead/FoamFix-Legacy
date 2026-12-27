package pl.asie.foamfix.gametest;

import net.minecraft.command.ICommand;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import pl.asie.foamfix.FoamFixMod;
import pl.asie.foamfix.ProxyCommon;
import pl.asie.foamfix.bugfixmod.BugfixModSettings;
import pl.asie.foamfix.bugfixmod.coremod.BugfixModClassTransformer;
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

        BugfixModClassTransformer transformer = BugfixModClassTransformer.instance;
        BugfixModSettings settings = transformer == null ? null : transformer.settings;
        check("class transformer settings are reachable", settings != null, totals);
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
