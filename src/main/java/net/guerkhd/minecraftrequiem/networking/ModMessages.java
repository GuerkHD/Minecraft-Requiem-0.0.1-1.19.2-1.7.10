package net.guerkhd.minecraftrequiem.networking;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.networking.packet.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages
{
    private static SimpleChannel INSTANCE;

    private static int packetID = 0;

    private static int id()
    {
        return packetID++;
    }

    private static final String PROTOCOL_VERSION = "3"; // count up whenever a packet changes

    public static void register()
    {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(MinecraftRequiem.MOD_ID, "messages"))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(PROTOCOL_VERSION::equals)
                .serverAcceptedVersions(PROTOCOL_VERSION::equals)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(StandC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(StandC2SPacket::new)
                .encoder(StandC2SPacket::toBytes)
                .consumerMainThread(StandC2SPacket::handle)
                .add();
        net.messageBuilder(AbilityC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(AbilityC2SPacket::new)
                .encoder(AbilityC2SPacket::toBytes)
                .consumerMainThread(AbilityC2SPacket::handle)
                .add();

        net.messageBuilder(StandDataSyncS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(StandDataSyncS2CPacket::new)
                .encoder(StandDataSyncS2CPacket::toBytes)
                .consumerMainThread(StandDataSyncS2CPacket::handle)
                .add();
        net.messageBuilder(StandFeedbackS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(StandFeedbackS2CPacket::new)
                .encoder(StandFeedbackS2CPacket::toBytes)
                .consumerMainThread(StandFeedbackS2CPacket::handle)
                .add();
        net.messageBuilder(StandSettingsS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(StandSettingsS2CPacket::new)
                .encoder(StandSettingsS2CPacket::toBytes)
                .consumerMainThread(StandSettingsS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message)
    {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToAll(MSG message)
    {
        INSTANCE.send(PacketDistributor.ALL.noArg(), message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player)
    {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
