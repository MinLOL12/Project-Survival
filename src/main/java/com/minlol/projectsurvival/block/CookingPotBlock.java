package com.minlol.projectsurvival.block;

import com.minlol.projectsurvival.registry.ModBlocks;
import com.minlol.projectsurvival.registry.ModItems;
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
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class CookingPotBlock extends BlockWithEntity {
    private static final VoxelShape SHAPE = Block.createCuboidShape(2, 0, 2, 14, 12, 14);

    public CookingPotBlock(Settings settings) { super(settings); }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new CookingPotBlockEntity(pos, state); }

    @Override
    public VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, ShapeContext context) { return SHAPE; }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        // Defer rendering to the GeckoLib block-entity renderer so the
        // 3D cauldron model shows in the world.
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return type == ModBlocks.COOKING_POT_ENTITY ? (w, p, s, be) -> CookingPotBlockEntity.tick(w, p, s, (CookingPotBlockEntity) be) : null;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof CookingPotBlockEntity pot)) return ActionResult.PASS;
        ItemStack stack = player.getStackInHand(hand);
        if (stack.isOf(Items.WATER_BUCKET)) {
            if (!world.isClient) {
                pot.fillRaw();
                if (!player.getAbilities().creativeMode) player.setStackInHand(hand, new ItemStack(Items.BUCKET));
                player.sendMessage(Text.translatable("message.project_survival.pot_raw"), true);
            }
            return ActionResult.SUCCESS;
        }
        if (stack.isOf(Items.GLASS_BOTTLE)) {
            if (!world.isClient) {
                if (pot.hasCleanWater()) {
                    pot.takeServing();
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                    player.getInventory().offerOrDrop(new ItemStack(ModItems.CLEAN_WATER_BOTTLE));
                    player.sendMessage(Text.translatable("message.project_survival.pot_clean"), true);
                } else if (pot.hasWater()) {
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                    player.getInventory().offerOrDrop(new ItemStack(ModItems.DIRTY_WATER_BOTTLE));
                } else {
                    player.sendMessage(Text.translatable("message.project_survival.pot_empty"), true);
                }
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}
