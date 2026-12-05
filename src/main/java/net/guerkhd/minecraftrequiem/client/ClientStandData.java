package net.guerkhd.minecraftrequiem.client;

import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.stand.StandType;

/**
 * What the client knows about its player's stand, plus the server settings the HUD and the stand renderer need.
 * No client-only classes in here: the packet handlers that fill it are loaded on the server too.
 */
public class ClientStandData
{
    private static boolean standUser;
    private static boolean standActive;
    private static int standID;
    private static boolean bomb;
    private static double maxY;
    private static float hellDamage;

    // Until the server has sent its own: this installation's config.
    private static int[] costs;
    private static Boolean onlyUsersSeeStands;

    // System.currentTimeMillis() of the last awakening and the last failed ability, 0 = never.
    private static long awakenedAt;
    private static long abilityFailedAt;

    public static boolean getStandUser()
    {
        return standUser;
    }

    public static boolean getStandActive()
    {
        return standActive;
    }

    public static StandType getStandType()
    {
        return StandType.byId(standID);
    }

    public static boolean getBomb()
    {
        return bomb;
    }

    public static double getMaxY()
    {
        return maxY;
    }

    public static float getHellDamage()
    {
        return hellDamage;
    }

    public static void set(boolean standUser, boolean standActive, int standID, boolean bomb, double maxY, float hellDamage)
    {
        ClientStandData.standUser = standUser;
        ClientStandData.standActive = standActive;
        ClientStandData.standID = standID;
        ClientStandData.bomb = bomb;
        ClientStandData.maxY = maxY;
        ClientStandData.hellDamage = hellDamage;
    }

    public static int[] getCosts()
    {
        return costs != null ? costs : StandType.configCosts();
    }

    public static boolean getOnlyUsersSeeStands()
    {
        return onlyUsersSeeStands != null ? onlyUsersSeeStands : MinecraftRequiemCommonConfig.ONLY_STAND_USERS_SEE_STANDS.get();
    }

    public static void setServerSettings(int[] costs, boolean onlyUsersSeeStands)
    {
        ClientStandData.costs = costs;
        ClientStandData.onlyUsersSeeStands = onlyUsersSeeStands;
    }

    public static long getAwakenedAt()
    {
        return awakenedAt;
    }

    public static void awakened()
    {
        awakenedAt = System.currentTimeMillis();
    }

    public static long getAbilityFailedAt()
    {
        return abilityFailedAt;
    }

    public static void abilityFailed()
    {
        abilityFailedAt = System.currentTimeMillis();
    }
}
