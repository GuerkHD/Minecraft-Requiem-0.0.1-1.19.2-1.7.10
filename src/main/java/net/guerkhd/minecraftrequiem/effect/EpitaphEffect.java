package net.guerkhd.minecraftrequiem.effect;

/**
 * King Crimson's Epitaph: the next hit is skipped and its user lands behind the attacker (ModEvents.timeSkip).
 */
public class EpitaphEffect extends ModPotion
{
    public EpitaphEffect(int id, boolean isBadEffect, int color, String name)
    {
        super(id, isBadEffect, color, name);
    }
}
