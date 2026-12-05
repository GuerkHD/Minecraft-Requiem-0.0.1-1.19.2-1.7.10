package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MinecraftRequiem.MOD_ID);

    /** One entity type per stand (StandType.getEntityName). */
    public static final Map<StandType, RegistryObject<EntityType<StandEntity>>> STANDS = new EnumMap<>(StandType.class);
    static
    {
        for(StandType standType : StandType.values())
        {
            if(standType.hasStandEntity()) STANDS.put(standType, ENTITY_TYPES.register(standType.getEntityName(),
                    () -> EntityType.Builder.<StandEntity>of((type, level) -> new StandEntity(type, level, standType), MobCategory.MISC)
                            .sized(0.6f, 1.8f)
                            .fireImmune()
                            .noSummon()
                            .clientTrackingRange(8)
                            .updateInterval(1) // every tick, otherwise following the user stutters
                            .build(new ResourceLocation(MinecraftRequiem.MOD_ID, standType.getEntityName()).toString())));
        }
    }

    public static final RegistryObject<EntityType<SheerHeartAttack>> SHEER_HEART_ATTACK = ENTITY_TYPES.register("sheer_heart_attack",
            () -> EntityType.Builder.<SheerHeartAttack>of(SheerHeartAttack::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .fireImmune()
                    .noSummon()
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(MinecraftRequiem.MOD_ID, "sheer_heart_attack").toString()));

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event)
    {
        for(RegistryObject<EntityType<StandEntity>> stand : STANDS.values()) event.put(stand.get(), Mob.createMobAttributes().build());
        event.put(SHEER_HEART_ATTACK.get(), Mob.createMobAttributes().build());
    }
}
