package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.registry.ModBlocks;

import java.util.List;

public class PolaroidCameraBlock extends FurnitureBlock {

    private static final String[] POLAROID_OUTPUTS = {"polaroids_a", "polaroids_b", "polaroids_c"};

    public PolaroidCameraBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
    }

    @Override
    protected MapCodec<? extends PolaroidCameraBlock> codec() {
        return simpleCodec(p -> new PolaroidCameraBlock(p, Block.box(0, 0, 0, 16, 16, 16)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack s = player.getItemInHand(h);
            if (s.is(Items.PAPER)) {
                if (!level.isClientSide) {
                    s.shrink(1);
                    takePolaroid(level, pos);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        if (!level.isClientSide) {
            player.displayClientMessage(Component.literal("Use paper on the camera!"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.PAPER)) {
            if (!level.isClientSide) {
                stack.shrink(1);
                takePolaroid(level, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (other.is(Items.PAPER)) {
            if (!level.isClientSide) {
                other.shrink(1);
                takePolaroid(level, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.displayClientMessage(Component.literal("Use paper on the camera!"), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private void takePolaroid(Level level, BlockPos pos) {
        int rand = level.random.nextInt(POLAROID_OUTPUTS.length);
        Block polaroidBlock = ModBlocks.BLOCKS.get(
                ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, POLAROID_OUTPUTS[rand]));
        if (polaroidBlock != null) {
            popResource(level, pos, new ItemStack(polaroidBlock));
        }
        SoundEvent flashSound = BuiltInRegistries.SOUND_EVENT.get(
                ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "polaroid_flash"));
        if (flashSound != null) {
            level.playSound(null, pos, flashSound, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("cluttered.polaroid_camera.tooltip")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}