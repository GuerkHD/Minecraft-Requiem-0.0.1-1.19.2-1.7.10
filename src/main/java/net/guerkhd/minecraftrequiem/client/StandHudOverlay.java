package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.Locale;

public class StandHudOverlay
{
    //SNIPPET:36
    public static final IGuiOverlay STAND_HUD = (gui, poseStack, partialTick, width, height) ->
    {
        Minecraft mc = Minecraft.getInstance();
        // Der F3-Bildschirm nutzt dieselbe Ecke.
        if(!ClientStandData.getStandActive() || mc.options.hideGui || mc.options.renderDebug || mc.player == null) return;

        StandType type = StandType.byId(ClientStandData.getStandID());
        int x = width / 30;
        int y = height / 18;

        if(type.hasStandEntity())
        {
            // Gesicht und Hutschicht aus dem 64×64-Skin, auf 16 px vergrößert
            RenderSystem.enableBlend();
            RenderSystem.setShaderTexture(0, new ResourceLocation(MinecraftRequiem.MOD_ID,
                    "textures/entity/stand/" + type.name().toLowerCase(Locale.ROOT) + ".png"));
            GuiComponent.blit(poseStack, x, y + 1, 16, 16, 8, 8, 8, 8, 64, 64);
            GuiComponent.blit(poseStack, x, y + 1, 16, 16, 40, 8, 8, 8, 64, 64);
            x += 20;
        }

        mc.font.drawShadow(poseStack, type.getDisplayName(), x, y, 0xFFFFFF);

        int cost = type.getCost(); // aus der SERVER-Config, siehe oben
        if(cost > 0)
        {
            // Keulen wie in der Hungerleiste, grau, solange das Essen nicht reicht
            float shade = mc.player.getFoodData().getFoodLevel() >= cost ? 1f : 0.45f;
            RenderSystem.setShaderColor(shade, shade, shade, 1f);
            RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
            for(int i = 0; i < (cost + 1) / 2; i++)
            {
                boolean half = i * 2 + 1 == cost;
                GuiComponent.blit(poseStack, x + i * 8, y + 10, 16, 27, 9, 9, 256, 256);             // Umriss
                GuiComponent.blit(poseStack, x + i * 8, y + 10, half ? 61 : 52, 27, 9, 9, 256, 256); // ganze oder halbe Keule
            }
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    };
}
