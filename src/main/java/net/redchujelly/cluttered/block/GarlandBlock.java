package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.redchujelly.cluttered.registry.ModItems;

public class GarlandBlock extends FurnitureBlock {

    public enum GarlandOffset implements StringRepresentable {
        CENTER("center"),
        RIGHT("right"),
        LEFT("left");

        private final String name;
        GarlandOffset(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return name; }
    }

    public static final EnumProperty<GarlandOffset> OFFSET = EnumProperty.create("offset", GarlandOffset.class);

    public GarlandBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, net.minecraft.core.Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(OFFSET, GarlandOffset.CENTER));
    }

    @Override
    protected MapCodec<? extends GarlandBlock> codec() {
        return simpleCodec(p -> new GarlandBlock(p, Block.box(0, 0, 0, 16, 16, 16)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OFFSET);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null ? state.setValue(OFFSET, GarlandOffset.CENTER) : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.HAND_DRILL.asItem()) && !player.isCrouching()) {
            if (!level.isClientSide) {
                GarlandOffset current = state.getValue(OFFSET);
                GarlandOffset next = switch (current) {
                    case CENTER -> GarlandOffset.RIGHT;
                    case RIGHT -> GarlandOffset.LEFT;
                    case LEFT -> GarlandOffset.CENTER;
                };
                level.setBlock(pos, state.setValue(OFFSET, next), 2);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}