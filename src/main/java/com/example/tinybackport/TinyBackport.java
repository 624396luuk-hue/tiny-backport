package com.example.tinybackport;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class TinyBackport implements ModInitializer {
    public static final String MOD_ID = "tinybackport";
    public static final String AGE_LOCK_TAG = "tinybackport.age_locked";
    public static Block GOLDEN_DANDELION;

    @Override
    public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, "golden_dandelion");
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

        GOLDEN_DANDELION = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new FlowerBlock(MobEffects.SATURATION, 0.35F,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).setId(blockKey)));
        Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new GoldenDandelionItem(GOLDEN_DANDELION, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS)
                .register(entries -> entries.accept(item));
    }
}
