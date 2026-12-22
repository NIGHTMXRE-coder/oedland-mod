package de.nightmxre.glutland.item;

import de.nightmxre.glutland.Config;
import de.nightmxre.glutland.Registry;
import de.nightmxre.glutland.client.FrameArmorClient;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class FrameArmorItem extends ArmorItem {
    private static final ArmorMaterial MATERIAL = new ArmorMaterial() {
        public int getDurabilityForType(Type type) { return 1400; }
        public int getDefenseForType(Type type) {
            return switch (type) {
                case HELMET -> 4;
                case CHESTPLATE -> 9;
                case LEGGINGS -> 7;
                case BOOTS -> 4;
            };
        }
        public int getEnchantmentValue() { return 8; }
        public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        public Ingredient getRepairIngredient() { return Ingredient.of(Registry.PLATE.get()); }
        public String getName() { return "glutland:frame"; }
        public float getToughness() { return 4f; }
        public float getKnockbackResistance() { return 0.2f; }
    };

    public FrameArmorItem(Type type, Properties properties) {
        super(MATERIAL, type, properties);
    }

    public static int capacity() {
        return Config.CELL_MINUTES.get() * 60;
    }

    /** Remaining charge in seconds, stored on the chestplate. */
    public static int charge(ItemStack chest) {
        return chest.hasTag() ? chest.getTag().getInt("Charge") : 0;
    }

    public static void setCharge(ItemStack chest, int seconds) {
        chest.getOrCreateTag().putInt("Charge", Math.max(0, seconds));
    }

    public static boolean isFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof FrameArmorItem
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof FrameArmorItem
                && player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof FrameArmorItem
                && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof FrameArmorItem;
    }

    public static boolean isPowered(Player player) {
        return isFullSet(player) && charge(player.getItemBySlot(EquipmentSlot.CHEST)) > 0;
    }

    public static void tick(Player player) {
        if (player.tickCount % 20 != 0 || !isFullSet(player)) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        int charge = charge(chest);
        if (charge > 0) {
            if (!player.isCreative()) setCharge(chest, charge - 1);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false, false));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, true, false, false));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getType() == Type.CHESTPLATE || super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (getType() != Type.CHESTPLATE) return super.getBarWidth(stack);
        return Math.min(13, Math.round(13f * charge(stack) / capacity()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getType() == Type.CHESTPLATE ? 0x4FD8FF : super.getBarColor(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "glutland:textures/models/armor/frame.png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new FrameArmorClient());
    }
}
