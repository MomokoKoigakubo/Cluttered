package net.redchujelly.cluttered.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.block.*;
import net.redchujelly.cluttered.block.multiblock.MultiblockBedBlock;
import net.redchujelly.cluttered.block.multiblock.MultiblockOpenableBlock;
import net.redchujelly.cluttered.block.multiblock.MultiblockSinkBlock;
import net.redchujelly.cluttered.block.multiblock.MultiblockBlock;
import net.redchujelly.cluttered.block.multiblock.MultiblockChairBlock;
import net.redchujelly.cluttered.registry.ModBlocks;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Optional;
import java.util.stream.Stream;

public class FurnitureLoader {

    private static final Gson GSON = new GsonBuilder().create();

    public static void loadAll() {
        try {
            Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(ClutteredMod.MOD_ID);
            if (mod.isEmpty()) return;

            Path furniturePath = mod.get().findPath("data/cluttered/furniture").orElse(null);
            if (furniturePath == null) {
                ClutteredMod.LOGGER.error("Furniture directory not found!");
                return;
            }

            try (Stream<Path> files = Files.list(furniturePath)) {
                files.filter(p -> p.toString().endsWith(".json"))
                     .sorted()
                     .forEach(p -> {
                         String fileName = p.getFileName().toString();
                         String name = fileName.substring(0, fileName.length() - 5);
                         loadFurniture(name);
                     });
            }
        } catch (Exception e) {
            ClutteredMod.LOGGER.error("Failed to scan furniture directory", e);
        }
        WoodSetBlocks.registerAll();
    }

    private static void loadFurniture(String name) {
        String path = "data/cluttered/furniture/" + name + ".json";
        try {
            InputStream stream = FurnitureLoader.class.getClassLoader().getResourceAsStream(path);
            if (stream == null) {
                ClutteredMod.LOGGER.warn("Missing furniture JSON: {}", path);
                return;
            }
            InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            FurnitureDefinition def = GSON.fromJson(reader, FurnitureDefinition.class);
            reader.close();

            Block block = createBlock(name, def);
            ModBlocks.register(name, block);
        } catch (Exception e) {
            ClutteredMod.LOGGER.error("Failed to load furniture: {}", name, e);
        }
    }

    private static net.minecraft.world.level.material.MapColor parseMapColor(String color) {
        if (color == null) return null;
        return switch (color.toLowerCase()) {
            case "brown" -> net.minecraft.world.level.material.MapColor.WOOD;
            case "white" -> net.minecraft.world.level.material.MapColor.SNOW;
            case "gray", "grey" -> net.minecraft.world.level.material.MapColor.COLOR_GRAY;
            case "black" -> net.minecraft.world.level.material.MapColor.COLOR_BLACK;
            case "red" -> net.minecraft.world.level.material.MapColor.COLOR_RED;
            case "green" -> net.minecraft.world.level.material.MapColor.COLOR_GREEN;
            case "blue" -> net.minecraft.world.level.material.MapColor.COLOR_BLUE;
            case "yellow" -> net.minecraft.world.level.material.MapColor.COLOR_YELLOW;
            case "orange" -> net.minecraft.world.level.material.MapColor.COLOR_ORANGE;
            case "pink" -> net.minecraft.world.level.material.MapColor.COLOR_PINK;
            case "purple" -> net.minecraft.world.level.material.MapColor.COLOR_PURPLE;
            case "cyan" -> net.minecraft.world.level.material.MapColor.COLOR_CYAN;
            case "stone" -> net.minecraft.world.level.material.MapColor.STONE;
            case "metal", "iron" -> net.minecraft.world.level.material.MapColor.METAL;
            case "plant" -> net.minecraft.world.level.material.MapColor.PLANT;
            case "wool" -> net.minecraft.world.level.material.MapColor.WOOL;
            default -> null;
        };
    }

