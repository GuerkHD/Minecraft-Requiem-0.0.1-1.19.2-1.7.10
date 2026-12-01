package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.StandFeedbackS2CPacket;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.FoodStats;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.WorldInfo;

/**
 * Server side stand handling: summoning (1.19 StandC2SPacket), the arrows (ArrowC2SPacket / RemoverC2SPacket)
 * and keeping the stand entity alive.
 */
public class StandManager
{
    /** Damage the Stand Remover Arrow deals when it takes the stand: 2 hearts. */
    private static final float REMOVER_DAMAGE = 4f;

    /**
     * Summon key: summons or unsummons the stand.
     */
    public static void toggleStand(EntityPlayerMP player)
    {
        WorldServer level = player.getServerForPlayer();
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null) return;

        if(stand.getStandUser() && !stand.getStandActive())
        {
            playSound(level, player, ModSounds.STAND_SUMMON, 1f);

            stand.activateStand();
            addStandEffects(player, stand);
            stand.sync();

            ensureStandEntity(player, stand);
        }
        else if(stand.getStandUser() && stand.getStandActive())
        {
            playSound(level, player, ModSounds.STAND_UNSUMMON, 1f);

            deactivate(level, player, stand, false);
        }
        // Without a stand the key does nothing.
    }

    /**
     * Called every tick: Magician's Red's fire resistance lasts as long as the stand is summoned.
     * 1.19 only gave it once when summoning, so it was gone after 30 minutes, after drinking milk and after dying.
     */
    public static void keepStandEffects(EntityPlayerMP player, PlayerStand stand)
    {
        if(!stand.getStandUser() || !stand.getStandActive() || stand.getStandType() != StandType.MAGICIANS_RED) return;

        PotionEffect fireResistance = player.getActivePotionEffect(Potion.fireResistance);
        if(fireResistance == null || fireResistance.getDuration() < 1200) addStandEffects(player, stand);
    }

    private static void addStandEffects(EntityPlayerMP player, PlayerStand stand)
    {
        if(stand.getStandType() == StandType.MAGICIANS_RED) player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 36000, 0, true));
    }

    /**
     * Stand Arrow / Requiem Arrow: gives a random stand to a player who doesn't have one yet.
     */
    public static void giveStand(EntityPlayerMP player)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand != null && !stand.getStandUser()) awaken(player, stand, StandType.byId(player.getRNG().nextInt(StandType.STAND_COUNT)));
    }

    /**
     * /stand give: this stand, in place of the one the player has.
     */
    public static void setStand(EntityPlayerMP player, StandType type)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null) return;
        if(stand.getStandUser()) takeStand(player, stand);
        awaken(player, stand, type);
    }

    private static void awaken(EntityPlayerMP player, PlayerStand stand, StandType type)
    {
        playSound(player.getServerForPlayer(), player, ModSounds.WITHER_DEATH, 0.5f);

        stand.makeStandUser();
        stand.setStandID(type.ordinal());
        stand.sync();

        // Instead of the stand's name in chat (1.19): a menacing "go go go" in the middle of the screen.
        // Which stand it is shows once it's summoned.
        ModMessages.sendToPlayer(new StandFeedbackS2CPacket(StandFeedbackS2CPacket.AWAKENED), player);
    }

    /**
     * Stand Remover Arrow (with damage) and /stand remove (without). Returns true if the player had a stand.
     */
    public static boolean removeStand(EntityPlayerMP player, boolean damage)
    {
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null || !stand.getStandUser()) return false;

        playSound(player.getServerForPlayer(), player, ModSounds.WITHER_SPAWN, 0.5f);
        takeStand(player, stand);

        // No chat message anymore: the sound and a bit of magic damage say enough.
        if(damage) player.attackEntityFrom(DamageSource.magic, REMOVER_DAMAGE);
        return true;
    }

    private static void takeStand(EntityPlayerMP player, PlayerStand stand)
    {
        if(stand.getStandActive()) deactivate(player.getServerForPlayer(), player, stand, true);

        stand.undoStandUser();
        // Killer Queen's bombs go out within a second (ModEvents.refreshBomb). In 1.19 they and Sheer Heart Attack
        // stayed forever, and no one could detonate them anymore.
        stand.setBomb(false);
        stand.sync();
    }

    private static void deactivate(WorldServer level, EntityPlayerMP player, PlayerStand stand, boolean alsoClearRain)
    {
        if(stand.getStandType() == StandType.MAGICIANS_RED) player.removePotionEffect(Potion.fireResistance.id);
        if(stand.getStandType() == StandType.WEATHER_REPORT && (level.isThundering() || (alsoClearRain && level.isRaining()))) clearWeather(level);

        stand.deactivateStand();
        stand.sync();
        removeStandEntity(stand);
    }

    /**
     * Spawns the stand entity if the player's stand is active but the entity is missing
     * (just summoned, after login, respawn, dimension change, ...).
     */
    public static void ensureStandEntity(EntityPlayerMP player, PlayerStand stand)
    {
        boolean wanted = stand.getStandUser() && stand.getStandActive() && stand.getStandType().hasStandEntity();
        EntityStand entity = stand.getStandEntity();

        if(!wanted)
        {
            removeStandEntity(stand);
            return;
        }

        if(entity == null || entity.isDead || entity.worldObj != player.worldObj)
        {
            removeStandEntity(stand);

            EntityStand standEntity = new EntityStand(player.worldObj, player, stand.getStandType());
            if(player.worldObj.spawnEntityInWorld(standEntity)) stand.setStandEntity(standEntity);
        }
    }

    private static void removeStandEntity(PlayerStand stand)
    {
        if(stand.getStandEntity() != null)
        {
            stand.getStandEntity().setDead();
            stand.setStandEntity(null);
        }
    }

    public static void playSound(World level, EntityPlayerMP player, String sound, float volume)
    {
        level.playSoundEffect(player.posX, player.posY, player.posZ, sound, volume, level.rand.nextFloat() * 0.1f + 0.9f);
    }

    /**
     * Not enough food for the ability: a burp, and the cost in the player's HUD flashes red.
     */
    public static void abilityFailed(World level, EntityPlayerMP player)
    {
        playSound(level, player, ModSounds.PLAYER_BURP, 1f);
        ModMessages.sendToPlayer(new StandFeedbackS2CPacket(StandFeedbackS2CPacket.ABILITY_FAILED), player);
    }

    /**
     * 1.19 gameMode.isSurvival(): survival or adventure.
     * Not GameType.isSurvivalOrAdventure(): that one is client-only and crashes dedicated servers.
     */
    public static boolean isSurvival(EntityPlayerMP player)
    {
        WorldSettings.GameType gameType = player.theItemInWorldManager.getGameType();
        return gameType == WorldSettings.GameType.SURVIVAL || gameType == WorldSettings.GameType.ADVENTURE;
    }

    /**
     * FoodStats.setFoodLevel is client-only in 1.7.10, so go through the NBT data instead (keeps saturation as is).
     */
    public static void setFoodLevel(EntityPlayerMP player, int foodLevel)
    {
        FoodStats foodStats = player.getFoodStats();
        NBTTagCompound nbt = new NBTTagCompound();
        foodStats.writeNBT(nbt);
        nbt.setInteger("foodLevel", Math.max(0, Math.min(20, foodLevel)));
        foodStats.readNBT(nbt);
    }

    /**
     * 1.19 setWeatherParameters(clearTime, weatherTime, raining, thundering).
     */
    public static void setWeather(WorldServer level, int weatherTime, boolean raining, boolean thundering)
    {
        WorldInfo info = level.getWorldInfo();
        info.setRainTime(weatherTime);
        info.setThunderTime(weatherTime);
        info.setRaining(raining);
        info.setThundering(thundering);
    }

    public static void clearWeather(WorldServer level)
    {
        setWeather(level, 0, false, false);
    }
}
