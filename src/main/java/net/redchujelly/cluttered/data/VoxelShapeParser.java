package net.redchujelly.cluttered.data;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VoxelShapeParser {

public static VoxelShape parse(int[] shape){
    return Block.box(shape[0],shape[1],shape[2],shape[3],shape[4],shape[5]);
}

public static VoxelShape parseMultiple(int[][] shapes){
    VoxelShape result = parse(shapes[0]);
    for(int i = 1; i< shapes.length; i++){
        result = Shapes.or(result, parse(shapes[i]));
    }
    return result;
}
}