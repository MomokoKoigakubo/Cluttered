package net.redchujelly.cluttered.block.multiblock;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MultiblockBlock extends HorizontalDirectionalBlock {

    private static final Map<Integer, IntegerProperty> PART_PROPERTIES = new ConcurrentHashMap<>();
    private static final ThreadLocal<Integer> CONSTRUCTING_MAX_PART = ThreadLocal.withInitial(() -> 2);

    private final IntegerProperty partProperty;
    private final int maxPart;
    private final int[][][] multiblockShape;
    private final Map<Integer, VoxelShape> partShapes;

    public static IntegerProperty getPartProperty(int maxPart) {
        return PART_PROPERTIES.computeIfAbsent(maxPart, k -> IntegerProperty.create("part", 1, k));
    }

    public MultiblockBlock(Properties properties, int maxPart, int[][][] multiblockShape, Map<Integer, VoxelShape> partShapes) {
        super(preInit(properties, maxPart));
        this.maxPart = maxPart;
        this.partProperty = getPartProperty(maxPart);
        this.multiblockShape = multiblockShape;
        this.partShapes = partShapes;
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(partProperty, 1));
    }

    private static Properties preInit(Properties properties, int maxPart) {
        CONSTRUCTING_MAX_PART.set(maxPart);
        return properties.pushReaction(PushReaction.BLOCK);
    }

    public IntegerProperty getPartProp() { return partProperty; }
    public int getMaxPart() { return maxPart; }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new MultiblockBlock(p, 2, new int[][][]{{{1},{2}}}, Map.of()));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();

        if (pos.getY() + multiblockShape.length >= level.getMaxY()) return null;

        for (int y = 0; y < multiblockShape.length; y++) {
            for (int x = 0; x < multiblockShape[y].length; x++) {
                for (int z = 0; z < multiblockShape[y][x].length; z++) {
                    if (multiblockShape[y][x][z] != 0) {
                        int xOff = getXOffset(facing, x, z);
                        int zOff = getZOffset(facing, x, z);
                        BlockPos checkPos = new BlockPos(pos.getX() + xOff, pos.getY() + y, pos.getZ() + zOff);
                        if (!level.getBlockState(checkPos).canBeReplaced()) {
                            return null;
                        }
                    }
                }
            }
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(partProperty, 1);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            if (state.getValue(partProperty) == 1 && !oldState.is(this)) {
                for (int y = 0; y < multiblockShape.length; y++) {
                    for (int x = 0; x < multiblockShape[y].length; x++) {
                        for (int z = 0; z < multiblockShape[y][x].length; z++) {
                            if ((x + y + z != 0) && multiblockShape[y][x][z] != 0) {
                                int xOff = getXOffset(facing, x, z);
                                int zOff = getZOffset(facing, x, z);
                                BlockPos partPos = new BlockPos(pos.getX() + xOff, pos.getY() + y, pos.getZ() + zOff);
                                level.setBlock(partPos,
                                        defaultBlockState()
                                                .setValue(partProperty, multiblockShape[y][x][z])
                                                .setValue(FACING, facing),
                                        2);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader levelReader,
                                     net.minecraft.world.level.ScheduledTickAccess tickAccess, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        BlockPos state1Pos;
        if (state.getValue(partProperty) != 1) {
            state1Pos = findPrimaryPos(pos, levelReader);
        } else {
            state1Pos = pos;
        }

        if (state1Pos != null) {
            if (!canSurvive(levelReader.getBlockState(state1Pos), levelReader, state1Pos)) {
                tickAccess.scheduleTick(pos, this, 0);
            }
        } else {
            tickAccess.scheduleTick(pos, this, 0);
        }
        return super.updateShape(state, levelReader, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos state1Pos;
        if (state.getValue(partProperty) != 1) {
            state1Pos = findPrimaryPos(pos, level);
        } else {
            state1Pos = pos;
        }

        if (state1Pos != null) {
            if (!canSurvive(level.getBlockState(state1Pos), level, state1Pos)) {
                level.destroyBlock(pos, true);
            }
        } else {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!level.getBlockState(pos).is(this)) return true;

        Direction facing = state.getValue(FACING);
        if (state.getValue(partProperty) != 1) return true;

        for (int y = 0; y < multiblockShape.length; y++) {
            for (int x = 0; x < multiblockShape[y].length; x++) {
                for (int z = 0; z < multiblockShape[y][x].length; z++) {
                    if (multiblockShape[y][x][z] != 0) {
                        int xOff = getXOffset(facing, x, z);
                        int zOff = getZOffset(facing, x, z);
                        BlockState partState = level.getBlockState(
                                new BlockPos(pos.getX() + xOff, pos.getY() + y, pos.getZ() + zOff));
                        int part = 0;
                        if (partState.hasProperty(partProperty))
                            part = partState.getValue(partProperty);
                        if (multiblockShape[y][x][z] != part) return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int part = state.getValue(partProperty);
        return partShapes.getOrDefault(part, Block.box(0, 0, 0, 16, 16, 16));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        int max = CONSTRUCTING_MAX_PART.get();
        IntegerProperty prop = getPartProperty(max);
        builder.add(FACING, prop);
    }

    private BlockPos findPrimaryPos(BlockPos currentPos, LevelReader level) {
        if (!level.getBlockState(currentPos).hasProperty(FACING)) return null;
        Direction facing = level.getBlockState(currentPos).getValue(FACING);
        int partNum = level.getBlockState(currentPos).getValue(partProperty);

        for (int y = 0; y < multiblockShape.length; y++) {
            for (int x = 0; x < multiblockShape[y].length; x++) {
                for (int z = 0; z < multiblockShape[y][x].length; z++) {
                    if (multiblockShape[y][x][z] == partNum) {
                        int xOff = -getXOffset(facing, x, z);
                        int zOff = -getZOffset(facing, x, z);
                        BlockPos possible = new BlockPos(
                                currentPos.getX() + xOff, currentPos.getY() - y, currentPos.getZ() + zOff);
                        BlockState possibleState = level.getBlockState(possible);
                        if (possibleState.is(this) && possibleState.getValue(FACING).equals(facing)) {
                            return possible;
                        }
                    }
                }
            }
        }
        return null;
    }

    protected int getXOffset(Direction facing, int x, int z) {
        return switch (facing) {
            case NORTH -> x;
            case SOUTH -> -x;
            case EAST -> z;
            case WEST -> -z;
            default -> 0;
        };
    }

    protected int getZOffset(Direction facing, int x, int z) {
        return switch (facing) {
            case NORTH -> -z;
            case SOUTH -> z;
            case EAST -> x;
            case WEST -> -x;
            default -> 0;
        };
    }
}