package net.guerkhd.minecraftrequiem.event;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.client.*;
import net.guerkhd.minecraftrequiem.entity.ModEntities;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.AbilityC2SPacket;
import net.guerkhd.minecraftrequiem.networking.packet.StandC2SPacket;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.guerkhd.minecraftrequiem.util.KeyBinding;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

public class ClientEvents
{
    @Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents
    {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event)
        {
            if(KeyBinding.SUMMONING_KEY.consumeClick())
            {
                ModMessages.sendToServer(new StandC2SPacket());
            }
            else if(KeyBinding.ABILITY_KEY.consumeClick() && ClientStandData.getStandActive())
            {
                ModMessages.sendToServer(new AbilityC2SPacket());
            }
        }

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event)
        {
            // C-Moon: climb walls.
            if(event.phase == TickEvent.Phase.END && event.player == Minecraft.getInstance().player
                    && ClientStandData.getStandType() == StandType.C_MOON && ClientStandData.getStandActive()
                    && event.player.horizontalCollision)
            {
                Vec3 motion = event.player.getDeltaMovement();
                event.player.setDeltaMovement(motion.x, 0.2, motion.z);
            }
        }

        /**
         * Food Leech, like the attack damage line above it: " 1 Food Leech" in dark green after " 1.6 Attack Speed".
         */
        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event)
        {
            if(!ModItems.hasFoodLeech(event.getItemStack())) return;

            List<Component> tooltips = event.getToolTip();
            TextColor darkGreen = TextColor.fromLegacyFormat(ChatFormatting.DARK_GREEN);
            TextColor blue = TextColor.fromLegacyFormat(ChatFormatting.BLUE);
            int lastAttribute = -1;
            for(int i = 0; i < tooltips.size(); i++)
            {
                TextColor color = tooltips.get(i).getStyle().getColor();
                if(darkGreen.equals(color) || blue.equals(color)) lastAttribute = i;
            }

            Component line = Component.literal(" ").append(Component.translatable("attribute.modifier.equals.0", ModItems.GUERK_FOOD_LEECH,
                    Component.translatable("attribute.name.minecraftrequiem.food_leech"))).withStyle(ChatFormatting.DARK_GREEN);
            tooltips.add(lastAttribute >= 0 ? lastAttribute + 1 : tooltips.size(), line);
        }
    }

    @Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents
    {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event)
        {
            event.register(KeyBinding.SUMMONING_KEY);
            event.register(KeyBinding.ABILITY_KEY);
        }

        @SubscribeEvent
        public static void registerGuiOverlays(RegisterGuiOverlaysEvent event)
        {
            event.registerAboveAll("stand", StandHudOverlay.STAND_HUD);
        }

        @SubscribeEvent
        public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event)
        {
            event.registerLayerDefinition(StandModel.BASE, StandModel::base);
            event.registerLayerDefinition(StandModel.D4C, StandModel::d4c);
            event.registerLayerDefinition(StandModel.KILLER_QUEEN, StandModel::killerQueen);
            event.registerLayerDefinition(StandModel.MAGICIANS_RED, StandModel::magiciansRed);
            event.registerLayerDefinition(HighwayToHellModel.LAYER, HighwayToHellModel::createLayer);
            event.registerLayerDefinition(SheerHeartAttackModel.LAYER, SheerHeartAttackModel::createLayer);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
        {
            for(var stand : ModEntities.STANDS.values()) event.registerEntityRenderer(stand.get(), StandRenderer::new);
            event.registerEntityRenderer(ModEntities.SHEER_HEART_ATTACK.get(), SheerHeartAttackRenderer::new);
        }
    }
}
