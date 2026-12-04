package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.guerkhd.minecraftrequiem.stand.StandAbilities;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.Random;

/**
 * The stand HUD. While a stand is summoned: its head (Highway to Hell: its icon), its name and what the ability key costs,
 * in the top left corner.
 * Right after an arrow gave a stand: a menacing "go go go" in the middle of the screen.
 * Both replace chat messages.
 */
public class StandHudOverlay
{
    private static final int HEAD_SIZE = 16;     // the 8x8 face of the skin, doubled
    private static final int STAND_ICON_UV = 48; // Highway to Hell: a 16x16 icon in the bottom right corner of its texture
    private static final int ICON_SIZE = 9;      // vanilla hunger and heart icons
    private static final long FAILED_FLASH_MS = 1000;

    private static final String GO = "ゴ"; // katakana GO, the sound effect from the series
    private static final int GO_COUNT = 3;
    private static final float GO_SCALE = 4f;
    private static final long GO_DELAY_MS = 200;   // between the characters
    private static final long GO_FADE_IN_MS = 150;
    private static final long GO_FADE_OUT_MS = 800;
    private static final long GO_MS = 3000;
    private static final float OUTLINE_WIDTH = 0.35f; // in font pixels, before scaling
    private static final int[][] OUTLINE = {{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}};

    private static final Random SHAKE = new Random();

