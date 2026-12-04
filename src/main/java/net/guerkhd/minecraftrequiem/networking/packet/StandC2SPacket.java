package net.guerkhd.minecraftrequiem.networking.packet;

import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Summon key.
 */
public class StandC2SPacket
{
    public StandC2SPacket() {    }

    public StandC2SPacket(FriendlyByteBuf buf) {    }

    public void toBytes(FriendlyByteBuf buf) {    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> StandManager.toggleStand(context.getSender()));
        return true;
    }
}
