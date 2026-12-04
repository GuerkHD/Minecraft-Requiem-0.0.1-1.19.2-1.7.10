package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.StandFeedbackS2CPacket;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/**
 * Server side stand handling: summoning (StandC2SPacket), the arrows and /stand, and keeping the stand entity alive.
 */
public class StandManager
{
    /** Damage the Stand Remover Arrow deals when it takes the stand: 2 hearts. */
    private static final float REMOVER_DAMAGE = 4f;

    /**
     * Summon key: summons or unsummons the stand.
     */
    public static void toggleStand(ServerPlayer player)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null || !stand.getStandUser()) return; // without a stand the key does nothing

        if(!stand.getStandActive())
        {
            playSound(player.getLevel(), player, ModSounds.STAND_SUMMON.get(), 1f);

            stand.activateStand();
            addStandEffects(player, stand);
            stand.sync(player);

            ensureStandEntity(player, stand);
        }
        else
        {
            playSound(player.getLevel(), player, ModSounds.STAND_UNSUMMON.get(), 1f);

            deactivate(player, stand, false);
        }
    }

    /**
     * Called every tick: Magician's Red's fire resistance lasts as long as the stand is summoned.
     * It used to be given once when summoning, so it was gone after 30 minutes, after drinking milk and after dying.
     */
    public static void keepStandEffects(ServerPlayer player, PlayerStand stand)
    {
        if(!stand.getStandUser() || !stand.getStandActive() || stand.getStandType() != StandType.MAGICIANS_RED) return;

        MobEffectInstance fireResistance = player.getEffect(MobEffects.FIRE_RESISTANCE);
        if(fireResistance == null || fireResistance.getDuration() < 1200) addStandEffects(player, stand);
    }

    private static void addStandEffects(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandType() == StandType.MAGICIANS_RED) player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 36000, 0, false, false, true));
    }

    /**
     * Stand Arrow / Requiem Arrow: gives a random stand to a player who doesn't have one yet.
     */
    public static void giveStand(ServerPlayer player)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand != null && !stand.getStandUser()) awaken(player, stand, StandType.byId(player.getRandom().nextInt(StandType.STAND_COUNT)));
    }

    /**
     * /stand give: this stand, in place of the one the player has.
     */
    public static void setStand(ServerPlayer player, StandType type)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null) return;
        if(stand.getStandUser()) takeStand(player, stand);
        awaken(player, stand, type);
    }

    private static void awaken(ServerPlayer player, PlayerStand stand, StandType type)
    {
        playSound(player.getLevel(), player, SoundEvents.WITHER_DEATH, 0.5f);

        stand.makeStandUser();
        stand.setStandID(type.ordinal());
        stand.sync(player);

        // Instead of the stand's name in chat: a menacing "go go go" in the middle of the screen.
        // Which stand it is shows once it's summoned.
        ModMessages.sendToPlayer(new StandFeedbackS2CPacket(StandFeedbackS2CPacket.AWAKENED), player);
    }

    /**
     * Stand Remover Arrow (with damage) and /stand remove (without). Returns true if the player had a stand.
     */
    public static boolean removeStand(ServerPlayer player, boolean damage)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null || !stand.getStandUser()) return false;

        playSound(player.getLevel(), player, SoundEvents.WITHER_SPAWN, 0.5f);
        takeStand(player, stand);

        // No chat message: the sound and a bit of magic damage say enough.
        if(damage) player.hurt(DamageSource.MAGIC, REMOVER_DAMAGE);
        return true;
    }

    private static void takeStand(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandActive()) deactivate(player, stand, true);

        stand.undoStandUser();
        // Killer Queen's bombs go out within a second (ModEvents.refreshBomb). They and Sheer Heart Attack used to stay
        // forever, and no one could detonate them anymore.
        stand.setBomb(false);
        stand.sync(player);
    }

    private static void deactivate(ServerPlayer player, PlayerStand stand, boolean alsoClearRain)
    {
        ServerLevel level = player.getLevel();
        if(stand.getStandType() == StandType.MAGICIANS_RED) player.removeEffect(MobEffects.FIRE_RESISTANCE);
        if(stand.getStandType() == StandType.WEATHER_REPORT && (level.isThundering() || (alsoClearRain && level.isRaining()))) level.setWeatherParameters(0, 0, false, false);

        stand.deactivateStand();
        stand.sync(player);
        removeStandEntity(stand);
    }

    /**
     * Spawns the stand entity if the player's stand is active but the entity is missing
     * (just summoned, after login, respawn, dimension change, ...).
     */
    public static void ensureStandEntity(ServerPlayer player, PlayerStand stand)
    {
        boolean wanted = stand.getStandUser() && stand.getStandActive() && stand.getStandType().hasStandEntity();
        StandEntity entity = stand.getStandEntity();

        if(!wanted)
        {
            removeStandEntity(stand);
            return;
        }

        if(entity == null || entity.isRemoved() || entity.level != player.level)
        {
            removeStandEntity(stand);

            StandEntity standEntity = StandEntity.create(player, stand.getStandType());
            if(player.level.addFreshEntity(standEntity)) stand.setStandEntity(standEntity);
        }
    }

    private static void removeStandEntity(PlayerStand stand)
    {
        if(stand.getStandEntity() != null)
        {
            stand.getStandEntity().discard();
            stand.setStandEntity(null);
        }
    }

    public static void playSound(Level level, ServerPlayer player, SoundEvent sound, float volume)
    {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, level.random.nextFloat() * 0.1f + 0.9f);
    }

    /**
     * Not enough food for the ability: a burp, and the cost in the player's HUD flashes red.
     */
    public static void abilityFailed(Level level, ServerPlayer player)
    {
        playSound(level, player, SoundEvents.PLAYER_BURP, 1f);
        ModMessages.sendToPlayer(new StandFeedbackS2CPacket(StandFeedbackS2CPacket.ABILITY_FAILED), player);
    }

    /**
     * Survival or adventure: only there the abilities cost food.
     */
    public static boolean isSurvival(ServerPlayer player)
    {
        return player.gameMode.isSurvival();
    }
}
