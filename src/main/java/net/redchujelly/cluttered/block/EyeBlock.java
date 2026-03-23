package net.redchujelly.cluttered.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

import java.util.List;

public class EyeBlock extends Block {

    public static final MapCodec<EyeBlock> CODEC = simpleCodec(EyeBlock::new);
    public static final BooleanProperty LOOKING_LEFT = BooleanProperty.create("looking_left");
    public static final IntegerProperty BLINK_FRAME = IntegerProperty.create("frame", 0, 5);

    public EyeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(LOOKING_LEFT, true)
                .setValue(BLINK_FRAME, 0));
    }

    @Override
    protected MapCodec<? extends EyeBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(BLINK_FRAME) == 0;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.hasProperty(BLINK_FRAME)) {
            int frame = state.getValue(BLINK_FRAME);
            if (frame < 5) {
                level.setBlock(pos, state.setValue(BLINK_FRAME, frame + 1), 2);
                level.scheduleTick(pos, this, 4);
            }
            if (frame == 5) {
                level.setBlock(pos, state.setValue(BLINK_FRAME, 0), 2);
            }
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isClientSide) {
            float r = random.nextFloat();
            if (r < 0.08f) {
                level.scheduleTick(pos, this, 0);
                level.playSound(null, pos, SoundEvents.FROGSPAWN_BREAK, SoundSource.BLOCKS);
            } else if (r < 0.5f) {
                level.setBlock(pos, state.setValue(LOOKING_LEFT, !state.getValue(LOOKING_LEFT)), 2);
                level.playSound(null, pos, SoundEvents.FROGSPAWN_HATCH, SoundSource.BLOCKS);
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOKING_LEFT, BLINK_FRAME);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("cluttered.eye_block.tooltip")
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}