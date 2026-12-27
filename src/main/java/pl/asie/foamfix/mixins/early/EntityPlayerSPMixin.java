package pl.asie.foamfix.mixins.early;

import net.minecraft.client.entity.EntityPlayerSP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin {

    @Redirect(
        method = "setPlayerSPHealth",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/entity/EntityPlayerSP;hurtResistantTime:I",
            ordinal = 0),
        require = 1)
    private void foamfix$heartBlink(EntityPlayerSP self, int value) {
        self.hurtResistantTime = value + 1;
    }
}
