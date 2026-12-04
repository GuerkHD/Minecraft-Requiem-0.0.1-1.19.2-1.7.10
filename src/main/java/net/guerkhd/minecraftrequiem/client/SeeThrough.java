package net.guerkhd.minecraftrequiem.client;

import net.guerkhd.minecraftrequiem.config.MinecraftRequiemClientConfig;

/**
 * Stands and Sheer Heart Attack are drawn see-through, as solid as the client setting standOpacity says, without a
 * name tag and, like in the series, only for players who have a stand themselves (server setting onlyStandUsersSeeStands).
 */
public final class SeeThrough
{
    private SeeThrough() {    }

    public static float opacity()
    {
        return (float) Math.max(0.1, Math.min(1.0, MinecraftRequiemClientConfig.STAND_OPACITY.get()));
    }

    /**
     * Server setting (sent on join): players without a stand don't see stands.
     */
    public static boolean visibleToMe()
    {
        return ClientStandData.getStandUser() || !ClientStandData.getOnlyUsersSeeStands();
    }
}
