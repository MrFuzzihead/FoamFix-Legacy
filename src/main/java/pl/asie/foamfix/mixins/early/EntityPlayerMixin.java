package pl.asie.foamfix.mixins.early;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin {

    @ModifyConstant(
        method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
        constant = @Constant(floatValue = 0.0F, ordinal = 2),
        require = 1)
    private float foamfix$skipZeroDamageReturn(float zero) {
        return Float.NaN;
    }
}
