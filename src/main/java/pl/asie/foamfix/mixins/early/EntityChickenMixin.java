package pl.asie.foamfix.mixins.early;

import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityChicken.class)
public abstract class EntityChickenMixin {

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/ai/EntityAITasks;addTask(ILnet/minecraft/entity/ai/EntityAIBase;)V",
            ordinal = 2,
            shift = At.Shift.AFTER),
        require = 1)
    private void foamfix$addLureTasks(World world, CallbackInfo ci) {
        EntityChicken self = (EntityChicken) (Object) this;
        EntityAITasks tasks = ((EntityLivingAccessor) this).foamfix$getTasks();
        tasks.addTask(3, new EntityAITempt(self, 1.0D, Items.melon_seeds, false));
        tasks.addTask(3, new EntityAITempt(self, 1.0D, Items.pumpkin_seeds, false));
        tasks.addTask(3, new EntityAITempt(self, 1.0D, Items.nether_wart, false));
    }
}
