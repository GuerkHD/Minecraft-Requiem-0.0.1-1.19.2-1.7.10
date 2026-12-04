package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RequiemArrowItem extends Item
{
    public RequiemArrowItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if(level.isClientSide()) return InteractionResultHolder.success(stack);

        net.minecraft.server.level.ServerPlayer serverPlayer = (net.minecraft.server.level.ServerPlayer) player;
        net.guerkhd.minecraftrequiem.stand.PlayerStand stand = serverPlayer.getCapability(net.guerkhd.minecraftrequiem.stand.PlayerStandProvider.PLAYER_STAND).orElse(null);
        if(stand == null || stand.getStandUser()) return InteractionResultHolder.fail(stack);

        net.guerkhd.minecraftrequiem.stand.StandManager.giveStand(serverPlayer, stand);
        return InteractionResultHolder.consume(stack);
    }
}
