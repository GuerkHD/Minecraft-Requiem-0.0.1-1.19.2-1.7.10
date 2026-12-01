package net.guerkhd.minecraftrequiem.command;

import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/**
 * /stand give <player> <stand|random> and /stand remove <player>, for operators.
 * Feels like the arrows (sound, ゴゴゴ), but the removal doesn't hurt.
 */
public class StandCommand extends CommandBase
{
    private static final String[] STANDS = new String[StandType.STAND_COUNT + 1];

    static
    {
        for(int i = 0; i < StandType.STAND_COUNT; i++) STANDS[i] = StandType.byId(i).name().toLowerCase();
        STANDS[StandType.STAND_COUNT] = "random";
    }

    @Override
    public String getCommandName()
    {
        return "stand";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender)
    {
        return "commands.minecraftrequiem.stand.usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args)
    {
        if(args.length == 3 && args[0].equals("give"))
        {
            EntityPlayerMP player = getPlayer(sender, args[1]);
            StandType type = parseStand(args[2], player);
            StandManager.setStand(player, type);
            func_152373_a(sender, this, "commands.minecraftrequiem.stand.give", type.getHudName(), player.getCommandSenderName());
        }
        else if(args.length == 2 && args[0].equals("remove"))
        {
            EntityPlayerMP player = getPlayer(sender, args[1]);
            if(!StandManager.removeStand(player, false))
            {
                throw new CommandException("commands.minecraftrequiem.stand.none", player.getCommandSenderName());
            }
            func_152373_a(sender, this, "commands.minecraftrequiem.stand.remove", player.getCommandSenderName());
        }
        else
        {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static StandType parseStand(String name, EntityPlayerMP player)
    {
        if(name.equals("random")) return StandType.byId(player.getRNG().nextInt(StandType.STAND_COUNT));
        for(int i = 0; i < StandType.STAND_COUNT; i++)
        {
            if(STANDS[i].equals(name)) return StandType.byId(i);
        }
        throw new CommandException("commands.minecraftrequiem.stand.unknown", name);
    }

    @Override
    public List addTabCompletionOptions(ICommandSender sender, String[] args)
    {
        if(args.length == 1) return getListOfStringsMatchingLastWord(args, "give", "remove");
        if(args.length == 2) return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
        if(args.length == 3 && args[0].equals("give")) return getListOfStringsMatchingLastWord(args, STANDS);
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 1;
    }
}
