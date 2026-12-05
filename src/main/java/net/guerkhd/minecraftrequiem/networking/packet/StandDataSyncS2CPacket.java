package net.guerkhd.minecraftrequiem.networking.packet;

import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record StandDataSyncS2CPacket(boolean user, boolean active, int standId, boolean bomb, double maxY, float hellDamage)
{
    public StandDataSyncS2CPacket(FriendlyByteBuf buf)
    {
        this(buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readBoolean(), buf.readDouble(), buf.readFloat());
    }

    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeBoolean(user); buf.writeBoolean(active); buf.writeVarInt(standId);
        buf.writeBoolean(bomb); buf.writeDouble(maxY); buf.writeFloat(hellDamage);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        supplier.get().enqueueWork(() -> ClientStandData.set(user, active, standId, bomb, maxY, hellDamage));
        return true;
    }
}
