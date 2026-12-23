package de.nightmxre.glutland;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Shares the items of the installed Fallout mods between their containers. */
public class AddLootModifier extends LootModifier {
    public static final Codec<AddLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, AddLootModifier::new));

    private static final String MARS = "marsfalloutmobs:";
    private static final String ARMOR = "fallout_inspired_power_armor:";

    private static final String[] AMMO = {"10mm_round", "38_round", "45_round", "308_round", "12_gauge_shell"};
    private static final String[] PIPE_GUNS = {"pipe_pistol", "pipe_revolver", "pipe_rifle",
            "pipe_bolt_action_pistol", "pipe_bolt_action_rifle"};
    private static final String[] GOOD_GUNS = {"n99_10mm_pistol", "double_barrel_shotgun"};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

    public AddLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        ResourceLocation table = context.getQueriedLootTableId();
        String path = table.getPath();
        if (!path.startsWith("chests/")) return loot;
        RandomSource random = context.getRandom();
        boolean mars = table.getNamespace().equals("marsfalloutmobs");

        // The expansion's own chests already hold its guns and supplies.
        if (!mars) {
            if (random.nextFloat() < 0.30f) {
                tacz(loot, "tacz:ammo", "AmmoId", pick(random, AMMO), 6 + random.nextInt(19));
            }
            float gun = random.nextFloat();
            if (gun < 0.015f) {
                tacz(loot, "tacz:modern_kinetic_gun", "GunId", pick(random, GOOD_GUNS), 1);
            } else if (gun < 0.06f) {
                tacz(loot, "tacz:modern_kinetic_gun", "GunId", pick(random, PIPE_GUNS), 1);
            }
        }

        if (table.getNamespace().equals("fallout_wastelands_")) {
            if (random.nextFloat() < 0.35f) add(loot, MARS + "bottlecap", 2 + random.nextInt(8));
            if (random.nextFloat() < 0.12f) add(loot, MARS + "stimpak", 1);
            if (random.nextFloat() < 0.08f) add(loot, MARS + "radaway", 1);
            if (random.nextFloat() < 0.06f) add(loot, MARS + "rad_x", 1);
            if (random.nextFloat() < 0.15f) add(loot, MARS + "nuka_cola", 1 + random.nextInt(2));
        }

        if (path.equals("chests/bo_stier_1")) {
            armor(loot, random, 0.20f, "t_45_", "t_60_");
            if (random.nextFloat() < 0.08f) add(loot, ARMOR + "laser_rifle", 1);
        } else if (path.equals("chests/enclavelootable")) {
            armor(loot, random, 0.20f, "xo_1_");
            if (random.nextFloat() < 0.08f) add(loot, ARMOR + "plasma_rifle", 1);
        } else if (path.startsWith("chests/militarytier_") || path.equals("chests/vault/armory")) {
            armor(loot, random, 0.07f, "t_45_", "t_5_1_");
            if (random.nextFloat() < 0.10f) add(loot, ARMOR + "fusion_core", 1);
        }
        return loot;
    }

    private static void armor(ObjectArrayList<ItemStack> loot, RandomSource random, float chance, String... models) {
        if (random.nextFloat() < chance) add(loot, ARMOR + pick(random, models) + pick(random, PIECES), 1);
    }

    private static String pick(RandomSource random, String[] values) {
        return values[random.nextInt(values.length)];
    }

    /** Returns the added stack, or an empty one if the item does not exist. */
    private static ItemStack add(ObjectArrayList<ItemStack> loot, String itemId, int count) {
        ResourceLocation id = new ResourceLocation(itemId);
        if (!ForgeRegistries.ITEMS.containsKey(id)) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(ForgeRegistries.ITEMS.getValue(id), count);
        loot.add(stack);
        return stack;
    }

    private static void tacz(ObjectArrayList<ItemStack> loot, String itemId, String key, String name, int count) {
        ItemStack stack = add(loot, itemId, count);
        if (stack.isEmpty()) return;
        stack.getOrCreateTag().putString(key, "marsfallout:" + name);
        if (key.equals("GunId")) stack.getOrCreateTag().putString("GunFireMode", "SEMI");
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
