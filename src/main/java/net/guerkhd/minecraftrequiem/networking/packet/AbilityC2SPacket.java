package net.guerkhd.minecraftrequiem.networking.packet;

import net.guerkhd.minecraftrequiem.stand.StandAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Ability key.
 */
public class AbilityC2SPacket
{
    public AbilityC2SPacket() {    }

    public AbilityC2SPacket(FriendlyByteBuf buf) {    }

    public void toBytes(FriendlyByteBuf buf) {    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier)
    {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> StandAbilities.useAbility(context.getSender()));
        return true;
    }
}
