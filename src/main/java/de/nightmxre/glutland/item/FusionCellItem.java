package de.nightmxre.glutland.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FusionCellItem extends Item {
    public FusionCellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack cell = player.getItemInHand(hand);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof FrameArmorItem) || FrameArmorItem.charge(chest) > FrameArmorItem.capacity() / 2) {
            return InteractionResultHolder.fail(cell);
        }
        if (!level.isClientSide) {
            FrameArmorItem.setCharge(chest, FrameArmorItem.capacity());
            level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1f, 0.8f);
        }
        if (!player.getAbilities().instabuild) cell.shrink(1);
        return InteractionResultHolder.sidedSuccess(cell, level.isClientSide);
    }
}
