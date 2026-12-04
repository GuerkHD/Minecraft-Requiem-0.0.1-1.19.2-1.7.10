package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Gives a stand, without the Stand Arrow's price.
 */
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

        PlayerStand stand = PlayerStand.get(player);
        if(stand == null || stand.getStandUser()) return InteractionResultHolder.fail(stack);

        StandManager.giveStand((ServerPlayer) player);
        return InteractionResultHolder.consume(stack);
    }
}
