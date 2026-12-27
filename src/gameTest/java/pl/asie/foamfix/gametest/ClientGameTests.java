package pl.asie.foamfix.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import pl.asie.foamfix.EarsSupport;
import pl.asie.foamfix.FoamFixConfig;
import pl.asie.foamfix.FoamFixMod;
import pl.asie.foamfix.ProxyClient;
import pl.asie.foamfix.bugfixmod.BugfixModSettings;
import pl.asie.foamfix.mixins.early.PlayerControllerMPAccessor;

/**
 * Client-side in-game assertions. These run on the first client tick after a short warm-up, when the
 * client is at the main menu. They cover startup and side/proxy wiring; world and renderer tests will
 * be added once a client test world is part of the harness.
 */
public final class ClientGameTests {

    private static final String FAIL = "[FF-GAMETEST] FAIL ";
    private static final String PASS = "[FF-GAMETEST] ok   ";

    private ClientGameTests() {}

    /**
     * Runs every client assertion.
     *
     * @return an array of {failures, checks}; the caller adds them to its totals
     */
    public static int[] runAll() {
        final int[] totals = new int[] { 0, 0 };
        GameTestMod.checkCommon("client", (description, condition) -> check(description, condition, totals));
        check("game-test mod is loaded", Loader.isModLoaded(GameTestMod.MOD_ID), totals);
        check(
            "client side is active",
            FMLCommonHandler.instance()
                .getSide() == Side.CLIENT,
            totals);
        check(
            "client proxy is active",
            FoamFixMod.proxy != null && FoamFixMod.proxy.getClass() == ProxyClient.class,
            totals);

        Minecraft mc = Minecraft.getMinecraft();
        check("Minecraft instance is available", mc != null, totals);
        if (mc != null) {
            check("game settings are available", mc.gameSettings != null, totals);
            check("texture manager is available", mc.getTextureManager() != null, totals);
            check("font renderer is available", mc.fontRenderer != null, totals);
            check("entity renderer is available", mc.entityRenderer != null, totals);
            check("world is absent or remote", mc.theWorld == null || mc.theWorld.isRemote, totals);
        }

        BugfixModSettings settings = FoamFixConfig.getSettings();
        checkMixinState(
            "BoatDesync",
            EntityBoat.class,
            "foamfix$ignoreBoatEmptyUpdate",
            settings.BoatDesyncFixEnabled,
            totals);
        checkMixinState(
            "HeartBlink",
            EntityPlayerSP.class,
            "foamfix$heartBlink",
            settings.HeartBlinkFixEnabled,
            totals);
        checkMixinState(
            "HeartFlash",
            EntityClientPlayerMP.class,
            "foamfix$heartFlash",
            settings.HeartFlashFixEnabled,
            totals);
        checkMixinState(
            "EntityHeldNbt",
            EntityLivingBase.class,
            "foamfix$heldItemNbtIcon",
            settings.bfEntityHeldItemNBTRenderFixEnabled,
            totals);
        checkMixinState(
            "TessellatorAlpha",
            Tessellator.class,
            "foamfix$emptyAlphaPass",
            settings.bfAlphaPassTessellatorCrashFixEnabled,
            totals);
        checkMixinState("LinuxUrl", GuiChat.class, "foamfix$openUrlLinux", settings.clOpenUrlLinux, totals);
        checkMixinState(
            "SoundUnpause",
            SoundManager.class,
            "foamfix$trackPausedChannel",
            settings.bfSoundSystemUnpauseFixEnabled,
            totals);
        check(
            "ToolDesync invoker is applied",
            PlayerControllerMPAccessor.class.isAssignableFrom(PlayerControllerMP.class)
                == settings.ToolDesyncFixEnabled,
            totals);
        checkMixinState(
            "EarsImageBuffer",
            ImageBufferDownload.class,
            "foamfix$interceptParseUserSkin",
            EarsSupport.isActive(),
            totals);
        checkMixinState(
            "EarsRenderPlayer",
            RenderPlayer.class,
            "foamfix$amendPlayerRenderer",
            EarsSupport.isActive(),
            totals);
        checkMixinState(
            "EarsThreadDownload",
            ThreadDownloadImageData.class,
            "foamfix$checkSkin",
            EarsSupport.isActive(),
            totals);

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
