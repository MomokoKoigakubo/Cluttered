package net.redchujelly.cluttered.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.redchujelly.cluttered.registry.ModBlockEntities;

public class CustomJukeboxBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final BooleanProperty HAS_RECORD = BlockStateProperties.HAS_RECORD;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);

    public CustomJukeboxBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(HAS_RECORD, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(CustomJukeboxBlock::new);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(HAS_RECORD)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        } else if (stack.has(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE)) {
            if (!level.isClientSide()) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CustomJukeboxBlockEntity jukebox) {
                    ItemStack discCopy = stack.copyWithCount(1);
                    jukebox.setRecord(discCopy);
                    level.setBlock(pos, state.setValue(HAS_RECORD, true), 2);
                    level.gameEvent(GameEvent.JUKEBOX_PLAY, pos, GameEvent.Context.of(player, state));
                    JukeboxPlayable playable = discCopy.get(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE);
                    if (playable != null && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        Optional<net.minecraft.core.Holder<net.minecraft.world.item.JukeboxSong>> songHolder =
                            playable.song().unwrap(serverLevel.registryAccess());
                        songHolder.ifPresent(holder -> {
                            net.minecraft.world.item.JukeboxSong song = holder.value();
                            serverLevel.playSeededSound(null,
                                (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5,
                                song.soundEvent(), net.minecraft.sounds.SoundSource.RECORDS,
                                4.0f, 1.0f, 0L);
                            net.minecraft.network.chat.Component nowPlaying = net.minecraft.network.chat.Component
                                .translatable("record.nowPlaying", song.description())
                                .withStyle(net.minecraft.ChatFormatting.ITALIC);
                            for (net.minecraft.server.level.ServerPlayer sp : serverLevel.players()) {
                                if (sp.blockPosition().closerThan(pos, 64)) {
                                    sp.displayClientMessage(nowPlaying, true);
                                }
                            }
                        });
                    }
                    stack.shrink(1);
                    player.awardStat(Stats.PLAY_RECORD);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (state.getValue(HAS_RECORD)) {
            if (!level.isClientSide()) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CustomJukeboxBlockEntity jukebox) {
                    ItemStack record = jukebox.getRecord();
                    if (!record.isEmpty()) {
                        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                            for (net.minecraft.server.level.ServerPlayer sp : serverLevel.players()) {
                                if (sp.blockPosition().closerThan(pos, 64)) {
                                    sp.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(
                                        null, net.minecraft.sounds.SoundSource.RECORDS));
                                }
                            }
                        }
                        level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, pos, GameEvent.Context.of(player, state));
                        Block.popResource(level, pos, record);
                        jukebox.setRecord(ItemStack.EMPTY);
                        level.setBlock(pos, state.setValue(HAS_RECORD, false), 2);
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && state.getValue(HAS_RECORD)) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CustomJukeboxBlockEntity jukebox) {
                ItemStack record = jukebox.getRecord();
                if (!record.isEmpty()) {
                    if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        for (net.minecraft.server.level.ServerPlayer sp : serverLevel.players()) {
                            if (sp.blockPosition().closerThan(pos, 64)) {
                                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(
                                    null, net.minecraft.sounds.SoundSource.RECORDS));
                            }
                        }
                    }
                    level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, pos, GameEvent.Context.of(player, state));
                    Block.popResource(level, pos, record);
                    jukebox.clearContent();
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(HAS_RECORD) ? 15 : 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CustomJukeboxBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_RECORD);
    }
}