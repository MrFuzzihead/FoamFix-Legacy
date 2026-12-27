package pl.asie.foamfix.gametest;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.server.MinecraftServer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import pl.asie.foamfix.FoamFixMod;
import pl.asie.foamfix.ProxyCommon;
import pl.asie.foamfix.Tags;
import pl.asie.foamfix.bugfixmod.coremod.BugfixModClassTransformer;
import pl.asie.foamfix.bugfixmod.coremod.MappingRegistry;

/**
 * Test-only mod: a separate, non-shipped {@code @Mod} that asserts FoamFix works against the real game.
 *
 * <p>
 * It lives in the {@code gameTest} source set and is only put on the classpath by
 * {@code ./gradlew gameTestServer} / {@code gameTestClient} (or {@code -PgameTest}), so it never
 * reaches the published jar. Run the server suite with:
 * </p>
 *
 * <pre>
 * ./gradlew gameTestServer
 * </pre>
 *
 * <p>
 * The server assertions run on the server thread at {@link FMLServerStartedEvent}, where the overworld
 * exists and the coremod configuration is live. The client assertions run on the first client tick
 * after a short warm-up; they cover startup, side/proxy wiring and the mod's own registration, not a
 * live world.
 * </p>
 */
@Mod(
    modid = GameTestMod.MOD_ID,
    name = "FoamFix Game Tests",
    version = "1.0",
    acceptableRemoteVersions = "*",
    dependencies = "required-after:foamfix")
public class GameTestMod {

    public static final String MOD_ID = "foamfixgametest";
    public static GameTestMod instance;
    static final String OK_MARKER = "FOAMFIX_GAMETEST_OK";
    static final String FAIL_MARKER = "FOAMFIX_GAMETEST_FAILED";
    private static final String ENABLE_PROPERTY = "foamfix.gameTest";
    private static final int CLIENT_WARMUP_TICKS = 20;
    private static final Queue<Runnable> SERVER_THREAD_TASKS = new ConcurrentLinkedQueue<Runnable>();

    private boolean serverRan;
    private boolean clientRan;
    private int clientTicks;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        instance = this;

        // TickEvent lives on FML's bus in 1.7.10, not on the Forge bus.
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Mod.EventHandler
    public void onServerStarted(FMLServerStartedEvent event) {
        if (!Boolean.getBoolean(ENABLE_PROPERTY) || this.serverRan) return;
        if (FMLCommonHandler.instance()
            .getSide() != Side.SERVER) return;
        this.serverRan = true;

        final int[] result;
        try {
            result = ServerGameTests.runAll();
        } catch (Throwable t) {
            t.printStackTrace();
            System.out.println(FAIL_MARKER + ": " + t);
            exit(1);
            return;
        }

        finish("server", result[0], result[1]);
    }

    /** Queues a task to run on the server thread during the next tick boundary. */
    static void runOnServerThread(Runnable task) {
        if (task != null) SERVER_THREAD_TASKS.add(task);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            Runnable task;
            while ((task = SERVER_THREAD_TASKS.poll()) != null) {
                try {
                    task.run();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!Boolean.getBoolean(ENABLE_PROPERTY) || this.clientRan) return;
        if (FMLCommonHandler.instance()
            .getSide() != Side.CLIENT) return;

        if (++this.clientTicks < CLIENT_WARMUP_TICKS) return;
        this.clientRan = true;

        final int[] result;
        try {
            result = ClientGameTests.runAll();
        } catch (Throwable t) {
            t.printStackTrace();
            System.out.println(FAIL_MARKER + ": " + t);
            exit(1);
            return;
        }

        finish("client", result[0], result[1]);
    }

    private static void finish(String side, int failures, int checks) {
        System.out.println("[FF-GAMETEST] " + (checks - failures) + "/" + checks + " " + side + " checks passed");
        if (failures > 0) {
            System.out.println(FAIL_MARKER + ": " + failures + " assertion(s) failed, see above");
            exit(1);
        } else {
            System.out.println(OK_MARKER);
            exit(0);
        }
    }

    private static void exit(int status) {
        FMLCommonHandler.instance()
            .exitJava(status, false);
    }

    /**
     * Shared startup checks used by both sides. Kept here so the server and client suites assert the
     * same mod-level contracts without duplicating them.
     */
    static void checkCommon(String side, Checker checker) {
        checker.check(side + ": mod is loaded", Loader.isModLoaded("foamfix"));
        checker.check(side + ": mod instance is available", FoamFixMod.instance != null);
        checker.check(
            side + ": mod id is stable",
            "foamfix".equals(
                FoamFixMod.class.getAnnotation(Mod.class)
                    .modid()));
        checker.check(side + ": version is injected", Tags.VERSION != null && !Tags.VERSION.isEmpty());
        checker.check(side + ": proxy is a CommonProxy", FoamFixMod.proxy instanceof ProxyCommon);

        BugfixModClassTransformer transformer = BugfixModClassTransformer.instance;
        checker.check(side + ": class transformer is initialized", transformer != null);
        checker.check(side + ": settings are loaded", transformer != null && transformer.settings != null);
        checker.check(
            side + ": config file exists",
            transformer != null && transformer.settingsFile != null && transformer.settingsFile.isFile());
        checker.check(
            side + ": config file is non-empty",
            transformer != null && transformer.settingsFile != null && transformer.settingsFile.length() > 0L);
        checker.check(
            side + ": mapping registry resolves method names",
            MappingRegistry.getMethodNameFor("Block.updateTick") != null);
    }

    /** Tiny assertion collector shared by the server and client suites. */
    interface Checker {

        void check(String description, boolean condition);
    }

    /**
     * Resolves the overworld, or null when the server has not created it yet. Exposed for the server
     * suite; kept out of the suite itself so the failure is a normal assertion rather than an NPE.
     */
    static net.minecraft.world.WorldServer overworld() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null ? null : server.worldServerForDimension(0);
    }
}
