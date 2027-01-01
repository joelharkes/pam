package com.progressiveadventure.mixin;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Game time of the last damage taken (Warm Hearth waits a while after it). */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
	@Accessor("lastDamageStamp")
	long pam$lastDamageStamp();
}
