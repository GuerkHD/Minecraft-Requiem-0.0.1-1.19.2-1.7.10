package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StandRemoveArrowItem extends Item
{
    public StandRemoveArrowItem(Properties properties)
    {
        super(properties);
    }

    //SNIPPET:18
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if(level.isClientSide()) return InteractionResultHolder.success(stack);
        if(!StandManager.removeStand((ServerPlayer) player)) return InteractionResultHolder.fail(stack);

        if(!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
