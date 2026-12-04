package net.guerkhd.minecraftrequiem.networking.packet;

import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Things the HUD shows for a moment instead of a chat message (StandHudOverlay).
 */
public record StandFeedbackS2CPacket(byte kind)
{
    public static final byte AWAKENED = 0;        // an arrow gave a stand: "go go go" (katakana) in the middle of the screen
    public static final byte ABILITY_FAILED = 1;  // not enough food: the cost in the HUD flashes red

    public StandFeedbackS2CPacket(FriendlyByteBuf buf)
    {
        this(buf.readByte());
    }

    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeByte(kind);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        supplier.get().enqueueWork(() ->
        {
            if(kind == AWAKENED) ClientStandData.awakened();
            else if(kind == ABILITY_FAILED) ClientStandData.abilityFailed();
        });
        return true;
    }
}
