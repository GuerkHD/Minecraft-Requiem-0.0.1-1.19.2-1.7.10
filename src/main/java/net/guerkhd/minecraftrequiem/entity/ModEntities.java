package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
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

@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MinecraftRequiem.MOD_ID);

    public static final RegistryObject<EntityType<StandEntity>> STAND = ENTITY_TYPES.register("stand",
            () -> EntityType.Builder.<StandEntity>of(StandEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .fireImmune()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1) // every tick, otherwise following the user stutters
                    .build(new ResourceLocation(MinecraftRequiem.MOD_ID, "stand").toString()));

    // A baby turtle's size.
    public static final RegistryObject<EntityType<SheerHeartAttack>> SHEER_HEART_ATTACK = ENTITY_TYPES.register("sheer_heart_attack",
            () -> EntityType.Builder.<SheerHeartAttack>of(SheerHeartAttack::new, MobCategory.MISC)
                    .sized(1.2f, 0.4f)
                    .fireImmune()
                    .noSummon()
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(MinecraftRequiem.MOD_ID, "sheer_heart_attack").toString()));

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event)
    {
        event.put(STAND.get(), Mob.createMobAttributes().build());
        event.put(SHEER_HEART_ATTACK.get(), Mob.createMobAttributes().build());
    }
}
