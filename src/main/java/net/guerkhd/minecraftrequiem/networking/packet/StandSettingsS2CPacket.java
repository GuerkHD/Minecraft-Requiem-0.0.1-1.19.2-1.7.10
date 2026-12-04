package net.guerkhd.minecraftrequiem.networking.packet;

import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The server's settings that the client needs: the food costs for the HUD and whether only stand users see stands.
 * Sent when a player joins a world. The common config is loaded on both sides, but on a server only the server's counts.
 */
public record StandSettingsS2CPacket(int[] costs, boolean onlyUsersSeeStands)
{
    public static StandSettingsS2CPacket fromConfig()
    {
        return new StandSettingsS2CPacket(StandType.configCosts(), MinecraftRequiemCommonConfig.ONLY_STAND_USERS_SEE_STANDS.get());
    }

    public StandSettingsS2CPacket(FriendlyByteBuf buf)
    {
        this(buf.readVarIntArray(StandType.STAND_COUNT), buf.readBoolean());
    }

    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeVarIntArray(costs);
        buf.writeBoolean(onlyUsersSeeStands);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        supplier.get().enqueueWork(() -> ClientStandData.setServerSettings(costs, onlyUsersSeeStands));
        return true;
    }
}
