package net.guerkhd.minecraftrequiem.compat;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Thaumcraft 4: aspects for every item and block, so they can be scanned and smelted into essentia, and for the
 * stands and Sheer Heart Attack, which only stand users can scan (EntityStand.shownHere). Your own stand floats
 * behind you, so pointing the Thaumometer at nothing scans it.
 * Thaumcraft adds the tool aspects (Telum, Perfodio, Instrumentum, Meto) to the tools by itself.
 * At most 50 in total per item, or the Alchemical Furnace won't take it.
 */
class ThaumcraftCompat
{
    private static Class<?> aspectList;
    private static Method getAspect;
    private static Method add;
    private static Method register;
    private static Method registerEntity;
    private static Constructor<?> entityNbt;
    private static Class<?> entityNbtClass;

    static void init() throws Exception
    {
        Class<?> aspect = Class.forName("thaumcraft.api.aspects.Aspect");
        aspectList = Class.forName("thaumcraft.api.aspects.AspectList");
        getAspect = aspect.getMethod("getAspect", String.class);
        add = aspectList.getMethod("add", aspect, int.class);
        Class<?> api = Class.forName("thaumcraft.api.ThaumcraftApi");
        register = api.getMethod("registerObjectTag", ItemStack.class, aspectList);
        entityNbtClass = Class.forName("thaumcraft.api.ThaumcraftApi$EntityTagsNBT");
        entityNbt = entityNbtClass.getConstructor(String.class, Object.class);
        registerEntity = api.getMethod("registerEntityTag", String.class, aspectList, Array.newInstance(entityNbtClass, 0).getClass());

        tag(ModBlocks.GUERK_ORE, "terra", 1, "metallum", 3, "fames", 1);
        tag(ModItems.RAW_GUERK, "metallum", 3, "perditio", 1, "fames", 1);
        tag(ModItems.GUERK_INGOT, "metallum", 4, "fames", 2);
        tag(ModItems.GUERK_NUGGET, "metallum", 1);
        tag(ModBlocks.GUERK_BLOCK, "metallum", 27, "fames", 13);
        tag(ModItems.GUERK_SWORD, "metallum", 6, "fames", 3, "arbor", 1);
        tag(ModItems.GUERK_PICKAXE, "metallum", 9, "fames", 4, "arbor", 1);
        tag(ModItems.GUERK_AXE, "metallum", 9, "fames", 4, "arbor", 1);
        tag(ModItems.GUERK_SHOVEL, "metallum", 3, "fames", 1, "arbor", 1);
        tag(ModItems.GUERK_HOE, "metallum", 6, "fames", 3, "arbor", 1);

        tag(ModBlocks.GOLD_INFUSED_OBSIDIAN, "metallum", 12, "lucrum", 8, "terra", 2, "ignis", 2, "tenebrae", 1);
        tag(ModItems.STAND_ARROW_TIP, "spiritus", 8, "praecantatio", 8, "metallum", 8, "lucrum", 8);
        tag(ModItems.REQUIEM_ARROW_TIP, "spiritus", 12, "praecantatio", 10, "permutatio", 8, "metallum", 6, "lucrum", 6);
        tag(ModItems.STAND_ARROW, "spiritus", 8, "praecantatio", 8, "metallum", 6, "telum", 2, "volatus", 1);
        tag(ModItems.REQUIEM_ARROW, "spiritus", 12, "praecantatio", 10, "permutatio", 8, "telum", 2, "volatus", 1);
        tag(ModItems.REMOVER_ARROW, "spiritus", 8, "vacuos", 8, "praecantatio", 8, "sano", 2, "telum", 2);

        stand(StandType.THE_WORLD, "ordo", 4, "telum", 2);
        stand(StandType.D4C, "alienis", 4, "iter", 2);
        stand(StandType.MAGICIANS_RED, "ignis", 4, "bestia", 2);
        stand(StandType.C_MOON, "permutatio", 4, "motus", 2);
        stand(StandType.WEATHER_REPORT, "tempestas", 4, "aer", 2);
        stand(StandType.ECHOES, "vinculum", 4, "sensus", 2);
        stand(StandType.HIGHWAY_TO_HELL, "mortuus", 4, "volatus", 2);
        stand(StandType.KILLER_QUEEN, "perditio", 4, "potentia", 2);
        stand(StandType.KING_CRIMSON, "vacuos", 4, "cognitio", 2);
        stand(StandType.GREEN_DAY, "venenum", 4, "herba", 2);
        entity("sheer_heart_attack", "SHEER_HEART_ATTACK", "spiritus", 2, "perditio", 4, "machina", 2);

        Class<?> handler = Class.forName("thaumcraft.api.research.IScanEventHandler");
        Class<?> scanResultClass = Class.forName("thaumcraft.api.research.ScanResult");
        Constructor<?> scanResult = scanResultClass.getConstructor(byte.class, int.class, int.class, Entity.class, String.class);
        // Thaumcraft doesn't check results from scan handlers for being scanned already; without this check the own
        // stand could be scanned again and again for research points.
        Method notScannedYet = Class.forName("thaumcraft.common.lib.research.ScanManager")
                .getMethod("isValidScanTarget", EntityPlayer.class, scanResultClass, String.class);
        Object ownStand = Proxy.newProxyInstance(handler.getClassLoader(), new Class<?>[]{handler}, (proxy, method, args) ->
        {
            if(method.getDeclaringClass() == Object.class)
            {
                if(method.getName().equals("equals")) return proxy == args[0];
                if(method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                return "ThaumcraftCompat own stand scan";
            }
            EntityStand stand = ownStand((World) args[1], (EntityPlayer) args[2]);
            if(stand == null) return null;
            Object result = scanResult.newInstance((byte) 2, 0, 0, stand, ""); // 2 = entity
            return Boolean.TRUE.equals(notScannedYet.invoke(null, args[2], result, "@")) ? result : null;
        });
        api.getMethod("registerScanEventhandler", handler).invoke(null, ownStand);
    }

    private static EntityStand ownStand(World world, EntityPlayer player)
    {
        for(Object entity : world.loadedEntityList)
        {
            if(entity instanceof EntityStand && !((EntityStand) entity).isDead
                    && ((EntityStand) entity).getOwnerName().equals(player.getCommandSenderName())) return (EntityStand) entity;
        }
        return null;
    }

    private static void stand(StandType type, Object... aspects) throws Exception
    {
        Object[] all = new Object[aspects.length + 2];
        all[0] = "spiritus";
        all[1] = 4;
        System.arraycopy(aspects, 0, all, 2, aspects.length);
        entity("stand", type.name(), all);
    }

    /** Matches the "Stand" tag the entity writes to NBT. */
    private static void entity(String name, String stand, Object... aspects) throws Exception
    {
        Object tags = Array.newInstance(entityNbtClass, 1);
        Array.set(tags, 0, entityNbt.newInstance("Stand", stand));
        registerEntity.invoke(null, MinecraftRequiem.MOD_ID + "." + name, aspects(aspects), tags);
    }

    private static void tag(Block block, Object... aspects) throws Exception
    {
        tag(Item.getItemFromBlock(block), aspects);
    }

    private static void tag(Item item, Object... aspects) throws Exception
    {
        // Any metadata, so damaged tools keep their aspects.
        register.invoke(null, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), aspects(aspects));
    }

    /** aspects: tag name, amount, tag name, amount, ... */
    private static Object aspects(Object... aspects) throws Exception
    {
        Object list = aspectList.getConstructor().newInstance();
        for(int i = 0; i < aspects.length; i += 2)
        {
            Object aspect = getAspect.invoke(null, aspects[i]);
            if(aspect == null) throw new IllegalArgumentException("Unknown aspect " + aspects[i]);
            add.invoke(list, aspect, aspects[i + 1]);
        }
        return list;
    }
}
