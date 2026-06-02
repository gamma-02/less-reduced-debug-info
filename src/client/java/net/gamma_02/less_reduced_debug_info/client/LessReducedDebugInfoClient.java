package net.gamma_02.less_reduced_debug_info.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.gamma_02.less_reduced_debug_info.Config;
import net.gamma_02.less_reduced_debug_info.NetworkingStuff;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;

public class LessReducedDebugInfoClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        //reload at beginning of thing
        ClientLifecycleEvents.CLIENT_STARTED.register((t) -> {
            Config.reloadConfig();
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, thing) -> {
            dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("reloadLRDI").executes(context -> {

                if(!Minecraft.getInstance().isSingleplayer()) {
                    context.getSource().sendFeedback(Component.literal("Reloading Server Config!"));

                    ClientPlayNetworking.send(new NetworkingStuff.ReloadServerConfigPacket());

                    return 1;
                }

                context.getSource().sendFeedback(Component.literal("Reloading Less Reduced Debug Info config!"));
                Config.reloadConfig();

                return 1;
            }));
        });

        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> {
            ClientPlayNetworking.send(new NetworkingStuff.HelloPayload());
        });

        ClientPlayNetworking.registerGlobalReceiver(NetworkingStuff.ConfigSyncPacket.TYPE, ((payload, context) -> {
            context.client().execute(() -> NetworkingStuff.handleConfigSyncPayload(payload.config()));
        }));

    }


}
