package pl.asie.foamfix.mixins.early;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLiving.class)
public interface EntityLivingAccessor {

    @Accessor("tasks")
    EntityAITasks foamfix$getTasks();
}
