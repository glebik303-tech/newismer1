package dev.titanrift;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/** Every registry entry of the mod in one place: blocks, items, tiers, armor, mobs, features, creative tab. */
public final class ModRegistry {
    private static final String ID = TitanRiftMod.MODID;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    /** The Titan Rift dimension (data/titanrift/dimension/titan_rift.json). */
    public static final ResourceKey<Level> TITAN_RIFT_LEVEL = ResourceKey.create(Registries.DIMENSION, TitanRiftMod.id("titan_rift"));

    // ------------------------------------------------------------------ blocks
    /** Nether ore. Always drops 9 titanium shards. */
    public static final DeferredBlock<Block> TITANIUM_ORE = BLOCKS.registerSimpleBlock("titanium_ore",
            BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_GOLD_ORE).strength(3.5f, 4.0f).requiresCorrectToolForDrops());
    /** "Block of Titan": 9 shards. Portal frame material. */
    public static final DeferredBlock<Block> TITAN_BLOCK = BLOCKS.registerSimpleBlock("titan_block",
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(6.0f, 8.0f));
    public static final DeferredBlock<Block> RIFT_BRICKS = BLOCKS.registerSimpleBlock("rift_bricks",
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).mapColor(MapColor.COLOR_PURPLE).strength(3.0f, 9.0f));
    public static final DeferredBlock<Block> RIFT_CRYSTAL_ORE = BLOCKS.registerSimpleBlock("rift_crystal_ore",
            BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE).strength(4.0f, 5.0f));
    public static final DeferredBlock<RiftBlocks.LaunchPadBlock> RIFT_LAUNCH_PAD = BLOCKS.registerBlock("rift_launch_pad",
            RiftBlocks.LaunchPadBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(2.0f, 6.0f));
    public static final DeferredBlock<RiftBlocks.RiftPortalBlock> RIFT_PORTAL = BLOCKS.registerBlock("rift_portal",
            RiftBlocks.RiftPortalBlock::new, BlockBehaviour.Properties.of().noCollission().strength(-1.0f)
                    .sound(SoundType.GLASS).lightLevel(s -> 11).pushReaction(PushReaction.BLOCK));

    // ------------------------------------------------------------------- items
    public static final DeferredItem<Item> TITANIUM_SHARD = ITEMS.registerSimpleItem("titanium_shard");
    public static final DeferredItem<Item> RIFT_CRYSTAL = ITEMS.registerSimpleItem("rift_crystal");

    public static final DeferredItem<BlockItem> TITANIUM_ORE_ITEM = ITEMS.registerSimpleBlockItem("titanium_ore", TITANIUM_ORE);
    public static final DeferredItem<BlockItem> TITAN_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("titan_block", TITAN_BLOCK);
    public static final DeferredItem<BlockItem> RIFT_BRICKS_ITEM = ITEMS.registerSimpleBlockItem("rift_bricks", RIFT_BRICKS);
    public static final DeferredItem<BlockItem> RIFT_CRYSTAL_ORE_ITEM = ITEMS.registerSimpleBlockItem("rift_crystal_ore", RIFT_CRYSTAL_ORE);
    public static final DeferredItem<BlockItem> RIFT_LAUNCH_PAD_ITEM = ITEMS.registerSimpleBlockItem("rift_launch_pad", RIFT_LAUNCH_PAD);

    // ------------------------------------------------------------ weapons/armor
    public static final Tier TITAN_TIER = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1800, 8.0f, 3.0f, 16,
            () -> Ingredient.of(TITANIUM_SHARD.get()));
    public static final Tier RIFT_TIER = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2800, 9.0f, 5.0f, 22,
            () -> Ingredient.of(RIFT_CRYSTAL.get()));

    public static final DeferredItem<SwordItem> TITAN_SWORD = ITEMS.register("titan_sword", () -> new SwordItem(TITAN_TIER,
            new Item.Properties().attributes(SwordItem.createAttributes(TITAN_TIER, 3, -2.4f))));
    public static final DeferredItem<RiftItems.RiftBladeItem> RIFT_BLADE = ITEMS.register("rift_blade", () -> new RiftItems.RiftBladeItem(RIFT_TIER,
            new Item.Properties().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(RIFT_TIER, 3, -2.2f))));

    /** Layers: assets/titanrift/textures/models/armor/rift_layer_1.png and rift_layer_2.png */
    public static final Holder<ArmorMaterial> RIFT_ARMOR = ARMOR_MATERIALS.register("rift", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                m.put(ArmorItem.Type.BOOTS, 3);
                m.put(ArmorItem.Type.LEGGINGS, 6);
                m.put(ArmorItem.Type.CHESTPLATE, 8);
                m.put(ArmorItem.Type.HELMET, 3);
                m.put(ArmorItem.Type.BODY, 11);
            }),
            22, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(RIFT_CRYSTAL.get()),
            List.of(new ArmorMaterial.Layer(TitanRiftMod.id("rift"))), 2.0f, 0.1f));

    public static final DeferredItem<ArmorItem> RIFT_HELMET = armor("rift_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> RIFT_CHESTPLATE = armor("rift_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> RIFT_LEGGINGS = armor("rift_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> RIFT_BOOTS = armor("rift_boots", ArmorItem.Type.BOOTS);

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new RiftItems.RiftArmorItem(RIFT_ARMOR, type,
                new Item.Properties().durability(type.getDurability(40)).rarity(Rarity.RARE)));
    }

    // -------------------------------------------------------------------- mobs
    public static final DeferredHolder<EntityType<?>, EntityType<RiftMobs.RiftStalker>> RIFT_STALKER = ENTITIES.register("rift_stalker",
            () -> EntityType.Builder.of(RiftMobs.RiftStalker::new, MobCategory.MONSTER).sized(0.6f, 1.95f).clientTrackingRange(8).build("rift_stalker"));
    public static final DeferredHolder<EntityType<?>, EntityType<RiftMobs.CrystalGolem>> CRYSTAL_GOLEM = ENTITIES.register("crystal_golem",
            () -> EntityType.Builder.of(RiftMobs.CrystalGolem::new, MobCategory.MONSTER).sized(1.3f, 3.2f).clientTrackingRange(10).build("crystal_golem"));
    public static final DeferredHolder<EntityType<?>, EntityType<RiftMobs.VoidWisp>> VOID_WISP = ENTITIES.register("void_wisp",
            () -> EntityType.Builder.of(RiftMobs.VoidWisp::new, MobCategory.MONSTER).sized(0.9f, 0.9f).clientTrackingRange(8).build("void_wisp"));


    // ---------------------------------------------------------------- worldgen
    public static final DeferredHolder<Feature<?>, RiftDungeonFeature> RIFT_DUNGEON =
            FEATURES.register("rift_dungeon", () -> new RiftDungeonFeature(NoneFeatureConfiguration.CODEC));

    // ------------------------------------------------------------ creative tab
    public static final Supplier<CreativeModeTab> MAIN_TAB = TABS.register("titan_rift", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.titanrift"))
            .icon(() -> new ItemStack(TITAN_BLOCK_ITEM.get()))
            .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept(e.get())))
            .build());

    private ModRegistry() {}
}
