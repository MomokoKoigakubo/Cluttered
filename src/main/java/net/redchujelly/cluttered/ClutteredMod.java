package net.redchujelly.cluttered;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.redchujelly.cluttered.block.multiblock.MultiblockBedBlock;
import net.redchujelly.cluttered.registry.ModBlockEntities;
import net.redchujelly.cluttered.registry.ModBlocks;
import net.redchujelly.cluttered.registry.ModCreativeTab;
import net.redchujelly.cluttered.registry.ModEntities;
import net.redchujelly.cluttered.registry.ModItems;
import net.redchujelly.cluttered.screen.ModScreenHandlers;
import net.redchujelly.cluttered.worldgen.ModWorldGen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClutteredMod implements ModInitializer {

    public static final String MOD_ID = "cluttered";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Cluttered initializing...");

        ModWorldGen.init();
        ModScreenHandlers.init();
        ModEntities.init();
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModCreativeTab.init();


        for (var entry : ModBlocks.BLOCKS.entrySet()) {
            String name = entry.getKey().getPath();
            Block block = entry.getValue();
            if ((name.endsWith("_log") || name.endsWith("_wood")) && !name.startsWith("stripped_")) {
                Block stripped = ModBlocks.BLOCKS.get(
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "stripped_" + name));
                if (stripped != null) {
                    net.fabricmc.fabric.api.registry.StrippableBlockRegistry.register(block, stripped);
                }
            }
        }

        for (var entry : ModBlocks.BLOCKS.entrySet()) {
            String name = entry.getKey().getPath();
            Block block = entry.getValue();
            if (name.endsWith("_log") || name.endsWith("_wood") || name.endsWith("_planks")) {
                FuelRegistry.INSTANCE.add(block, 300);
            } else if (name.endsWith("_slab")) {
                FuelRegistry.INSTANCE.add(block, 150);
            } else if (name.endsWith("_button") || name.endsWith("_sapling")) {
                FuelRegistry.INSTANCE.add(block, 100);
            }
        }


        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            String path = key.location().getPath();
            if (path.contains("chests/spawn_bonus_chest") || path.contains("chests/abandoned_mineshaft")
                    || path.contains("chests/simple_dungeon") || path.contains("chests/shipwreck_supply")
                    || path.contains("chests/village")) {
                String[] saplings = {"willow_sapling", "poplar_sapling", "crabapple_sapling",
                        "sycamore_sapling", "fluorescent_maple_sapling", "blue_mushroom_sapling", "red_mushroom_sapling"};
                LootPool.Builder pool = LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f));
                for (String sapling : saplings) {
                    Block saplingBlock = ModBlocks.BLOCKS.get(
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, sapling));
                    if (saplingBlock != null) {
                        pool.add(LootItem.lootTableItem(saplingBlock));
                    }
                }
                tableBuilder.pool(pool.build());
            }
        });


        net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper.registerWanderingTraderOffers(1, trades -> {
            String[] saplings = {"willow_sapling", "poplar_sapling", "blue_mushroom_sapling",
                    "red_mushroom_sapling", "crabapple_sapling", "sycamore_sapling", "fluorescent_maple_sapling"};
            for (String sapling : saplings) {
                Block saplingBlock = ModBlocks.BLOCKS.get(
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, sapling));
                if (saplingBlock != null) {
                    final Block sb = saplingBlock;
                    trades.add((trader, random) -> new net.minecraft.world.item.trading.MerchantOffer(
                            new net.minecraft.world.item.trading.ItemCost(net.minecraft.world.item.Items.EMERALD, 5),
                            new net.minecraft.world.item.ItemStack(sb), 8, 4, 0.2f));
                }
            }
        });


        EntitySleepEvents.ALLOW_BED.register((entity, sleepingPos, state, vanillaResult) -> {
            if (state.getBlock() instanceof MultiblockBedBlock) {
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
            return vanillaResult ? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.FAIL;
        });


        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, sleepingPos) -> {
            return player.level().getBlockState(sleepingPos).getBlock() instanceof MultiblockBedBlock;
        });


        EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.register((entity, sleepingPos, sleepingDirection) -> {
            net.minecraft.world.level.block.state.BlockState bedState = entity.level().getBlockState(sleepingPos);
            if (bedState.getBlock() instanceof MultiblockBedBlock) {
                return bedState.getValue(MultiblockBedBlock.FACING);
            }
            return sleepingDirection;
        });


        EntitySleepEvents.MODIFY_WAKE_UP_POSITION.register((entity, sleepingPos, bedState, wakeUpPos) -> {
            if (bedState.getBlock() instanceof MultiblockBedBlock) {
                net.minecraft.core.Direction facing = bedState.getValue(MultiblockBedBlock.FACING);
                net.minecraft.core.Direction side = facing.getClockWise();
                BlockPos sidePos = sleepingPos.relative(side);
                if (entity.level().getBlockState(sidePos).isAir()) {
                    return new net.minecraft.world.phys.Vec3(sidePos.getX() + 0.5, sidePos.getY(), sidePos.getZ() + 0.5);
                }
                sidePos = sleepingPos.relative(side.getOpposite());
                if (entity.level().getBlockState(sidePos).isAir()) {
                    return new net.minecraft.world.phys.Vec3(sidePos.getX() + 0.5, sidePos.getY(), sidePos.getZ() + 0.5);
                }
                return new net.minecraft.world.phys.Vec3(sleepingPos.getX() + 0.5, sleepingPos.getY() + 1, sleepingPos.getZ() + 0.5);
            }
            return wakeUpPos;
        });


        EntitySleepEvents.SET_BED_OCCUPATION_STATE.register((entity, sleepingPos, bedState, occupied) -> {
            if (bedState.getBlock() instanceof MultiblockBedBlock) {
                entity.level().setBlock(sleepingPos, bedState.setValue(MultiblockBedBlock.OCCUPIED, occupied), 3);
                return true;
            }
            return false;
        });


        EntitySleepEvents.START_SLEEPING.register((entity, sleepingPos) -> {
            if (entity instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                if (entity.level().getBlockState(sleepingPos).getBlock() instanceof MultiblockBedBlock) {
                    serverPlayer.setRespawnPosition(serverPlayer.level().dimension(), sleepingPos, serverPlayer.getYRot(), true, true);
                }
            }
        });

        LOGGER.info("Cluttered loaded {} blocks.", ModBlocks.BLOCKS.size());
    }
}