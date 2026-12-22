package de.nightmxre.glutland.item;

import de.nightmxre.glutland.Radiation;
import de.nightmxre.glutland.Registry;
import de.nightmxre.glutland.net.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MedItem extends Item {
    public enum Kind { PURGE, SHIELD, HEAL }

    private final Kind kind;

    public MedItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind == Kind.PURGE && player instanceof ServerPlayer && Radiation.get(player) <= 0) {
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer server) {
            switch (kind) {
                case PURGE -> {
                    Radiation.set(player, Radiation.get(player) - 300f);
                    Radiation.applyHealthPenalty(player);
                    Network.sync(server);
                }
                case SHIELD -> player.addEffect(new MobEffectInstance(Registry.RAD_SHIELD.get(), 20 * 240));
                case HEAL -> player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.8f, 1.5f);
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
