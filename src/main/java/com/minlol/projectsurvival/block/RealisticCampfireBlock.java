package com.minlol.projectsurvival.block;

import com.minlol.projectsurvival.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class RealisticCampfireBlock extends BlockWithEntity {
    public static final BooleanProperty LIT = BooleanProperty.of("lit");
    private static final VoxelShape SHAPE = Block.createCuboidShape(1, 0, 1, 15, 8, 15);

    public RealisticCampfireBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        // Hand rendering over to the GeckoLib block-entity renderer so the
        // 3D model (log pile + animated flame) is shown instead of the
        // flat cube_all texture.
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new RealisticCampfireBlockEntity(pos, state);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random) {
        if (world.hasRain(pos.up())) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof RealisticCampfireBlockEntity fire) fire.addWetness(300 + random.nextInt(600));
        }
    }

    @Override
    public boolean hasRandomTicks(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return type == ModBlocks.REALISTIC_CAMPFIRE_ENTITY ? (w, p, s, be) -> RealisticCampfireBlockEntity.tick(w, p, s, (RealisticCampfireBlockEntity) be) : null;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack stack = player.getStackInHand(hand);
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof RealisticCampfireBlockEntity fire)) return ActionResult.PASS;
        if (isFuel(stack)) {
            if (!world.isClient) {
                int wetness = world.hasRain(pos.up()) ? 500 : 0;
                fire.addFuel(fuelTicks(stack), wetness);
                if (!player.getAbilities().creativeMode) stack.decrement(1);
                player.sendMessage(Text.translatable("message.project_survival.fire_fueled"), true);
            }
            return ActionResult.SUCCESS;
        }
        if (stack.isOf(Items.FLINT_AND_STEEL) || stack.isOf(Items.FIRE_CHARGE)) {
            if (!world.isClient) {
                if (fire.tryLight()) {
                    world.setBlockState(pos, state.with(LIT, true));
                    world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1f, 0.8f);
                    if (!player.getAbilities().creativeMode) stack.damage(1, player, p -> p.sendToolBreakStatus(hand));
                } else {
                    player.sendMessage(Text.translatable("message.project_survival.fire_wet"), true);
                }
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private static boolean isFuel(ItemStack stack) {
        return stack.isOf(Items.STICK) || stack.isOf(Items.OAK_LOG) || stack.isOf(Items.SPRUCE_LOG) || stack.isOf(Items.BIRCH_LOG)
                || stack.isOf(Items.JUNGLE_LOG) || stack.isOf(Items.ACACIA_LOG) || stack.isOf(Items.DARK_OAK_LOG) || stack.isOf(Items.MANGROVE_LOG)
                || stack.isOf(Items.CHERRY_LOG) || stack.isOf(Items.OAK_PLANKS) || stack.isOf(Items.SPRUCE_PLANKS) || stack.isOf(Items.BIRCH_PLANKS)
                || stack.isOf(Items.JUNGLE_PLANKS) || stack.isOf(Items.ACACIA_PLANKS) || stack.isOf(Items.DARK_OAK_PLANKS) || stack.isOf(Items.MANGROVE_PLANKS)
                || stack.isOf(Items.CHERRY_PLANKS);
    }

    private static int fuelTicks(ItemStack stack) {
        if (stack.isOf(Items.STICK)) return 20 * 45;
        return 20 * 240;
    }
}
