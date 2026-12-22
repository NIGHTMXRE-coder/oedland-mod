package de.nightmxre.glutland.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.EnumMap;
import java.util.Map;

public class FrameArmorClient implements IClientItemExtensions {
    private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> models = new EnumMap<>(EquipmentSlot.class);

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        return models.computeIfAbsent(slot, s -> new HumanoidModel<>(
                Minecraft.getInstance().getEntityModels().bakeLayer(FrameArmorModel.layer(s))));
    }
}
