package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlanterBlock extends FurnitureBlock {

    public PlanterBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
    }

    @Override
    protected MapCodec<? extends PlanterBlock> codec() {
        return simpleCodec(p -> new PlanterBlock(p, Block.box(0, 0, 0, 16, 16, 16)));
    }
}