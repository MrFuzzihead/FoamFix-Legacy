package pl.asie.foamfix.mixins.early;

import net.minecraft.entity.item.EntityBoat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityBoat.class)
public abstract class EntityBoatMixin {

    @Inject(method = "setIsBoatEmpty", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$ignoreBoatEmptyUpdate(boolean empty, CallbackInfo ci) {
        ci.cancel();
    }

    @ModifyConstant(method = "setPositionAndRotation2", constant = @Constant(intValue = 5), require = 1)
    private int foamfix$noRotationIncrementBonus(int five) {
        return 0;
    }
}
