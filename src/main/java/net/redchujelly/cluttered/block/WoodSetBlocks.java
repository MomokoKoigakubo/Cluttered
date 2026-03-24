package net.redchujelly.cluttered.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.registry.ModBlocks;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class WoodSetBlocks {

    private static final String[] WOOD_TYPES = {
            "willow", "flowering_willow",
            "poplar", "flowering_poplar",
            "crabapple", "flowering_crabapple",
            "sycamore", "fluorescent_maple",
            "blue_mushroom", "red_mushroom"
    };

    private static final Map<String, String> TREE_FEATURE_KEYS = Map.ofEntries(
            Map.entry("willow", "willow"),
            Map.entry("poplar", "poplar"),
            Map.entry("crabapple", "crabapple"),
            Map.entry("sycamore", "sycamore"),
            Map.entry("fluorescent_maple", "fluorescent_maple"),
            Map.entry("blue_mushroom", "blue_mushroom"),
            Map.entry("red_mushroom", "red_mushroom")
    );

    private static final Set<String> NO_SAPLING = Set.of(
            "flowering_willow", "flowering_poplar", "flowering_crabapple"
    );

    private static final Map<String, WoodType> CUSTOM_WOOD_TYPES = new HashMap<>();

    public static Map<String, WoodType> getCustomWoodTypes() {
        return CUSTOM_WOOD_TYPES;
    }

    private static WoodType getOrCreateWoodType(String name) {
        return CUSTOM_WOOD_TYPES.computeIfAbsent(name, n -> {
            BlockSetType blockSetType = new BlockSetType(n);
            registerBlockSetType(blockSetType);
            WoodType woodType = new WoodType(n, blockSetType);
            registerWoodType(woodType);
            return woodType;
        });
    }

    private static void registerBlockSetType(BlockSetType type) {
        try {
            java.lang.reflect.Method m = BlockSetType.class.getDeclaredMethod("register", BlockSetType.class);
            m.setAccessible(true);
            m.invoke(null, type);
        } catch (Exception e) {
            ClutteredMod.LOGGER.error("Failed to register BlockSetType: {}", type, e);
        }
    }

    private static void registerWoodType(WoodType type) {
        try {
            java.lang.reflect.Method m = WoodType.class.getDeclaredMethod("register", WoodType.class);
            m.setAccessible(true);
            m.invoke(null, type);
        } catch (Exception e) {
            ClutteredMod.LOGGER.error("Failed to register WoodType: {}", type, e);
        }
    }

    public static void registerAll() {
        for (String wood : WOOD_TYPES) {
            registerWoodSet(wood);
        }
    }

    private static TreeGrower getTreeGrower(String name) {
        String featureKey = TREE_FEATURE_KEYS.getOrDefault(name, name);
        ResourceKey<ConfiguredFeature<?, ?>> configuredFeatureKey = ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, featureKey));
        return new TreeGrower(
                featureKey,
                Optional.empty(),
                Optional.of(configuredFeatureKey),
                Optional.empty()
        );
    }

    public static void registerWoodSet(String name) {
        BlockBehaviour.Properties leavesProps = BlockBehaviour.Properties.of()
                .setId(ModBlocks.key(name + "_leaves"))
                .mapColor(MapColor.PLANT)
                .strength(0.2F)
                .randomTicks()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY);

        ModBlocks.registerIfAbsent(name + "_log",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).setId(ModBlocks.key(name + "_log"))));
        ModBlocks.registerIfAbsent("stripped_" + name + "_log",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG).setId(ModBlocks.key("stripped_" + name + "_log"))));

        ModBlocks.registerIfAbsent(name + "_wood",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).setId(ModBlocks.key(name + "_wood"))));
        ModBlocks.registerIfAbsent("stripped_" + name + "_wood",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD).setId(ModBlocks.key("stripped_" + name + "_wood"))));

        Block planks = ModBlocks.registerIfAbsent(name + "_planks",
                () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(ModBlocks.key(name + "_planks"))));

        ModBlocks.registerIfAbsent(name + "_stairs",
                () -> new StairBlock(planks.defaultBlockState(),
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS).setId(ModBlocks.key(name + "_stairs"))));

        ModBlocks.registerIfAbsent(name + "_slab",
                () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB).setId(ModBlocks.key(name + "_slab"))));

        ModBlocks.registerIfAbsent(name + "_fence",
                () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).setId(ModBlocks.key(name + "_fence"))));

        WoodType woodType = getOrCreateWoodType(name);
        BlockSetType blockSetType = woodType.setType();

        ModBlocks.registerIfAbsent(name + "_fence_gate",
                () -> new FenceGateBlock(woodType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE).setId(ModBlocks.key(name + "_fence_gate"))));

        ModBlocks.registerIfAbsent(name + "_door",
                () -> new DoorBlock(blockSetType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).setId(ModBlocks.key(name + "_door"))));

        ModBlocks.registerIfAbsent(name + "_trapdoor",
                () -> new TrapDoorBlock(blockSetType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR).setId(ModBlocks.key(name + "_trapdoor"))));

        ModBlocks.registerIfAbsent(name + "_button",
                () -> new ButtonBlock(blockSetType, 30,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON).setId(ModBlocks.key(name + "_button"))));

        ModBlocks.registerIfAbsent(name + "_pressure_plate",
                () -> new PressurePlateBlock(blockSetType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE).setId(ModBlocks.key(name + "_pressure_plate"))));

        ModBlocks.registerIfAbsent(name + "_sign",
                () -> new ClutteredStandingSignBlock(woodType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN).setId(ModBlocks.key(name + "_sign"))));

        ModBlocks.registerIfAbsent(name + "_wall_sign",
                () -> new ClutteredWallSignBlock(woodType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).setId(ModBlocks.key(name + "_wall_sign"))));

        ModBlocks.registerIfAbsent(name + "_hanging_sign",
                () -> new ClutteredCeilingHangingSignBlock(woodType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN).setId(ModBlocks.key(name + "_hanging_sign"))));

        ModBlocks.registerIfAbsent(name + "_wall_hanging_sign",
                () -> new ClutteredWallHangingSignBlock(woodType,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).setId(ModBlocks.key(name + "_wall_hanging_sign"))));

        ModBlocks.registerIfAbsent(name + "_leaves",
                () -> new Block(leavesProps));

        if (!NO_SAPLING.contains(name)) {
            boolean isMushroom = name.equals("blue_mushroom") || name.equals("red_mushroom");
            if (isMushroom) {
                ModBlocks.registerIfAbsent(name + "_sapling",
                        () -> new MushroomSaplingBlock(getTreeGrower(name),
                                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(ModBlocks.key(name + "_sapling"))));
            } else {
                ModBlocks.registerIfAbsent(name + "_sapling",
                        () -> new SaplingBlock(getTreeGrower(name),
                                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(ModBlocks.key(name + "_sapling"))));
            }
        }
    }
}