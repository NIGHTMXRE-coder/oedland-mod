package de.nightmxre.glutland.net;

import de.nightmxre.glutland.Focus;
import de.nightmxre.glutland.Glutland;
import de.nightmxre.glutland.Radiation;
import de.nightmxre.glutland.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Glutland.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record State(float rads, float rate, int focus) {
        void write(FriendlyByteBuf buf) {
            buf.writeFloat(rads);
            buf.writeFloat(rate);
            buf.writeVarInt(focus);
        }
        static State read(FriendlyByteBuf buf) {
            return new State(buf.readFloat(), buf.readFloat(), buf.readVarInt());
        }
    }

    public record Aim(int entityId) {
        void write(FriendlyByteBuf buf) { buf.writeVarInt(entityId); }
        static Aim read(FriendlyByteBuf buf) { return new Aim(buf.readVarInt()); }
    }

    public record UseFocus() {
        void write(FriendlyByteBuf buf) { }
        static UseFocus read(FriendlyByteBuf buf) { return new UseFocus(); }
    }

    public static void register() {
        CHANNEL.registerMessage(0, State.class, State::write, State::read, Network::onState,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, Aim.class, Aim::write, Aim::read, Network::onAim,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, UseFocus.class, UseFocus::write, UseFocus::read, Network::onUseFocus,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sync(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new State(Radiation.get(player),
                player.getPersistentData().getFloat("GlutlandRate"), Focus.points(player)));
    }

    public static void sendAim(ServerPlayer player, int entityId) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Aim(entityId));
    }

    public static void sendUseFocus() {
        CHANNEL.sendToServer(new UseFocus());
    }

    private static void onState(State message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.update(message)));
        context.get().setPacketHandled(true);
    }

    private static void onAim(Aim message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.aimAt(message.entityId())));
        context.get().setPacketHandled(true);
    }

    private static void onUseFocus(UseFocus message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) Focus.activate(player);
        });
        context.get().setPacketHandled(true);
    }
}
