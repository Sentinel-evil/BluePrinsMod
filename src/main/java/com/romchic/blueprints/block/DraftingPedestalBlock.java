package com.romchic.blueprints.block;

import com.mojang.serialization.MapCodec;
import com.romchic.blueprints.block.entity.DraftingPedestalBlockEntity;
import com.romchic.blueprints.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DraftingPedestalBlock extends BaseEntityBlock {
    public static final MapCodec<DraftingPedestalBlock> CODEC = simpleCodec(DraftingPedestalBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public DraftingPedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DraftingPedestalBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player) {
            if (level.getBlockEntity(pos) instanceof DraftingPedestalBlockEntity pedestalBE) {
                pedestalBE.setOwnerUuid(player.getUUID());
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof DraftingPedestalBlockEntity pedestalBE) {
            pedestalBE.setOwnerUuid(player.getUUID());
            ItemStack current = pedestalBE.getHeldItem();

            // Place Blueprint or Sketch onto empty pedestal
            if (current.isEmpty() && (stack.is(ModRegistries.BLUEPRINT.get()) || stack.is(ModRegistries.SKETCH.get()))) {
                if (!level.isClientSide) {
                    pedestalBE.setHeldItem(stack.copyWithCount(1));
                    stack.shrink(1);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            // Or take existing item off the pedestal
            if (!current.isEmpty()) {
                if (!level.isClientSide) {
                    player.getInventory().placeItemBackInInventory(current.copy());
                    pedestalBE.setHeldItem(ItemStack.EMPTY);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof DraftingPedestalBlockEntity pedestalBE) {
            ItemStack current = pedestalBE.getHeldItem();
            if (!current.isEmpty()) {
                if (!level.isClientSide) {
                    player.getInventory().placeItemBackInInventory(current.copy());
                    pedestalBE.setHeldItem(ItemStack.EMPTY);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof DraftingPedestalBlockEntity pedestalBE) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pedestalBE.getHeldItem());
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}