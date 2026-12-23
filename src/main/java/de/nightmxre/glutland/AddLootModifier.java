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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/** Shares the items of the installed Fallout mods between their containers. */
public class AddLootModifier extends LootModifier {
    public static final Codec<AddLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, AddLootModifier::new));

    private static final String MARS = "marsfalloutmobs:";
    private static final String ARMOR = "fallout_inspired_power_armor:";

    private static final String[] AMMO = {"marsfallout:38_round", "marsfallout:45_round",
            "marsfallout:308_round", "marsfallout:12_gauge_shell"};
    private static final String[] PIPE_GUNS = {"marsfallout:pipe_pistol", "marsfallout:pipe_revolver",
            "marsfallout:pipe_rifle", "marsfallout:pipe_bolt_action_pistol", "marsfallout:pipe_bolt_action_rifle"};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

    // With the Fallout gunpack its 10mm pistol replaces the expansion's, so there is only one of each.
    private static final String[] PACK_GUNS = {"fallout:10mm_pistol", "fallout:assault_rifle",
            "marsfallout:double_barrel_shotgun"};
    private static final String[] PLAIN_GUNS = {"marsfallout:n99_10mm_pistol", "marsfallout:double_barrel_shotgun"};
    private static final String[] PACK_AMMO = {"fallout:10mm", "tacz:556x45"};
    private static final String[] PLAIN_AMMO = {"marsfallout:10mm_round"};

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
        boolean pack = ModList.get().isLoaded("tacz_fallout");

        // The expansion's own chests already hold its guns and supplies.
        if (!mars) {
            if (random.nextFloat() < 0.30f) {
                String ammo = random.nextFloat() < 0.4f
                        ? pick(random, pack ? PACK_AMMO : PLAIN_AMMO) : pick(random, AMMO);
                ammo(loot, ammo, 6 + random.nextInt(19));
            }
            float gun = random.nextFloat();
            if (gun < 0.015f) {
                gun(loot, pick(random, pack ? PACK_GUNS : PLAIN_GUNS));
            } else if (gun < 0.06f) {
                gun(loot, pick(random, PIPE_GUNS));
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
            if (random.nextFloat() < 0.08f) {
                if (pack) {
                    gun(loot, random.nextBoolean() ? "fallout:laser_pistol" : "fallout:laser_rifle");
                    ammo(loot, "fallout:fusion_cell", 12 + random.nextInt(13));
                } else {
                    add(loot, ARMOR + "laser_rifle", 1);
                }
            }
        } else if (path.equals("chests/enclavelootable")) {
            armor(loot, random, 0.20f, "xo_1_");
            if (random.nextFloat() < 0.08f) add(loot, ARMOR + "plasma_rifle", 1);
            if (pack && random.nextFloat() < 0.04f) {
                gun(loot, "fallout:gauss_rifle");
                ammo(loot, "fallout:2mm_ec", 4 + random.nextInt(6));
            }
        } else if (path.startsWith("chests/militarytier_") || path.equals("chests/vault/armory")) {
            armor(loot, random, 0.07f, "t_45_", "t_5_1_");
            if (random.nextFloat() < 0.10f) add(loot, ARMOR + "fusion_core", 1);
            if (pack && random.nextFloat() < 0.10f) ammo(loot, "fallout:fusion_cell", 6 + random.nextInt(11));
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

    private static void ammo(ObjectArrayList<ItemStack> loot, String ammoId, int count) {
        ItemStack stack = add(loot, "tacz:ammo", count);
        if (!stack.isEmpty()) stack.getOrCreateTag().putString("AmmoId", ammoId);
    }

    private static void gun(ObjectArrayList<ItemStack> loot, String gunId) {
        ItemStack stack = add(loot, "tacz:modern_kinetic_gun", 1);
        if (stack.isEmpty()) return;
        stack.getOrCreateTag().putString("GunId", gunId);
        stack.getOrCreateTag().putString("GunFireMode", gunId.endsWith("assault_rifle") ? "AUTO" : "SEMI");
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
