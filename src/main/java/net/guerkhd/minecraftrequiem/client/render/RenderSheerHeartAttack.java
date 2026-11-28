package net.guerkhd.minecraftrequiem.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/**
 * Killer Queen's second bomb is part of the stand, so it's see-through like the stands (RenderSeeThrough).
 */
@SideOnly(Side.CLIENT)
public class RenderSheerHeartAttack extends RenderSeeThrough
{
    private static final ResourceLocation TEXTURE = new ResourceLocation(MinecraftRequiem.MOD_ID, "textures/entity/sheer_heart_attack.png");

    public RenderSheerHeartAttack()
    {
        super(new ModelSheerHeartAttack(), 0.3F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity)
    {
        return TEXTURE;
    }
}
