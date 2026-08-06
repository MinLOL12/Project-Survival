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

public class CookingPotBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final RawAnimation SIMMER = RawAnimation.begin().thenLoop("animation.cooking_pot.simmer");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int servings;
    private boolean clean;
    private int boilTicks;

    public CookingPotBlockEntity(BlockPos pos, BlockState state) { super(ModBlocks.COOKING_POT_ENTITY, pos, state); }

    public void fillRaw() { servings = 4; clean = false; boilTicks = 0; markDirty(); }
    public boolean hasWater() { return servings > 0; }
    public boolean hasCleanWater() { return servings > 0 && clean; }
    public void takeServing() { if (servings > 0) servings--; if (servings == 0) { clean = false; boilTicks = 0; } markDirty(); }

    public static void tick(net.minecraft.world.World world, BlockPos pos, BlockState state, CookingPotBlockEntity pot) {
        if (world.isClient || pot.servings <= 0 || pot.clean) return;
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof RealisticCampfireBlockEntity fire && fire.isBurning()) {
            pot.boilTicks++;
            if (pot.boilTicks >= 20 * 20) pot.clean = true;
            pot.markDirty();
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        servings = nbt.getInt("Servings");
        clean = nbt.getBoolean("Clean");
        boilTicks = nbt.getInt("BoilTicks");
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Servings", servings);
        nbt.putBoolean("Clean", clean);
        nbt.putInt("BoilTicks", boilTicks);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "simmer_controller", 5, state -> state.setAndContinue(SIMMER)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
