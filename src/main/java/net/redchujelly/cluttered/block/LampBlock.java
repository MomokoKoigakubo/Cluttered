package net.redchujelly.cluttered.block;

import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LampBlock extends FurnitureBlock {

    public LampBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
    }

    @Override
    protected MapCodec<? extends FurnitureBlock> codec() {
        return simpleCodec(p -> new LampBlock(p, Block.box(0,0,0,16,16,16)));
    }

}