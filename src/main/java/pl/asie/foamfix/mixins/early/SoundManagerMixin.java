package pl.asie.foamfix.mixins.early;

import java.util.Map;
import java.util.Set;

import net.minecraft.client.audio.SoundManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.Sets;

import paulscode.sound.SoundSystem;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {

    @Unique
    private Set<String> foamFix$pausedChannels = Sets.newHashSet();

    @Inject(
        method = "stopAllSounds",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;clear()V", ordinal = 0, shift = At.Shift.BEFORE),
        require = 1)
    private void foamfix$clearPausedOnStop(CallbackInfo ci) {
        this.foamFix$pausedChannels.clear();
    }

    @Redirect(
        method = "pauseAllSounds",
        at = @At(value = "INVOKE", target = "pause(Ljava/lang/String;)V", remap = false),
        require = 1)
    private void foamfix$trackPausedChannel(@Coerce SoundSystem system, String channel) {
        system.pause(channel);
        this.foamFix$pausedChannels.add(channel);
    }

    @Redirect(
        method = "resumeAllSounds",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;keySet()Ljava/util/Set;"),
        require = 1)
    private Set<?> foamfix$resumePausedChannels(Map<?, ?> playingSounds) {
        return this.foamFix$pausedChannels;
    }

    @Inject(method = "resumeAllSounds", at = @At("RETURN"), require = 1)
    private void foamfix$clearPausedAfterResume(CallbackInfo ci) {
        this.foamFix$pausedChannels.clear();
    }
}
