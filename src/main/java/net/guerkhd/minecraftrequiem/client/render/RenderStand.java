package net.guerkhd.minecraftrequiem.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

/**
 * Draws each stand with its own skin and model (1.19: an invisible zombie in dyed leather armor),
 * see-through (RenderSeeThrough) and, like in the series, only for players who have a stand themselves.
 */
@SideOnly(Side.CLIENT)
public class RenderStand extends RenderSeeThrough
{
    private final Map<StandType, ModelStand> models = new EnumMap<StandType, ModelStand>(StandType.class);
    private final Map<StandType, ResourceLocation> textures = new EnumMap<StandType, ResourceLocation>(StandType.class);

    public RenderStand()
    {
        super(new ModelStand(StandType.UNKNOWN), 0.3F);

        for(StandType standType : StandType.values())
        {
            if(!standType.hasStandEntity()) continue;
            models.put(standType, new ModelStand(standType));
            textures.put(standType, new ResourceLocation(MinecraftRequiem.MOD_ID, standType.getSkinPath()));
        }
    }

    /**
     * Server setting (sent on join): players without a stand don't see stands.
     */
    public static boolean visibleToMe()
    {
        return ClientStandData.getStandUser() || !ClientStandData.getOnlyUsersSeeStands();
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks)
    {
        if(!visibleToMe()) return;

        ModelStand model = models.get(((EntityStand) entity).getStandType());
        // Nothing to draw until the server has told the client which stand it is.
        if(model == null) return;

        mainModel = model;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    public void doRenderShadowAndFire(Entity entity, double x, double y, double z, float yaw, float partialTicks)
    {
        // Drawn separately from the model: without this, a hidden stand would still give itself away by its shadow.
        if(visibleToMe()) super.doRenderShadowAndFire(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity)
    {
        return textures.get(((EntityStand) entity).getStandType());
    }
}
