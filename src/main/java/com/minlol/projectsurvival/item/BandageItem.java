package com.minlol.projectsurvival.item;

import com.minlol.projectsurvival.system.DiseaseSystem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class BandageItem extends Item {
    public BandageItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            if (DiseaseSystem.cleanWounds(player)) {
                if (!player.getAbilities().creativeMode) stack.decrement(1);
                player.sendMessage(Text.translatable("message.project_survival.wound_cleaned"), true);
                return TypedActionResult.success(stack);
            }
            player.sendMessage(Text.translatable("message.project_survival.no_wounds"), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
