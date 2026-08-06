package com.minlol.projectsurvival.block;

import com.minlol.projectsurvival.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RealisticCampfireBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final RawAnimation BURN = RawAnimation.begin().thenLoop("animation.realistic_campfire.burn");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int fuelTicks;
    private int wetnessTicks;

    public RealisticCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.REALISTIC_CAMPFIRE_ENTITY, pos, state);
    }

    public void addFuel(int ticks, int wetness) {
        fuelTicks = Math.min(fuelTicks + ticks, 20 * 60 * 30);
        wetnessTicks = Math.min(wetnessTicks + wetness, 20 * 60 * 10);
        markDirty();
    }

    public void addWetness(int ticks) {
        wetnessTicks = Math.min(wetnessTicks + ticks, 20 * 60 * 12);
        if (world != null && !world.isClient) world.setBlockState(pos, getCachedState().with(RealisticCampfireBlock.LIT, false));
        markDirty();
    }

    public boolean tryLight() {
        if (fuelTicks <= 0 || wetnessTicks > 20 * 20) return false;
        return true;
    }

    public int getFuelTicks() { return fuelTicks; }
    public int getWetnessTicks() { return wetnessTicks; }
    public boolean isBurning() { return fuelTicks > 0 && wetnessTicks <= 0 && getCachedState().get(RealisticCampfireBlock.LIT); }

    public static void tick(net.minecraft.world.World world, BlockPos pos, BlockState state, RealisticCampfireBlockEntity entity) {
        if (world.isClient) return;
        if (entity.wetnessTicks > 0) entity.wetnessTicks--;
        if (state.get(RealisticCampfireBlock.LIT)) {
            if (entity.fuelTicks > 0 && entity.wetnessTicks <= 0) entity.fuelTicks--;
            if (entity.fuelTicks <= 0 || entity.wetnessTicks > 0 || world.hasRain(pos.up())) {
                if (world.hasRain(pos.up())) entity.addWetness(20 * 30);
                world.setBlockState(pos, state.with(RealisticCampfireBlock.LIT, false));
            }
        }
        entity.markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        fuelTicks = nbt.getInt("FuelTicks");
        wetnessTicks = nbt.getInt("WetnessTicks");
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("FuelTicks", fuelTicks);
        nbt.putInt("WetnessTicks", wetnessTicks);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "burn_controller", 5, state -> state.setAndContinue(BURN)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
