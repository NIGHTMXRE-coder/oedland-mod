package de.nightmxre.glutland.block;

import de.nightmxre.glutland.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class ScrapBenchBlock extends Block {
    public ScrapBenchBlock(Properties properties) {
        super(properties);
    }

    private static List<ItemStack> salvage(Item item) {
        Item scrap = Registry.SCRAP.get();
        Item circuit = Registry.CIRCUIT.get();
        Item chemical = Registry.CHEMICAL.get();
        if (item == Registry.CAN.get()) return List.of(new ItemStack(scrap, 1));
        if (item == Registry.RADIO.get()) return List.of(new ItemStack(circuit, 2), new ItemStack(scrap, 1));
        if (item == Registry.CANISTER.get()) return List.of(new ItemStack(chemical, 2), new ItemStack(scrap, 1));
        if (item == Items.IRON_INGOT || item == Items.BUCKET || item == Items.SHEARS) return List.of(new ItemStack(scrap, 2));
        if (item == Items.IRON_BARS || item == Items.CHAIN) return List.of(new ItemStack(scrap, 1));
        if (item == Items.COMPASS || item == Items.CLOCK || item == Items.REPEATER || item == Items.COMPARATOR) {
            return List.of(new ItemStack(circuit, 2));
        }
        if (item == Items.REDSTONE) return List.of(new ItemStack(circuit, 1));
        if (item == Items.GUNPOWDER || item == Items.GLOWSTONE_DUST || item == Items.SPIDER_EYE) {
            return List.of(new ItemStack(chemical, 1));
        }
        return List.of();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        List<ItemStack> result = salvage(held.getItem());
        if (result.isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            int count = player.isShiftKeyDown() ? held.getCount() : 1;
            for (ItemStack part : result) {
                int total = part.getCount() * count;
                while (total > 0) {
                    int size = Math.min(total, part.getMaxStackSize());
                    ItemStack out = new ItemStack(part.getItem(), size);
                    if (!player.getInventory().add(out)) player.drop(out, false);
                    total -= size;
                }
            }
            held.shrink(count);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
