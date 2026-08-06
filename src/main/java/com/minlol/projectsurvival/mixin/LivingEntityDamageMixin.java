package com.minlol.projectsurvival.mixin;

import com.minlol.projectsurvival.system.DiseaseSystem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @Inject(method = "damage", at = @At("RETURN"))
    private void projectSurvival$woundsFromDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && amount >= 2.0f && (Object)this instanceof ServerPlayerEntity player && player.getRandom().nextFloat() < Math.min(0.45f, amount / 20.0f)) {
            DiseaseSystem.registerWound(player);
        }
    }
}
