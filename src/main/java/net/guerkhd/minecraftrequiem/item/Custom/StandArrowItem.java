package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Gives a stand for the XP of 30 levels. Below level 30 it kills. Players who already have a stand can't use it.
 * Handled on the server: the client used to send a packet that the server trusted without checking the item.
 */
public class StandArrowItem extends Item
{
    public static final int REQUIRED_LEVEL = 30;
    private static final int XP_FOR_LEVEL_30 = 1395;

    public StandArrowItem(Properties properties)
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

        if(player.experienceLevel < REQUIRED_LEVEL)
        {
            player.hurt(DamageSource.MAGIC, Float.MAX_VALUE);
            return InteractionResultHolder.consume(stack);
        }

        player.giveExperiencePoints(-XP_FOR_LEVEL_30);
        StandManager.giveStand((ServerPlayer) player);
        return InteractionResultHolder.consume(stack);
    }
}
