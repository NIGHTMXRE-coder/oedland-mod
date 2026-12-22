package de.nightmxre.glutland.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.nightmxre.glutland.Registry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Adds wasteland loot, and TaCZ guns and ammo when installed, to every chest. */
public class AddLootModifier extends LootModifier {
    public static final Codec<AddLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, AddLootModifier::new));

    private static final String[] AMMO = {"tacz:9mm", "tacz:45acp", "tacz:556x45", "tacz:762x39", "tacz:12g"};
    private static final String[] GUNS = {"tacz:glock_17", "tacz:m1911", "tacz:m870", "tacz:ak47"};

    public AddLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!context.getQueriedLootTableId().getPath().startsWith("chests/")) return loot;
        RandomSource random = context.getRandom();
        roll(loot, random, 0.55f, Registry.CAN.get(), 1, 4);
        roll(loot, random, 0.35f, Registry.SCRAP.get(), 2, 6);
        roll(loot, random, 0.20f, Registry.RADIO.get(), 1, 1);
        roll(loot, random, 0.20f, Registry.CANISTER.get(), 1, 2);
        roll(loot, random, 0.20f, Registry.SYRINGE.get(), 1, 2);
        roll(loot, random, 0.15f, Registry.PURGE_BAG.get(), 1, 2);
        roll(loot, random, 0.12f, Registry.IODINE.get(), 1, 3);
        roll(loot, random, 0.05f, Registry.CELL.get(), 1, 1);
        roll(loot, random, 0.04f, Registry.PLATE.get(), 1, 2);
        roll(loot, random, 0.03f, Registry.GEIGER.get(), 1, 1);
        if (random.nextFloat() < 0.40f) {
            tacz(loot, "tacz:ammo", "AmmoId", AMMO[random.nextInt(AMMO.length)], 8 + random.nextInt(25));
        }
        if (random.nextFloat() < 0.04f) {
            tacz(loot, "tacz:modern_kinetic_gun", "GunId", GUNS[random.nextInt(GUNS.length)], 1);
        }
        return loot;
    }

    private static void roll(ObjectArrayList<ItemStack> loot, RandomSource random, float chance, Item item, int min, int max) {
        if (random.nextFloat() < chance) loot.add(new ItemStack(item, min + random.nextInt(max - min + 1)));
    }

    private static void tacz(ObjectArrayList<ItemStack> loot, String itemId, String key, String value, int count) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
        if (item == null || !ForgeRegistries.ITEMS.containsKey(new ResourceLocation(itemId))) return;
        ItemStack stack = new ItemStack(item, count);
        stack.getOrCreateTag().putString(key, value);
        if (key.equals("GunId")) stack.getOrCreateTag().putString("GunFireMode", value.endsWith("ak47") ? "AUTO" : "SEMI");
        loot.add(stack);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
