package pl.asie.foamfix.mixins.early;

import java.net.URI;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.Util;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import pl.asie.foamfix.FoamFixMod;

@Mixin(GuiChat.class)
public abstract class GuiChatMixin {

    @Inject(method = "func_146407_a", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$openUrlLinux(URI url, CallbackInfo ci) {
        Util.EnumOS osType = Util.getOSType();
        if (osType == Util.EnumOS.LINUX || osType == Util.EnumOS.UNKNOWN) {
            FoamFixMod.proxy.openUrlLinux(url);
            ci.cancel();
        }
    }
}
