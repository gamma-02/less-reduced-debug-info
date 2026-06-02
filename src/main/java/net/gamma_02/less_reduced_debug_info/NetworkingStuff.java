package net.gamma_02.less_reduced_debug_info;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.SerializationUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.UUID;

public class NetworkingStuff {
    public static final ResourceLocation HELLO_PACKET = ResourceLocation.parse("less_reduced_debug_info:hello");
    public static final ResourceLocation CONFIG_SYNC_PACKET = ResourceLocation.parse("less_reduced_debug_info:sync_server_to_client");
    public static final ResourceLocation RELOAD_SERVER_CONFIG = ResourceLocation.parse("less_reduced_debug_info:reload_server_config");

    //ONLY USED ON THE SERVER
    //List of clients that have sent our "hello" packet,
    //so we know they've got our mod on them.
    public static ArrayList<UUID> CLIENTS_WITH_MOD = new ArrayList<>();


    //this method is called on the main thread whenever the server receives a packet with id "waterfixmod:hello"
    public static void handleHelloPayload(ServerPlayNetworking.Context helloContext) {
        CLIENTS_WITH_MOD.add(helloContext.player().getUUID());

        helloContext.server().execute(() -> helloContext.responseSender().sendPacket(new ConfigSyncPacket(Config.CONFIG)));
    }

    public static void handleConfigSyncPayload(Config.ConfigFile serverCfg){
        Config.CONFIG = serverCfg;
    }

    public record HelloPayload() implements CustomPacketPayload {

        public static CustomPacketPayload.Type<HelloPayload> TYPE = new CustomPacketPayload.Type<>(HELLO_PACKET);
        public static final StreamCodec<RegistryFriendlyByteBuf, HelloPayload> CODEC = StreamCodec.of(HelloPayload::write, HelloPayload::new);

        private static void write(RegistryFriendlyByteBuf registryFriendlyByteBuf, HelloPayload helloPayload) {}

        public HelloPayload(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
            this();
        }

        @Override
        public @NotNull Type<HelloPayload> type() {
            return TYPE;
        }

    }

    public record ConfigSyncPacket(Config.ConfigFile config) implements CustomPacketPayload {
        public static CustomPacketPayload.Type<ConfigSyncPacket> TYPE = new CustomPacketPayload.Type<>(CONFIG_SYNC_PACKET);
        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigSyncPacket> CODEC = StreamCodec.of(ConfigSyncPacket::write, ConfigSyncPacket::new);

        public ConfigSyncPacket(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
            this(SerializationUtils.<Config.ConfigFile>deserialize(registryFriendlyByteBuf.readByteArray()));
        }

        private static void write(RegistryFriendlyByteBuf registryFriendlyByteBuf, ConfigSyncPacket configSyncPacket) {
            registryFriendlyByteBuf.writeByteArray(SerializationUtils.serialize(Config.CONFIG));
        }

        @Override
        public @NotNull Type<ConfigSyncPacket> type() {
            return TYPE;
        }
    }

    public record ReloadServerConfigPacket() implements CustomPacketPayload {
        public static CustomPacketPayload.Type<ReloadServerConfigPacket> TYPE = new CustomPacketPayload.Type<>(RELOAD_SERVER_CONFIG);
        public static final StreamCodec<RegistryFriendlyByteBuf, ReloadServerConfigPacket> CODEC = StreamCodec.of(ReloadServerConfigPacket::write, ReloadServerConfigPacket::new);

        private static void write(RegistryFriendlyByteBuf registryFriendlyByteBuf, ReloadServerConfigPacket reloadServerConfigPacket) {}

        public ReloadServerConfigPacket(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
            this();
        }

        @Override
        public @NotNull Type<ReloadServerConfigPacket> type() {
            return TYPE;
        }

    }

}
