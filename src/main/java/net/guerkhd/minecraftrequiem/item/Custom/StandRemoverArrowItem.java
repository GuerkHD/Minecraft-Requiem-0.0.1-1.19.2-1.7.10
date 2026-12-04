package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Crafted from a Requiem Arrow and a Milk Bucket.
 * Used up when it removes a stand; otherwise a Requiem Arrow and one Remover Arrow would allow endless free rerolls.
 */
public class StandRemoverArrowItem extends Item
{
    public StandRemoverArrowItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if(level.isClientSide()) return InteractionResultHolder.success(stack);

        if(!StandManager.removeStand((ServerPlayer) player, true)) return InteractionResultHolder.fail(stack);
        if(!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
