package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;


public class FullBlock extends Block {

    public static final MapCodec<FullBlock> CODEC = simpleCodec(FullBlock::new);

    public FullBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}