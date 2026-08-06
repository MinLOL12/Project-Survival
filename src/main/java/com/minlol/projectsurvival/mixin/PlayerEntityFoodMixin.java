package com.minlol.projectsurvival.mixin;

import com.minlol.projectsurvival.system.CalorieSystem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityFoodMixin {
    @Inject(method = "eatFood", at = @At("HEAD"), cancellable = true)
    private void projectSurvival$caloriesInsteadOfHunger(World world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        PlayerEntity self = (PlayerEntity)(Object)this;
        if (!world.isClient && self instanceof ServerPlayerEntity player && CalorieSystem.consumeFood(player, stack)) {
            Item eaten = stack.getItem();
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
                if (stack.isEmpty()) {
                    if (eaten == Items.MUSHROOM_STEW || eaten == Items.BEETROOT_SOUP || eaten == Items.RABBIT_STEW || eaten == Items.SUSPICIOUS_STEW) {
                        cir.setReturnValue(new ItemStack(Items.BOWL));
                        return;
                    }
                    if (eaten == Items.HONEY_BOTTLE) {
                        cir.setReturnValue(new ItemStack(Items.GLASS_BOTTLE));
                        return;
                    }
                }
            }
            cir.setReturnValue(stack);
        }
    }
}
