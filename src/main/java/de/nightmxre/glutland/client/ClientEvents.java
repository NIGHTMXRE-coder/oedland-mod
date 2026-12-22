package de.nightmxre.glutland.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.nightmxre.glutland.Glutland;
import de.nightmxre.glutland.Registry;
import de.nightmxre.glutland.item.FrameArmorItem;
import de.nightmxre.glutland.net.Network;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    private static final KeyMapping FOCUS = new KeyMapping("key.glutland.focus", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.glutland");

    @Mod.EventBusSubscriber(modid = Glutland.ID, value = Dist.CLIENT)
    public static final class Game {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;
            while (FOCUS.consumeClick()) Network.sendUseFocus();
        }
    }

    @Mod.EventBusSubscriber(modid = Glutland.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(FOCUS);
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(HuskRenderer.LAYER, HuskModel::create);
            event.registerLayerDefinition(TickRenderer.LAYER, TickModel::create);
            event.registerLayerDefinition(BruteRenderer.LAYER, BruteModel::create);
            for (EquipmentSlot slot : FrameArmorModel.SLOTS) {
                event.registerLayerDefinition(FrameArmorModel.layer(slot), () -> FrameArmorModel.create(slot));
            }
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(Registry.HUSK.get(), context -> new HuskRenderer(context, "duerrling"));
            event.registerEntityRenderer(Registry.GLOW_HUSK.get(), context -> new HuskRenderer(context, "glutduerrling"));
            event.registerEntityRenderer(Registry.TICK.get(), TickRenderer::new);
            event.registerEntityRenderer(Registry.BRUTE.get(), BruteRenderer::new);
        }

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hud", (gui, graphics, partialTick, width, height) -> drawHud(graphics, height));
        }
    }

    private static void drawHud(GuiGraphics graphics, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) return;
        int y = height - 20;
        boolean geiger = player.getMainHandItem().is(Registry.GEIGER.get()) || player.getOffhandItem().is(Registry.GEIGER.get());
        if (ClientState.rads > 0 || geiger) {
            bar(graphics, y, "hud.glutland.rads", ClientState.rads / 1000f, 0xFF9CE23A,
                    String.valueOf((int) ClientState.rads));
            y -= 14;
        }
        if (geiger) {
            graphics.drawString(mc.font, String.format("+%.1f/s", ClientState.rate), 8, y, 0xFF9CE23A);
            y -= 14;
        }
        if (FrameArmorItem.isFullSet(player)) {
            int charge = FrameArmorItem.charge(player.getItemBySlot(EquipmentSlot.CHEST));
            bar(graphics, y, "hud.glutland.core", (float) charge / FrameArmorItem.capacity(), 0xFF4FD8FF,
                    String.format("%d:%02d", charge / 60, charge % 60));
            y -= 14;
        }
        if (ClientState.focus < 100) {
            bar(graphics, y, "hud.glutland.focus", ClientState.focus / 100f, 0xFFFFB238, String.valueOf(ClientState.focus));
        }
    }

    private static void bar(GuiGraphics graphics, int y, String label, float fraction, int color, String value) {
        Minecraft mc = Minecraft.getInstance();
        graphics.drawString(mc.font, Component.translatable(label), 8, y, color);
        int x = 52;
        graphics.fill(x - 1, y, x + 81, y + 8, 0xA0000000);
        graphics.fill(x, y + 1, x + Math.round(80 * Math.max(0f, Math.min(1f, fraction))), y + 7, color);
        graphics.drawString(mc.font, value, x + 86, y, 0xFFE8E0D0);
    }
}
