package de.nightmxre.glutland;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

/** Adds TaCZ guns and ammo to chests, when TaCZ is installed. */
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
        if (random.nextFloat() < 0.35f) {
            tacz(loot, "tacz:ammo", "AmmoId", AMMO[random.nextInt(AMMO.length)], 8 + random.nextInt(25));
        }
        if (random.nextFloat() < 0.05f) {
            tacz(loot, "tacz:modern_kinetic_gun", "GunId", GUNS[random.nextInt(GUNS.length)], 1);
        }
        return loot;
    }

    private static void tacz(ObjectArrayList<ItemStack> loot, String itemId, String key, String value, int count) {
        ResourceLocation id = new ResourceLocation(itemId);
        if (!ForgeRegistries.ITEMS.containsKey(id)) return;
        Item item = ForgeRegistries.ITEMS.getValue(id);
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
