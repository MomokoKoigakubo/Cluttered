package net.redchujelly.cluttered.worldgen;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.redchujelly.cluttered.ClutteredMod;

public class ModWorldGen {

    public static final FoliagePlacerType<WillowFoliagePlacer> WILLOW_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "willow_foliage_placer"),
                    new FoliagePlacerType<>(WillowFoliagePlacer.CODEC));

    public static final FoliagePlacerType<PoplarFoliagePlacer> POPLAR_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "poplar_foliage_placer"),
                    new FoliagePlacerType<>(PoplarFoliagePlacer.CODEC));

    public static final FoliagePlacerType<CrabappleFoliagePlacer> CRABAPPLE_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "crabapple_foliage_placer"),
                    new FoliagePlacerType<>(CrabappleFoliagePlacer.CODEC));

    public static final FoliagePlacerType<SycamoreFoliagePlacer> SYCAMORE_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "sycamore_foliage_placer"),
                    new FoliagePlacerType<>(SycamoreFoliagePlacer.CODEC));

    public static final FoliagePlacerType<MapleFoliagePlacer> MAPLE_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "maple_foliage_placer"),
                    new FoliagePlacerType<>(MapleFoliagePlacer.CODEC));

    public static final FoliagePlacerType<BlueMushroomFoliagePlacer> BLUE_MUSHROOM_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "blue_mushroom_foliage_placer"),
                    new FoliagePlacerType<>(BlueMushroomFoliagePlacer.CODEC));

    public static final FoliagePlacerType<RedMushroomFoliagePlacer> RED_MUSHROOM_FOLIAGE_PLACER =
            Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "red_mushroom_foliage_placer"),
                    new FoliagePlacerType<>(RedMushroomFoliagePlacer.CODEC));

    public static final TrunkPlacerType<WillowTrunkPlacer> WILLOW_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "willow_trunk_placer"),
                    new TrunkPlacerType<>(WillowTrunkPlacer.CODEC));

    public static final TrunkPlacerType<RedMushroomTrunkPlacer> RED_MUSHROOM_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "red_mushroom_trunk_placer"),
                    new TrunkPlacerType<>(RedMushroomTrunkPlacer.CODEC));

    public static final TrunkPlacerType<CrabappleTrunkPlacer> CRABAPPLE_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "crabapple_trunk_placer"),
                    new TrunkPlacerType<>(CrabappleTrunkPlacer.CODEC));

    public static final TrunkPlacerType<SycamoreTrunkPlacer> SYCAMORE_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "sycamore_trunk_placer"),
                    new TrunkPlacerType<>(SycamoreTrunkPlacer.CODEC));

    public static final TrunkPlacerType<MapleTrunkPlacer> MAPLE_TRUNK_PLACER =
            Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "maple_trunk_placer"),
                    new TrunkPlacerType<>(MapleTrunkPlacer.CODEC));

    public static final TreeDecoratorType<WillowTreeDecorator> WILLOW_TREE_DECORATOR =
            Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE,
                    ResourceLocation.fromNamespaceAndPath(ClutteredMod.MOD_ID, "willow_tree_decorator"),
                    new TreeDecoratorType<>(WillowTreeDecorator.CODEC));

    public static void init() {
    }
}