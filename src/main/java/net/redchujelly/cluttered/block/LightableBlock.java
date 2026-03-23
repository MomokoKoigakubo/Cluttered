package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LightableBlock extends FurnitureBlock {

    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public LightableBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, net.minecraft.core.Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends LightableBlock> codec() {
        return simpleCodec(p -> new LightableBlock(p, Block.box(0, 0, 0, 16, 16, 16)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null ? state.setValue(LIT, false) : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LIT) && !state.getValue(WATERLOGGED) && stack.getItem() instanceof FlintAndSteelItem) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, true), 2);
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS);
                stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        if (state.getValue(LIT)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, false), 2);
                level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;

        if (state.getLightEmission() >= 15) {
            if (random.nextFloat() < 0.1f) {
                level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            double ox = (random.nextDouble() - 0.5) * 0.25;
            double oz = (random.nextDouble() - 0.5) * 0.25;
            level.addParticle(ParticleTypes.SMOKE, x + ox, y + 0.5625, z + oz, 0, 0, 0);
            level.addParticle(ParticleTypes.FLAME, x + ox, y + 0.5625, z + oz, 0, 0, 0);
            if (random.nextFloat() < 0.2f) {
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + ox, y + 0.5625, z + oz, 0, 0.03, 0);
            }
        } else {
            double ox = (random.nextDouble() - 0.5) * 0.5;
            double oz = (random.nextDouble() - 0.5) * 0.5;
            level.addParticle(ParticleTypes.SMALL_FLAME, x + ox, y + 0.25, z + oz, 0, 0, 0);
            if (random.nextFloat() < 0.3f) {
                level.addParticle(ParticleTypes.SMOKE, x + ox, y + 0.25, z + oz, 0, 0, 0);
                if (random.nextFloat() < 0.17f) {
                    level.playLocalSound(x, y, z, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
                }
            }
        }
    }
}