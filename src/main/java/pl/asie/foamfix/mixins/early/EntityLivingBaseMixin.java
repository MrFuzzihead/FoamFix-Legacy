package pl.asie.foamfix.mixins.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    @Inject(method = "getItemIcon", at = @At("HEAD"), cancellable = true, require = 1)
    private void foamfix$heldItemNbtIcon(ItemStack stack, int pass, CallbackInfoReturnable<IIcon> cir) {
        try {
            cir.setReturnValue(
                stack.getItem()
                    .getIcon(stack, pass));
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
