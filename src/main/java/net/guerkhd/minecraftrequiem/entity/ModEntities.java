package net.guerkhd.minecraftrequiem.entity;

import cpw.mods.fml.common.registry.EntityRegistry;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.stand.StandType;

public class ModEntities
{
    public static void register()
    {
        for(StandType type : StandType.values())
        {
            if(type.hasStandEntity()) EntityRegistry.registerModEntity(type.getEntityClass(), type.getEntityName(), type.ordinal(), MinecraftRequiem.instance, 64, 1, true);
        }
        EntityRegistry.registerModEntity(EntitySheerHeartAttack.class, "sheer_heart_attack", StandType.STAND_COUNT, MinecraftRequiem.instance, 64, 10, false);
    }
}
