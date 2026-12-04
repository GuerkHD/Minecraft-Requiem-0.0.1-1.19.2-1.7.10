package net.guerkhd.minecraftrequiem.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * /stand give &lt;player&gt; &lt;stand|random&gt; and /stand remove &lt;player&gt;, for operators.
 * Feels like the arrows (sound, ゴゴゴ), but the removal doesn't hurt.
 */
public class StandCommand
{
    private static final DynamicCommandExceptionType NO_STAND = new DynamicCommandExceptionType(
            player -> Component.translatable("commands.minecraftrequiem.stand.none", player));
    private static final DynamicCommandExceptionType UNKNOWN_STAND = new DynamicCommandExceptionType(
            name -> Component.translatable("commands.minecraftrequiem.stand.unknown", name));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("stand")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("stand", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Stream.concat(Arrays.stream(StandType.values()).filter(StandType::hasStandEntity).map(StandCommand::name), Stream.of("random")), builder))
                                        .executes(StandCommand::give))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(StandCommand::remove))));
    }

    private static int give(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        StandType type = parseStand(StringArgumentType.getString(context, "stand"), player);
        StandManager.setStand(player, type);
        context.getSource().sendSuccess(Component.translatable("commands.minecraftrequiem.stand.give", type.getHudName(), player.getDisplayName()), true);
        return 1;
    }

    private static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        if(!StandManager.removeStand(player, false)) throw NO_STAND.create(player.getDisplayName());
        context.getSource().sendSuccess(Component.translatable("commands.minecraftrequiem.stand.remove", player.getDisplayName()), true);
        return 1;
    }

    private static StandType parseStand(String name, ServerPlayer player) throws CommandSyntaxException
    {
        if(name.equals("random")) return StandType.byId(player.getRandom().nextInt(StandType.STAND_COUNT));
        for(StandType type : StandType.values())
        {
            if(type.hasStandEntity() && name(type).equals(name)) return type;
        }
        throw UNKNOWN_STAND.create(name);
    }

    private static String name(StandType type)
    {
        return type.name().toLowerCase(Locale.ROOT);
    }
}
