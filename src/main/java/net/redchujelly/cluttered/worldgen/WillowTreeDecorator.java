package net.redchujelly.cluttered.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class WillowTreeDecorator extends TreeDecorator {
    public static final MapCodec<WillowTreeDecorator> CODEC = com.mojang.serialization.Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(WillowTreeDecorator::new,
            (instance) -> instance.probability);

    private final float probability;

    private static final IntegerProperty GRADIENT = IntegerProperty.create("gradient", 1, 6);
    private static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    public WillowTreeDecorator(float probability) {
        super();
        this.probability = probability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return ModWorldGen.WILLOW_TREE_DECORATOR;
    }

    @Override
    public void place(Context pContext) {
        RandomSource randomsource = pContext.random();
        Block willowVines = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("cluttered", "willow_vines"));

        for (BlockPos leafPos : pContext.leaves()){
            if (pContext.isAir(leafPos.below())){
                if (randomsource.nextFloat() < this.probability) {
                    int strandLength = randomsource.nextInt(4,8);
                    if (randomsource.nextBoolean()){
                        strandLength -= 4;
                    }
                    for (int i = 0; i < strandLength;){
                        i++;
                        if (!pContext.isAir(leafPos.below(i))){
                            break;
                        }
                        BlockState vineState = willowVines.defaultBlockState();
                        if (vineState.hasProperty(GRADIENT)) {
                            vineState = vineState.setValue(GRADIENT, Math.min(i, 6));
                        }
                        if (vineState.hasProperty(BOTTOM)) {
                            vineState = vineState.setValue(BOTTOM, i == strandLength);
                        }
                        pContext.setBlock(leafPos.below(i), vineState);
                    }
                }
            }
        }
    }
}