    public static final IGuiOverlay STAND_HUD = (gui, poseStack, partialTick, width, height) ->
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.options.hideGui || mc.player == null) return;

        long now = System.currentTimeMillis();
        // The F3 screen uses the same corner.
        if(ClientStandData.getStandActive() && !mc.options.renderDebug) renderStand(mc, poseStack, width, height, now);
        renderAwakening(mc, poseStack, width, height, now);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    };

    private static void renderStand(Minecraft mc, PoseStack poseStack, int width, int height, long now)
    {
        int x = width / 30;
        int y = height / 18;
        StandType standType = ClientStandData.getStandType();

        int textX = x;
        if(standType.hasStandEntity())
        {
            drawHead(poseStack, standType, x, y + 1);
            textX += HEAD_SIZE + 4;
        }

        mc.font.drawShadow(poseStack, Component.literal(standType.getHudName()).withStyle(standType.getColor()), textX, y, 0xFFFFFF);

        if(standType == StandType.HIGHWAY_TO_HELL)
        {
            drawDamage(mc, poseStack, textX, y + 10, StandAbilities.highwayToHellDamage(mc.player));
            return;
        }

        int cost = standType.getCost(ClientStandData.getCosts(), mc.player.level.dimension());
        if(cost > 0) drawCost(mc, poseStack, textX, y + 10, cost, now);
    }

    /**
     * The face of the skin with the hat layer on top, like the player heads in the tab list.
     * Highway to Hell has no face; its texture has an icon of the whole stand instead.
     */
    private static void drawHead(PoseStack poseStack, StandType standType, int x, int y)
    {
        RenderSystem.setShaderTexture(0, standType.getSkin());
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if(standType.isHumanoid())
        {
            GuiComponent.blit(poseStack, x, y, HEAD_SIZE, HEAD_SIZE, 8, 8, 8, 8, 64, 64);  // face
            GuiComponent.blit(poseStack, x, y, HEAD_SIZE, HEAD_SIZE, 40, 8, 8, 8, 64, 64); // hat layer
        }
        else
        {
            GuiComponent.blit(poseStack, x, y, HEAD_SIZE, HEAD_SIZE, STAND_ICON_UV, STAND_ICON_UV, HEAD_SIZE, HEAD_SIZE, 64, 64);
        }
    }

    /**
     * Highway to Hell costs health, not food: the damage the ability deals to its user (and to the target) as hearts,
     * like the health bar. Armor and Resistance soften the user's share, the target always gets all of it.
     * Black (withered) hearts if the hit would kill the user.
     */
    private static void drawDamage(Minecraft mc, PoseStack poseStack, int x, int y, float damage)
    {
        int points = Mth.ceil(damage);
        boolean lethal = !mc.player.getAbilities().invulnerable && damage >= mc.player.getHealth() + mc.player.getAbsorptionAmount();
        int heart = lethal ? 124 : 52; // full heart; the half heart is right of it

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
        int hearts = (points + 1) / 2;
        for(int i = 0; i < hearts; i++)
        {
            int iconX = x + i * 8;
            boolean half = i * 2 + 1 == points;
            GuiComponent.blit(poseStack, iconX, y, 16, 0, ICON_SIZE, ICON_SIZE, 256, 256);                        // outline
            GuiComponent.blit(poseStack, iconX, y, half ? heart + 9 : heart, 0, ICON_SIZE, ICON_SIZE, 256, 256);  // full or half heart
        }
    }

    /**
     * The cost as hunger shanks, like the hunger bar: grey while there isn't enough food,
     * shaking and flashing red for a second after the ability failed for that reason.
     */
    private static void drawCost(Minecraft mc, PoseStack poseStack, int x, int y, int cost, long now)
    {
        boolean affordable = mc.player.getFoodData().getFoodLevel() >= cost;
        long sinceFailed = now - ClientStandData.getAbilityFailedAt();
        boolean failed = ClientStandData.getAbilityFailedAt() != 0 && sinceFailed >= 0 && sinceFailed < FAILED_FLASH_MS;
        boolean red = failed && (sinceFailed / 125) % 2 == 0;

        if(red) RenderSystem.setShaderColor(1f, 0.3f, 0.3f, 1f);
        else if(!affordable) RenderSystem.setShaderColor(0.45f, 0.45f, 0.45f, 1f);
        else RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
        SHAKE.setSeed(now / 50);
        int shanks = (cost + 1) / 2;
        for(int i = 0; i < shanks; i++)
        {
            int iconX = x + i * 8;
            int iconY = y + (failed ? SHAKE.nextInt(3) - 1 : 0);
            boolean half = i * 2 + 1 == cost;
            GuiComponent.blit(poseStack, iconX, iconY, 16, 27, ICON_SIZE, ICON_SIZE, 256, 256);               // outline
            GuiComponent.blit(poseStack, iconX, iconY, half ? 61 : 52, 27, ICON_SIZE, ICON_SIZE, 256, 256);  // full or half shank
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    /**
     * Three big GO, one after another, slightly trembling, in the new stand's color. It doesn't say which stand it is;
     * that shows once it's summoned.
     */
    private static void renderAwakening(Minecraft mc, PoseStack poseStack, int width, int height, long now)
    {
        long awakenedAt = ClientStandData.getAwakenedAt();
        long since = now - awakenedAt;
        if(awakenedAt == 0 || since < 0 || since > GO_MS) return;

        Font font = mc.font;
        Integer standColor = ClientStandData.getStandType().getColor().getColor();
        int color = standColor != null ? standColor : 0xFFFFFF;
        float glyphWidth = font.width(GO) * GO_SCALE;
        float step = glyphWidth + 4;
        float centerX = width / 2f;
        float centerY = height / 2f - 12;
        float fadeOut = Math.min(1f, (GO_MS - since) / (float) GO_FADE_OUT_MS);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        SHAKE.setSeed(now / 60);
        for(int i = 0; i < GO_COUNT; i++)
        {
            long shown = since - i * GO_DELAY_MS;
            float alpha = Math.min(1f, shown / (float) GO_FADE_IN_MS) * fadeOut;
            if(shown < 0 || alpha < 0.05f) continue;

            // Left to right and a little downwards, like in the manga.
            float px = centerX + (i - (GO_COUNT - 1) / 2f) * step - glyphWidth / 2 + SHAKE.nextInt(3) - 1;
            float py = centerY + (i - (GO_COUNT - 1) / 2f) * 8 - 4 * GO_SCALE + SHAKE.nextInt(3) - 1;

            poseStack.pushPose();
            poseStack.translate(px, py, 0);
            poseStack.scale(GO_SCALE, GO_SCALE, 1f);
            // Not bold and no font shadow: scaled up, both would smear the glyph. A thin dark outline instead.
            int outline = (int) (alpha * 0.7f * 255) << 24;
            for(int[] offset : OUTLINE)
            {
                font.draw(poseStack, GO, offset[0] * OUTLINE_WIDTH, offset[1] * OUTLINE_WIDTH, outline);
            }
            font.draw(poseStack, GO, 0, 0, ((int) (alpha * 255) << 24) | color);
            poseStack.popPose();
        }
    }
}
