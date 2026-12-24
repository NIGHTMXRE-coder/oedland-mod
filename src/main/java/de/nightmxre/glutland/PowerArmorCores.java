package de.nightmxre.glutland;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Makes power armor run reliably on a fusion core.
 * <ul>
 * <li>The armor mod remembers that a core is plugged in, but only forgets it when that core is thrown
 * away. After leaving the suit, using a core up or dying, no other core would ever power it.</li>
 * <li>Fallout Wastelands has a second item called Fusion Core. In the suit it is turned into the right one.</li>
 * <li>Pieces put on by hand count like a suit entered through its frame, if there is a core.</li>
 * </ul>
 * Without a core the armor stays as heavy as before.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class PowerArmorCores {
    private static final String ARMOR = "fallout_inspired_power_armor";
    private static final String OTHER_CORE = "fallout_wastelands_:fusion_core";
    /** The armor mod refuses cores that are more worn than this. */
    private static final int MOST_WEAR = 97;
    private static final String STATE = "glutland_suit";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean bound;
    private static boolean unavailable;
    private static Capability<Object> variables;
    private static Field inArmorField;
    private static Field powerField;
    private static Field assignedField;
    private static Method sync;

    private PowerArmorCores() {
    }

    /** The armor mod is not available at build time, so its player data is reached by name. */
    @SuppressWarnings("unchecked")
    private static boolean bind() {
        if (bound || unavailable) return bound;
        try {
            String holder = "net.mcreator.powerarmors.network.FalloutInspiredPowerArmorModVariables";
            variables = (Capability<Object>) Class.forName(holder).getField("PLAYER_VARIABLES_CAPABILITY").get(null);
            Class<?> data = Class.forName(holder + "$PlayerVariables");
            inArmorField = data.getField("InArmor");
            powerField = data.getField("Power");
            assignedField = data.getField("FusionCoreAssigned");
            sync = data.getMethod("syncPlayerVariables", Entity.class);
            bound = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            unavailable = true;
            LOGGER.error("Power armor support is off, this version of the armor mod works differently", e);
        }
        return bound;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0 || !player.isAlive()) return;
        if (!ModList.get().isLoaded(ARMOR) || !bind()) return;
        try {
            Object data = player.getCapability(variables, null).orElse(null);
            if (data != null) update(player, data);
        } catch (ReflectiveOperationException e) {
            unavailable = true;
            bound = false;
            LOGGER.error("Power armor support is off", e);
        }
    }

    private static void update(ServerPlayer player, Object data) throws ReflectiveOperationException {
        boolean inArmor = inArmorField.getBoolean(data);
        boolean byHand = !inArmor && wornByHand(player);
        if (!inArmor && !byHand) {
            player.getPersistentData().remove(STATE);
            return;
        }

        Item core = item(ARMOR + ":fusion_core");
        if (core == null) return;
        boolean inUse = false;
        boolean usable = false;
        Inventory inventory = player.getInventory();
        for (int i = 0; i <= inventory.getContainerSize(); i++) {
            // The last round looks at the item held by the mouse in an open inventory.
            ItemStack stack = i < inventory.getContainerSize()
                    ? inventory.getItem(i) : player.containerMenu.getCarried();
            if (!stack.is(core) || stack.getDamageValue() > MOST_WEAR) continue;
            usable = true;
            CompoundTag tag = stack.getTag();
            if (tag == null) continue;
            if (tag.getBoolean("CoreInUse")) inUse = true;
            // Set when a core ran dry; it has been recharged since.
            if (tag.getBoolean("Unusable")) tag.putBoolean("Unusable", false);
        }
        if (!usable) usable = convertOtherCore(player, core);

        boolean changed = false;
        if (byHand && usable) {
            inArmorField.setBoolean(data, true);
            inArmor = true;
            changed = true;
        }
        if (inArmor && !inUse) {
            // Forget the core that is no longer there, so the armor mod takes the next one.
            if (assignedField.getBoolean(data)) {
                assignedField.setBoolean(data, false);
                changed = true;
            }
            if (!usable && powerField.getDouble(data) != 0) {
                powerField.setDouble(data, 0);
                changed = true;
            }
        }
        if (changed) sync.invoke(data, player);

        double power = powerField.getDouble(data);
        if (inArmor && power > 0) {
            announce(player, 1, Component.translatable("glutland.power_armor.online", Math.round(power)));
        } else if (!usable) {
            announce(player, 2, Component.translatable("glutland.power_armor.offline"));
        }
    }

    private static void announce(ServerPlayer player, int state, Component message) {
        if (player.getPersistentData().getInt(STATE) == state) return;
        player.getPersistentData().putInt(STATE, state);
        player.displayClientMessage(message, true);
    }

    /** Power armor pieces worn without having entered a frame, held down by their own weight. */
    private static boolean wornByHand(ServerPlayer player) {
        ResourceLocation chest = ForgeRegistries.ITEMS.getKey(player.getItemBySlot(EquipmentSlot.CHEST).getItem());
        if (chest == null || !chest.getNamespace().equals(ARMOR) || !chest.getPath().endsWith("chestplate")
                || chest.getPath().startsWith("frame_armor")) {
            return false;
        }
        MobEffectInstance slowness = player.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (slowness == null || slowness.getAmplifier() < 4) return false;
        // Right after getting out, the pieces are still on the player for a moment.
        return !has(player, ARMOR + ":check_if_exited_marker") && !has(player, ARMOR + ":checker_if_exited");
    }

    private static boolean has(ServerPlayer player, String id) {
        MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(id));
        return effect != null && player.hasEffect(effect);
    }

    private static Item item(String id) {
        ResourceLocation key = new ResourceLocation(id);
        return ForgeRegistries.ITEMS.containsKey(key) ? ForgeRegistries.ITEMS.getValue(key) : null;
    }

    private static boolean convertOtherCore(ServerPlayer player, Item core) {
        Item other = item(OTHER_CORE);
        if (other == null) return false;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(other)) continue;
            ItemStack replacement = new ItemStack(core);
            float wear = stack.getMaxDamage() > 0 ? stack.getDamageValue() / (float) stack.getMaxDamage() : 0f;
            replacement.setDamageValue(Math.round(wear * replacement.getMaxDamage()));
            if (replacement.getDamageValue() > MOST_WEAR) continue;

            if (stack.getCount() == 1) {
                inventory.setItem(i, replacement);
            } else {
                stack.shrink(1);
                if (!inventory.add(replacement)) player.drop(replacement, false);
            }
            return true;
        }
        return false;
    }
}
