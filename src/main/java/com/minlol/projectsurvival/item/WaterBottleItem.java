package com.minlol.projectsurvival.item;

import com.minlol.projectsurvival.system.DiseaseSystem;
import com.minlol.projectsurvival.system.HydrationSystem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class WaterBottleItem extends Item {
    private final boolean clean;
    public WaterBottleItem(boolean clean, Settings settings) {
        super(settings);
        this.clean = clean;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        // The item has a (zero-hunger) food component so Farmer's Delight's
        // cooking pot recognises it as an ingredient/result. Our mixin ignores
        // WaterBottleItem in the eatFood path, so hydration is applied here.
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public int getMaxUseTime(ItemStack stack) { return 32; }

    @Override
    public net.minecraft.util.UseAction getUseAction(ItemStack stack) { return net.minecraft.util.UseAction.DRINK; }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            if (clean) {
                HydrationSystem.drinkCleanWater(player);
                player.sendMessage(Text.translatable("message.project_survival.drink_clean_water"), true);
            } else {
                HydrationSystem.drinkRawWater(player);
                player.sendMessage(Text.translatable("message.project_survival.drink_dirty_water"), true);
            }
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
        if (user instanceof PlayerEntity player && !player.getAbilities().creativeMode) {
            stack.decrement(1);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (stack.isEmpty()) return bottle;
            player.getInventory().offerOrDrop(bottle);
        }
        return stack;
    }
}
