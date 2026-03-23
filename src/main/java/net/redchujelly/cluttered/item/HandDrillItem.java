package net.redchujelly.cluttered.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.block.multiblock.MultiblockBlock;
import net.redchujelly.cluttered.registry.ModBlocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HandDrillItem extends Item {

    private static Map<Block, Block> BLOCK_CYCLE_MAP;

    public HandDrillItem(Properties properties) {
        super(properties);
    }

    private static Map<Block, Block> getCycleMap() {
        if (BLOCK_CYCLE_MAP == null) {
            BLOCK_CYCLE_MAP = new HashMap<>();
            addCycle("willow_bookshelf_black_cat", "willow_bookshelf_calico_cat",
                    "willow_bookshelf_bottles", "willow_bookshelf_vase", "willow_bookshelf_cobweb");
            addCycle("chalcedony_pillar", "chalcedony_pillar_base", "chalcedony_pillar_doric",
                    "chalcedony_pillar_ionic");
            addCycle("chalcedony_pillar_starry", "chalcedony_pillar_starry_base",
                    "chalcedony_pillar_starry_doric", "chalcedony_pillar_starry_ionic");
            addCycle("deep_chalcedony_pillar", "deep_chalcedony_pillar_base",
                    "deep_chalcedony_pillar_doric", "deep_chalcedony_pillar_ionic");
            addCycle("deep_chalcedony_pillar_starry", "deep_chalcedony_pillar_starry_base",
                    "deep_chalcedony_pillar_starry_doric", "deep_chalcedony_pillar_starry_ionic");
            addCycle("marble_pillar", "marble_pillar_base", "marble_pillar_doric", "marble_pillar_ionic");
            addCycle("colosseo_pillar", "colosseo_pillar_base", "colosseo_pillar_top");
        }
        return BLOCK_CYCLE_MAP;
    }

    private static void addCycle(String... names) {
        Block[] blocks = new Block[names.length];
        for (int i = 0; i < names.length; i++) {
            blocks[i] = ModBlocks.BLOCKS.get(
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, names[i]));
        }
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i] != null && blocks[(i + 1) % blocks.length] != null) {
                BLOCK_CYCLE_MAP.put(blocks[i], blocks[(i + 1) % blocks.length]);
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        Map<Block, Block> cycleMap = getCycleMap();
        if (cycleMap.containsKey(block)) {
            if (!level.isClientSide) {
                Block nextBlock = cycleMap.get(block);
                BlockState newState = nextBlock.defaultBlockState();
                if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                        && newState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                    newState = newState.setValue(
                            BlockStateProperties.HORIZONTAL_FACING,
                            state.getValue(BlockStateProperties.HORIZONTAL_FACING));
                }
                level.setBlock(pos, newState, 3);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (block instanceof MultiblockBlock || block instanceof DoorBlock) {
            return InteractionResult.PASS;
        }

        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            if (!level.isClientSide) {
                net.minecraft.core.Direction current = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                BlockState rotated = state.setValue(BlockStateProperties.HORIZONTAL_FACING, current.getClockWise());
                level.setBlock(pos, rotated, 3);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            if (!level.isClientSide) {
                net.minecraft.core.Direction current = state.getValue(BlockStateProperties.FACING);
                net.minecraft.core.Direction[] dirs = net.minecraft.core.Direction.values();
                net.minecraft.core.Direction next = dirs[(current.ordinal() + 1) % dirs.length];
                BlockState rotated = state.setValue(BlockStateProperties.FACING, next);
                level.setBlock(pos, rotated, 3);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        } else if (state.hasProperty(BlockStateProperties.AXIS)) {
            if (!level.isClientSide) {
                net.minecraft.core.Direction.Axis current = state.getValue(BlockStateProperties.AXIS);
                net.minecraft.core.Direction.Axis next = switch (current) {
                    case X -> net.minecraft.core.Direction.Axis.Y;
                    case Y -> net.minecraft.core.Direction.Axis.Z;
                    case Z -> net.minecraft.core.Direction.Axis.X;
                };
                BlockState rotated = state.setValue(BlockStateProperties.AXIS, next);
                level.setBlock(pos, rotated, 3);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.cluttered.hand_drill.tooltip")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}