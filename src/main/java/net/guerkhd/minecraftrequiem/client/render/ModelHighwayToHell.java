package net.guerkhd.minecraftrequiem.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Highway to Hell as in the series: four protrusions with small propellers on their ends, purple. Here they grow out
 * of a small bulb that floats behind and a bit above its user's head, held up by the spinning propellers (neighbours turn opposite
 * ways, like a quadcopter's).
 * Living entity models are drawn with y = 24 at the ground, -y is up; the texture is 64x64 (tools/stand_textures.py),
 * its bottom right 16x16 corner is the HUD icon.
 */
@SideOnly(Side.CLIENT)
public class ModelHighwayToHell extends ModelBase
{
    private static final float TILT = 0.7F;           // the stalks lean 40 degrees outwards
    private static final float BLADE_PITCH = 0.35F;
    private static final float SPIN = 1.1F;           // radians per tick, a bit over 3 turns a second
    private static final float BOB = 0.8F;            // up and down, in model pixels
    private static final float SIZE = 0.6F;           // drawn smaller than it is built
    private static final float BULB_Y = 12F;          // the bulb's middle in the parts below
    private static final float HOVER_Y = -6F;         // where the bulb is drawn: 24 - HOVER_Y = 30 pixels above the
                                                      // entity, which floats half a block up, so a bit above its user's head

    private final ModelRenderer bulb;
    private final ModelRenderer[] stalks = new ModelRenderer[4];
    private final ModelRenderer[] propellers = new ModelRenderer[4];

    public ModelHighwayToHell()
    {
        textureWidth = 64;
        textureHeight = 64;

        // The bulb, rounded off with a smaller plate above and below.
        bulb = new ModelRenderer(this, 0, 0);
        bulb.addBox(-3F, 9F, -3F, 6, 6, 6);
        ModelRenderer top = new ModelRenderer(this, 0, 12);
        top.addBox(-2F, 8F, -2F, 4, 1, 4);
        bulb.addChild(top);
        ModelRenderer bottom = new ModelRenderer(this, 16, 12);
        bottom.addBox(-2F, 15F, -2F, 4, 1, 4);
        bulb.addChild(bottom);

        for(int i = 0; i < 4; i++)
        {
            // Diagonal directions, out of the bulb's upper corners.
            float yaw = (float) Math.PI / 4F + i * (float) Math.PI / 2F;
            float cornerX = -2F * Math.signum(MathHelper.sin(yaw));
            float cornerZ = -2F * Math.signum(MathHelper.cos(yaw));

            ModelRenderer stalk = new ModelRenderer(this, 24, 0);
            stalk.setRotationPoint(cornerX, 10F, cornerZ);
            stalk.addBox(-0.5F, -7F, -0.5F, 1, 7, 1);
            stalk.rotateAngleX = TILT;
            stalk.rotateAngleY = yaw;

            ModelRenderer knob = new ModelRenderer(this, 28, 0);
            knob.addBox(-1F, -9F, -1F, 2, 2, 2);
            stalk.addChild(knob);

            // The propeller turns around the stalk.
            ModelRenderer propeller = new ModelRenderer(this, 36, 0);
            propeller.setRotationPoint(0F, -9F, 0F);
            propeller.addBox(-0.5F, -2F, -0.5F, 1, 2, 1);
            propeller.addChild(blade(0.5F, BLADE_PITCH));
            propeller.addChild(blade(-3.5F, -BLADE_PITCH));
            stalk.addChild(propeller);

            stalks[i] = stalk;
            propellers[i] = propeller;
        }
    }

    private ModelRenderer blade(float x, float pitch)
    {
        ModelRenderer blade = new ModelRenderer(this, 40, 0);
        blade.setRotationPoint(0F, -1.5F, 0F);
        blade.addBox(x, -0.5F, -1F, 3, 1, 2);
        blade.rotateAngleX = pitch;
        return blade;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity)
    {
        for(int i = 0; i < 4; i++)
        {
            float spin = ageInTicks * SPIN + i * 0.8F;
            propellers[i].rotateAngleY = i % 2 == 0 ? spin : -spin;
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
    {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, (HOVER_Y + MathHelper.sin(ageInTicks * 0.1F) * BOB) * scale, 0F);
        GL11.glScalef(SIZE, SIZE, SIZE);
        GL11.glTranslatef(0F, -BULB_Y * scale, 0F);
        bulb.render(scale);
        for(ModelRenderer stalk : stalks) stalk.render(scale);
        GL11.glPopMatrix();
    }
}
