package net.guerkhd.minecraftrequiem.event;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.client.StandHudOverlay;
import net.guerkhd.minecraftrequiem.compat.TinkersCompat;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.AbilityC2SPacket;
import net.guerkhd.minecraftrequiem.networking.packet.StandC2SPacket;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.guerkhd.minecraftrequiem.util.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@SideOnly(Side.CLIENT)
public class ClientEvents
{
    /** FML event bus (input, ticks and the config screen). */
    public static class ClientFmlEvents
    {
        @SubscribeEvent
        public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event)
        {
            if(event.modID.equals(MinecraftRequiem.MOD_ID)) MinecraftRequiemCommonConfig.sync();
        }

        @SubscribeEvent
        public void onKeyInput(InputEvent.KeyInputEvent event)
        {
            if(KeyBinding.SUMMONING_KEY.isPressed())
            {
                ModMessages.sendToServer(new StandC2SPacket());
            }
            else if(KeyBinding.ABILITY_KEY.isPressed() && ClientStandData.getStandActive())
            {
                ModMessages.sendToServer(new AbilityC2SPacket());
            }
        }

        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event)
        {
            // C-Moon: climb walls.
            if(event.phase == TickEvent.Phase.END && event.player == Minecraft.getMinecraft().thePlayer
                    && StandType.byId(ClientStandData.getStandID()) == StandType.C_MOON && ClientStandData.getStandActive()
                    && event.player.isCollidedHorizontally)
            {
                event.player.motionY = 0.2;
            }
        }
    }

    /** Forge event bus (rendering and tooltips). */
    public static class ClientForgeEvents
    {
        @SubscribeEvent
        public void onRenderOverlay(RenderGameOverlayEvent.Post event)
        {
            if(event.type == RenderGameOverlayEvent.ElementType.ALL) StandHudOverlay.render(event.resolution);
        }

        @SubscribeEvent
        public void onTextureStitch(TextureStitchEvent.Pre event)
        {
            // Block texture atlas: textures for the molten Guerk fluid (Tinkers' Construct).
            if(event.map.getTextureType() == 0) TinkersCompat.registerFluidIcons(event.map);
        }

        @SubscribeEvent
        public void onTooltip(ItemTooltipEvent event)
        {
            List<String> tooltips = event.toolTip;
            ItemStack stack = event.itemStack;

            if(!ModItems.hasFoodLeech(stack)) return;

            String line = foodLeechLine();

            // Put it right after the last attribute line (they are blue).
            int lastAttribute = -1;
            for(int i = 0; i < tooltips.size(); i++)
            {
                if(tooltips.get(i).startsWith(EnumChatFormatting.BLUE.toString())) lastAttribute = i;
            }

            if(lastAttribute >= 0)
            {
                tooltips.add(lastAttribute + 1, line);
            }
            else
            {
                // No attributes yet (the hoe): start the attribute block like vanilla, with an empty line.
                int index = Math.min(1, tooltips.size());
                tooltips.add(index, line);
                tooltips.add(index, "");
            }
        }

        /**
         * Same format as the vanilla attribute lines, e.g. "+5 Attack Damage".
         */
        private static String foodLeechLine()
        {
            return EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("attribute.modifier.plus.0",
                    String.valueOf(ModItems.GUERK_FOOD_LEECH), StatCollector.translateToLocal("attribute.name.minecraftrequiem.foodLeech"));
        }
    }
}