    private static Block createBlock(String name, FurnitureDefinition def) {
        net.minecraft.resources.ResourceKey<Block> key = ModBlocks.key(name);
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of().setId(key).noOcclusion();
        net.minecraft.world.level.material.MapColor mapColor = parseMapColor(def.getMapColor());
        if (mapColor != null) props = props.mapColor(mapColor);
        VoxelShape shape = def.getShape() != null ? VoxelShapeParser.parse(def.getShape()) : null;

        return switch (def.getType()) {
            case "chair" -> new ChairBlock(props, shape, def.getSeatOffset());
            case "lamp" -> {
                if (def.getMaxPart() > 0 && def.getMultiblockShape() != null) {
                    yield new MultiblockBlock(props.lightLevel(state -> def.getLightLevel()),
                            def.getMaxPart(), def.getMultiblockShape(), java.util.Map.of());
                } else {
                    yield new LampBlock(props.lightLevel(state -> def.getLightLevel()), shape);
                }
            }
            case "storage" -> new StorageBlock(props, shape, def.getStorageRows());
            case "full_block" -> new FullBlock(BlockBehaviour.Properties.of().setId(key));
            case "multiblock_chair" -> new MultiblockChairBlock(props,
                    def.getMaxPart(), def.getMultiblockShape(),
                    java.util.Map.of(), def.getSeatOffset());
            case "multiblock_bed" -> new MultiblockBedBlock(props,
                    def.getMaxPart(), def.getMultiblockShape(),
                    java.util.Map.of());
            case "multiblock" -> new MultiblockBlock(props,
                    def.getMaxPart(), def.getMultiblockShape(),
                    java.util.Map.of());
            case "multiblock_openable" -> new MultiblockOpenableBlock(props,
                    def.getMaxPart(), def.getMultiblockShape(),
                    java.util.Map.of());
            case "multiblock_sink" -> new MultiblockSinkBlock(props,
                    def.getMaxPart(), def.getMultiblockShape(),
                    java.util.Map.of());
            case "tv" -> new TVBlock(props.lightLevel(state -> state.getValue(TVBlock.CHANNEL) == 0 ? 0 : 6), shape);
            case "sink" -> new SinkBlock(props, shape);
            case "jukebox" -> new CustomJukeboxBlock(props);
            case "camera" -> new net.redchujelly.cluttered.block.PolaroidCameraBlock(props, shape);
            case "lightable" -> new net.redchujelly.cluttered.block.LightableBlock(
                    props.lightLevel(state -> state.getValue(net.redchujelly.cluttered.block.LightableBlock.LIT) ? def.getLightLevel() : 0), shape);
            case "rubiks_cube" -> new net.redchujelly.cluttered.block.RubiksCubeBlock(props, shape);
            case "garland" -> new net.redchujelly.cluttered.block.GarlandBlock(props, shape);
            case "eye_block" -> new net.redchujelly.cluttered.block.EyeBlock(
                    BlockBehaviour.Properties.of().setId(key).randomTicks().noOcclusion());
            case "door" -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).setId(key));
            case "slab" -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB).setId(key));
            case "stairs" -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS).setId(key));
            case "stone_slab" -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_SLAB).setId(key));
            case "stone_stairs" -> new StairBlock(Blocks.STONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS).setId(key));
            case "pane" -> new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE).setId(key));
            case "fence" -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).setId(key));
            case "stone_fence" -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_BRICK_FENCE).setId(key));
            case "fence_gate" -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE).setId(key).noOcclusion());
            case "stone_fence_gate" -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE).setId(key).noOcclusion());
            case "pillar" -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).setId(key).noOcclusion());
            case "carpet" -> new CarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CARPET).setId(key));
            case "lichen" -> new GlowLichenBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOW_LICHEN).setId(key).noOcclusion());
            case "planter" -> new net.redchujelly.cluttered.block.PlanterBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).setId(key).noOcclusion(),
                    shape != null ? shape : Block.box(0, 0, 0, 16, 16, 16));
            default -> new FurnitureBlock(props, shape);
        };
    }
}