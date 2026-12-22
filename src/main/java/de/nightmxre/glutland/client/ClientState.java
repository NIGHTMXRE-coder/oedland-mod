package de.nightmxre.glutland.client;

import de.nightmxre.glutland.net.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;

public final class ClientState {
    public static float rads;
    public static float rate;
    public static int focus = 100;

    public static void update(Network.State state) {
        rads = state.rads();
        rate = state.rate();
        focus = state.focus();
    }

    public static void aimAt(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        Entity target = mc.level.getEntity(entityId);
        if (target != null) mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
    }
}
