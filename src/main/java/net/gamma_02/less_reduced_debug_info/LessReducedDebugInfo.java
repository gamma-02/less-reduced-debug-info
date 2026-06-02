package net.gamma_02.less_reduced_debug_info;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class LessReducedDebugInfo implements ModInitializer {

    @Override
    public void onInitialize() {
        //register packets
        PayloadTypeRegistry.playC2S().register(NetworkingStuff.HelloPayload.TYPE, NetworkingStuff.HelloPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(NetworkingStuff.ConfigSyncPacket.TYPE, NetworkingStuff.ConfigSyncPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(NetworkingStuff.ReloadServerConfigPacket.TYPE, NetworkingStuff.ReloadServerConfigPacket.CODEC);


        //register the receiver for the hello packet
        ServerPlayNetworking.registerGlobalReceiver(
                NetworkingStuff.HelloPayload.TYPE,
                (payload, ctx) ->
                        ctx.server().execute(() -> NetworkingStuff.handleHelloPayload(ctx))
        );

        ServerLifecycleEvents.SERVER_STARTED.register((server) -> {
            Config.reloadConfig();
        });

        //handle the disconnection of a player (remove them from the list of clients with mod)
        ServerPlayConnectionEvents.DISCONNECT.register((disconnectListener, server) -> {
            NetworkingStuff.CLIENTS_WITH_MOD.remove(disconnectListener.player.getUUID());
        });
    }
}
