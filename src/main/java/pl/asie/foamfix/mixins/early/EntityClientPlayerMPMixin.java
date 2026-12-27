package pl.asie.foamfix.mixins.early;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityClientPlayerMP.class)
public abstract class EntityClientPlayerMPMixin {

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), require = 1)
    private void foamfix$heartFlash(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        EntityClientPlayerMP self = (EntityClientPlayerMP) (Object) this;
        self.prevHealth = self.getHealth() + amount;
    }
}
