package net.guerkhd.gastrolithicguerk.event;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.guerkhd.gastrolithicguerk.compat.TinkersCompat;
import net.guerkhd.gastrolithicguerk.effect.ModEffects;
import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.guerkhd.gastrolithicguerk.util.FoodHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCake;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Forge event bus handlers. Client only ones are in {@link ClientEvents}.
 */
public class ModEvents
{
    /**
     * HIGH: runs before other mods' handlers can cancel the hit, e.g. King Crimson's time skip in Minecraft Requiem.
     * Before the split this ran first in the shared handler, so the order stays the same.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingHurt(LivingHurtEvent event)
    {
        EntityLivingBase entity = event.entityLiving;
        Entity source = event.source.getEntity();

        if(!entity.worldObj.isRemote && source instanceof EntityLivingBase)
        {
            ItemStack held = ((EntityLivingBase) source).getHeldItem();
            if(ModItems.hasFoodLeech(held) || TinkersCompat.hungry(entity.getRNG(), held))
            {
                foodLeech((EntityLivingBase) source, entity, ModItems.GUERK_FOOD_LEECH);
            }
        }
    }

    /**
     * Hungry (Tinkers' tools with Guerk parts): a mined ore can restore half a shank.
     * LOWEST, so a protection mod that cancels the break comes first; canceled events don't get here.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent event)
    {
        EntityPlayer player = event.getPlayer();
        if(player instanceof EntityPlayerMP && TinkersCompat.hungry(player.getRNG(), player.getHeldItem())
                && isOre(event.block, event.blockMetadata))
        {
            addFood((EntityPlayerMP) player, 1);
        }
    }

    /** Ores by the ore dictionary: oreIron, oreGuerk, ... */
    private static boolean isOre(Block block, int meta)
    {
        // Redstone ore lights up when clicked, so it is always the lit one that gets mined.
        if(block == Blocks.lit_redstone_ore) block = Blocks.redstone_ore;
        Item item = Item.getItemFromBlock(block);
        if(item == null) return false;
        for(int id : OreDictionary.getOreIDs(new ItemStack(item, 1, meta)))
        {
            if(OreDictionary.getOreName(id).startsWith("ore")) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event)
    {
        // Constipation: cake is eaten by clicking the block, so it isn't covered by the item events below. Both sides,
        // so the client doesn't even try.
        if(event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && event.entityPlayer.isPotionActive(ModEffects.CONSTIPATION)
                && event.world.getBlock(event.x, event.y, event.z) instanceof BlockCake)
        {
            event.useBlock = Event.Result.DENY;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerEatStart(PlayerUseItemEvent.Start event)
    {
        if(isConstipatedEating(event.entityPlayer, event.item)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlayerEatTick(PlayerUseItemEvent.Tick event)
    {
        if(isConstipatedEating(event.entityPlayer, event.item)) event.setCanceled(true);
    }

    private static boolean isConstipatedEating(EntityPlayer player, ItemStack stack)
    {
        return stack != null && player.isPotionActive(ModEffects.CONSTIPATION) && stack.getItemUseAction() == EnumAction.eat;
    }

    private static void foodLeech(EntityLivingBase attacker, EntityLivingBase target, int food)
    {
        if(attacker instanceof EntityPlayerMP) addFood((EntityPlayerMP) attacker, food);
        if(target instanceof EntityPlayerMP)
        {
            EntityPlayerMP targetP = (EntityPlayerMP) target;
            int level = targetP.getFoodStats().getFoodLevel();
            if(level - food >= 0) FoodHelper.setFoodLevel(targetP, level - food);
        }
    }

    private static void addFood(EntityPlayerMP player, int food)
    {
        int level = player.getFoodStats().getFoodLevel();
        if(level + food <= 20) FoodHelper.setFoodLevel(player, level + food);
    }
}
