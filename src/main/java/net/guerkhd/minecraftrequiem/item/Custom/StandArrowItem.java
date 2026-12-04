package net.guerkhd.minecraftrequiem.item.Custom;

import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//SNIPPET:01
public class StandArrowItem extends Item
{
    public static final int REQUIRED_LEVEL = 30;
    private static final int XP_FOR_LEVEL_30 = 1395; // Summe der XP bis Level 30 (1.19-Formel)

    public StandArrowItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        // Client: nur die Armbewegung zeigen, entscheiden tut der Server.
        if(level.isClientSide()) return InteractionResultHolder.success(stack);

        ServerPlayer serverPlayer = (ServerPlayer) player;
        PlayerStand stand = serverPlayer.getCapability(PlayerStandProvider.PLAYER_STAND).orElse(null);
        if(stand == null || stand.getStandUser()) return InteractionResultHolder.fail(stack);

        if(player.experienceLevel < REQUIRED_LEVEL)
        {
            player.hurt(DamageSource.MAGIC, Float.MAX_VALUE); // nur ohne Stand, siehe oben
            return InteractionResultHolder.consume(stack);
        }

        player.giveExperiencePoints(-XP_FOR_LEVEL_30); // serverseitig: ServerPlayer schickt die neue XP-Leiste selbst
        StandManager.giveStand(serverPlayer, stand);   // Code aus ArrowC2SPacket.handle hierher verschieben
        return InteractionResultHolder.consume(stack);
    }

    //SNIPPET:39
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.minecraftrequiem.stand_arrow.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
