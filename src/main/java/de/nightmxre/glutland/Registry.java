package de.nightmxre.glutland;

import com.mojang.serialization.Codec;
import de.nightmxre.glutland.block.ScrapBenchBlock;
import de.nightmxre.glutland.entity.Husk;
import de.nightmxre.glutland.entity.RustTick;
import de.nightmxre.glutland.entity.SlagBrute;
import de.nightmxre.glutland.item.FrameArmorItem;
import de.nightmxre.glutland.item.FusionCellItem;
import de.nightmxre.glutland.item.GeigerItem;
import de.nightmxre.glutland.item.MedItem;
import de.nightmxre.glutland.loot.AddLootModifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class Registry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Glutland.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Glutland.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Glutland.ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Glutland.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Glutland.ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Glutland.ID);

    private static final List<RegistryObject<Item>> TAB_ITEMS = new ArrayList<>();

    public static final RegistryObject<Block> TOXIC_BARREL = BLOCKS.register("giftfass", () -> new Block(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(2.0f, 4.0f)
                    .sound(SoundType.METAL).lightLevel(s -> 7)));
    public static final RegistryObject<Block> SCRAP_BENCH = BLOCKS.register("zerlegebank", () -> new ScrapBenchBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.METAL)));

    public static final RegistryObject<MobEffect> RAD_SHIELD = EFFECTS.register("strahlenschutz",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE0A030) {});

    public static final RegistryObject<EntityType<Husk>> HUSK = entity("duerrling",
            EntityType.Builder.<Husk>of(Husk::new, MobCategory.MONSTER).sized(0.6f, 1.9f));
    public static final RegistryObject<EntityType<Husk>> GLOW_HUSK = entity("glutduerrling",
            EntityType.Builder.<Husk>of(Husk::new, MobCategory.MONSTER).sized(0.6f, 1.9f));
    public static final RegistryObject<EntityType<RustTick>> TICK = entity("rostzecke",
            EntityType.Builder.<RustTick>of(RustTick::new, MobCategory.MONSTER).sized(0.9f, 0.5f));
    public static final RegistryObject<EntityType<SlagBrute>> BRUTE = entity("schlacker",
            EntityType.Builder.<SlagBrute>of(SlagBrute::new, MobCategory.MONSTER).sized(1.5f, 2.7f));

    public static final RegistryObject<Item> SCRAP = simple("altmetall");
    public static final RegistryObject<Item> CIRCUIT = simple("schaltkreis");
    public static final RegistryObject<Item> CHEMICAL = simple("chemikalie");
    public static final RegistryObject<Item> CAN = simple("blechdose");
    public static final RegistryObject<Item> RADIO = simple("kaputtes_radio");
    public static final RegistryObject<Item> CANISTER = simple("kanister");
    public static final RegistryObject<Item> PLATE = simple("rahmenplatte");

    public static final RegistryObject<Item> PURGE_BAG = item("reinigungsbeutel",
            () -> new MedItem(new Item.Properties().stacksTo(16), MedItem.Kind.PURGE));
    public static final RegistryObject<Item> IODINE = item("jodtablette",
            () -> new MedItem(new Item.Properties().stacksTo(16), MedItem.Kind.SHIELD));
    public static final RegistryObject<Item> SYRINGE = item("heilspritze",
            () -> new MedItem(new Item.Properties().stacksTo(16), MedItem.Kind.HEAL));
    public static final RegistryObject<Item> GEIGER = item("geigerzaehler",
            () -> new GeigerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CELL = item("kernzelle",
            () -> new FusionCellItem(new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> FRAME_HELMET = armor("rahmen_helm", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> FRAME_CHEST = armor("rahmen_brust", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> FRAME_LEGS = armor("rahmen_beine", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> FRAME_BOOTS = armor("rahmen_stiefel", ArmorItem.Type.BOOTS);

    static {
        item("giftfass", () -> new BlockItem(TOXIC_BARREL.get(), new Item.Properties()));
        item("zerlegebank", () -> new BlockItem(SCRAP_BENCH.get(), new Item.Properties()));
        egg("duerrling_spawn_egg", HUSK, 0x6B5A45, 0xC9A06A);
        egg("glutduerrling_spawn_egg", GLOW_HUSK, 0x3F5A2A, 0xB6FF4A);
        egg("rostzecke_spawn_egg", TICK, 0x7A3E1D, 0x2B1A12);
        egg("schlacker_spawn_egg", BRUTE, 0x3A3632, 0xFF6A1F);
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("glutland", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.glutland"))
            .icon(() -> new ItemStack(FRAME_HELMET.get()))
            .displayItems((params, out) -> TAB_ITEMS.forEach(i -> out.accept(i.get())))
            .build());

    static {
        LOOT.register("add_loot", () -> AddLootModifier.CODEC);
    }

    private static <T extends Mob> RegistryObject<EntityType<T>> entity(String name, EntityType.Builder<T> builder) {
        return ENTITIES.register(name, () -> builder.clientTrackingRange(8).build(Glutland.ID + ":" + name));
    }

    private static RegistryObject<Item> item(String name, Supplier<Item> supplier) {
        RegistryObject<Item> object = ITEMS.register(name, supplier);
        TAB_ITEMS.add(object);
        return object;
    }

    private static RegistryObject<Item> simple(String name) {
        return item(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> armor(String name, ArmorItem.Type type) {
        return item(name, () -> new FrameArmorItem(type, new Item.Properties().fireResistant()));
    }

    private static <T extends Mob> void egg(String name, RegistryObject<EntityType<T>> type, int base, int spots) {
        item(name, () -> new ForgeSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        TABS.register(bus);
        LOOT.register(bus);
    }
}
