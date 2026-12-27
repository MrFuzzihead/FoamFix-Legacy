package pl.asie.foamfix;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;

/**
 * Development/CI only. When the {@code foamfix.smokeTest} system property is set, the game logs a
 * machine-readable marker after FML has finished loading and then exits. This lets CI boot the real
 * dedicated server (or the client under Xvfb) without needing an operator.
 *
 * <p>
 * The hook is a no-op in normal gameplay: the property is only set by the {@code -PsmokeTest} Gradle
 * property (see {@code addon.gradle.kts}).
 * </p>
 */
public final class SmokeTestHook {

    public static final String ENABLE_PROPERTY = "foamfix.smokeTest";
    public static final String DELAY_PROPERTY = "foamfix.smokeTest.delay";
    public static final String SUCCESS_MARKER = "FOAMFIX_SMOKE_TEST_OK";
    public static final String FAILURE_MARKER = "FOAMFIX_SMOKE_TEST_FAILED";

    /**
     * Released from {@code FMLServerStartedEvent} once the dedicated server has finished loading
     * worlds and generating the spawn chunks. On a dedicated server this is the earliest point at
     * which the server is actually ready: exiting at load-complete or world-load alone can race
     * spawn-chunk generation and exit before the server prints {@code Done}.
     */
    private static final CountDownLatch SERVER_STARTED = new CountDownLatch(1);

    private static volatile boolean scheduled;

    private SmokeTestHook() {}

    /**
     * Called from the mod's {@code FMLLoadCompleteEvent} handler.
     */
    public static void scheduleExitIfRequested() {
        if (!Boolean.getBoolean(ENABLE_PROPERTY)) return;
        synchronized (SmokeTestHook.class) {
            if (scheduled) return;
            scheduled = true;
        }

        final long delay = Long.getLong(DELAY_PROPERTY, 2000L);
        final boolean serverSide = isServerSide();
        final Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                if (serverSide) {
                    // A generous window: a missing server start should fail the CI job via its own
                    // timeout rather than exiting early and masking the real problem.
                    try {
                        if (!SERVER_STARTED.await(10, TimeUnit.MINUTES)) {
                            System.out.println(FAILURE_MARKER + ": timed out waiting for server start");
                            FMLCommonHandler.instance()
                                .exitJava(1, false);
                            return;
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread()
                            .interrupt();
                        return;
                    }
                }
                try {
                    Thread.sleep(Math.max(0L, delay));
                } catch (InterruptedException e) {
                    Thread.currentThread()
                        .interrupt();
                    return;
                }

                System.out.println(SUCCESS_MARKER + ": FML load complete, shutting down");
                FMLCommonHandler.instance()
                    .exitJava(0, false);
            }
        }, "FoamFix smoke test");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Called from the mod's {@code FMLServerStartedEvent} handler once the dedicated server is ready.
     */
    public static void onServerStarted() {
        SERVER_STARTED.countDown();
    }

    /**
     * @return true when the CI boot check is running
     */
    public static boolean isEnabled() {
        return Boolean.getBoolean(ENABLE_PROPERTY);
    }

    private static boolean isServerSide() {
        try {
            return FMLCommonHandler.instance()
                .getSide() == Side.SERVER;
        } catch (Throwable t) {
            // Outside FML (unit tests, early class loading): treat as a client so no latch wait is introduced.
            return false;
        }
    }
}
