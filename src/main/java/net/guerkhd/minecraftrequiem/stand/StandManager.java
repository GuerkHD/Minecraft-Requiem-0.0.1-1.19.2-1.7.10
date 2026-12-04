package net.guerkhd.minecraftrequiem.stand;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;

/** Was früher in ArrowC2SPacket.handle und RemoverC2SPacket.handle stand, jetzt vom Item auf dem Server aufgerufen. */
public final class StandManager
{
    private StandManager() { }

    public static void giveStand(ServerPlayer player, PlayerStand stand)
    {
        ServerLevel level = player.getLevel();
        level.playSound(null, player.getOnPos(), SoundEvents.WITHER_DEATH, SoundSource.PLAYERS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);

        stand.makeStandUser();
        stand.setStandID(player.getRandom().nextInt(StandType.STAND_COUNT));
        stand.sync(player);
        player.sendSystemMessage(stand.getStandType().getAwakeningName());
    }

    /** @return false, wenn der Spieler gar keinen Stand hat (dann verbraucht sich der Pfeil nicht). */
    public static boolean removeStand(ServerPlayer player)
    {
        PlayerStand stand = player.getCapability(PlayerStandProvider.PLAYER_STAND).orElse(null);
        if(stand == null || !stand.getStandUser()) return false;

        ServerLevel level = player.getLevel();
        level.playSound(null, player.getOnPos(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);

        if(stand.getStandActive())
        {
            if(stand.getStandType() == StandType.MAGICIANS_RED) player.removeEffect(MobEffects.FIRE_RESISTANCE);
            if(stand.getStandType() == StandType.WEATHER_REPORT && (level.isThundering() || level.isRaining())) level.setWeatherParameters(0, 0, false, false);
            stand.deactivateStand(); // das Entity räumt ensureStandEntity im nächsten Tick weg
        }
        stand.setBomb(false); // Fehler 10
        stand.undoStandUser();
        stand.sync(player);
        player.sendSystemMessage(Component.translatable("message.minecraftrequiem.stand_remover_message").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        return true;
    }
}
