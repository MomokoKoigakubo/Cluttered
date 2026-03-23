package net.redchujelly.cluttered.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.block.WillowVinesBlock;
import net.redchujelly.cluttered.block.CustomJukeboxBlock;
import net.redchujelly.cluttered.block.StorageBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.redchujelly.cluttered.data.FurnitureLoader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModBlocks {

    public static final Map<ResourceLocation, Block> BLOCKS = new LinkedHashMap<>();
    private static final List<Block> STORAGE_BLOCKS = new ArrayList<>();
    private static final List<Block> JUKEBOX_BLOCKS = new ArrayList<>();
    private static final List<Block> SIGN_BLOCKS = new ArrayList<>();
    private static final List<Block> HANGING_SIGN_BLOCKS = new ArrayList<>();

    public static Block register(String name, Block block) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, name);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        BLOCKS.put(id, block);
        if (block instanceof StorageBlock) {
            STORAGE_BLOCKS.add(block);
        }
        if (block instanceof CustomJukeboxBlock) {
            JUKEBOX_BLOCKS.add(block);
        }
        if (block instanceof StandingSignBlock || block instanceof WallSignBlock) {
            SIGN_BLOCKS.add(block);
        }
        if (block instanceof CeilingHangingSignBlock || block instanceof WallHangingSignBlock) {
            HANGING_SIGN_BLOCKS.add(block);
        }
        return block;
    }

    public static Block[] getStorageBlocks() {
        return STORAGE_BLOCKS.toArray(new Block[0]);
    }

    public static Block[] getJukeboxBlocks() {
        return JUKEBOX_BLOCKS.toArray(new Block[0]);
    }

    public static Block[] getSignBlocks() {
        return SIGN_BLOCKS.toArray(new Block[0]);
    }

    public static Block[] getHangingSignBlocks() {
        return HANGING_SIGN_BLOCKS.toArray(new Block[0]);
    }

    public static Block WILLOW_VINES;

    public static void init() {
        WILLOW_VINES = register("willow_vines", new WillowVinesBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PLANT)
                        .noCollission()
                        .instabreak()
                        .sound(SoundType.VINE)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)));

        FurnitureLoader.loadAll();
    }
}