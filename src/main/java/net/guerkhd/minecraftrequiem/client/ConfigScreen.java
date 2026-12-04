package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemClientConfig;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Explosion;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/**
 * The "Config" button in the mod list: one button per category, each opening a list of its settings.
 * Names and tooltips come from the lang keys config.minecraftrequiem.&lt;name&gt; and &lt;name&gt;.tooltip.
 * Changes are saved when the screen is left.
 */
public class ConfigScreen extends Screen
{
    private static final String KEY = "config." + MinecraftRequiem.MOD_ID + ".";

    private final Screen parent;
    @Nullable private final String category;
    @Nullable private OptionsList list;

    private ConfigScreen(Screen parent, @Nullable String category)
    {
        super(category == null ? Component.literal("Minecraft Requiem") : Component.translatable(KEY + category));
        this.parent = parent;
        this.category = category;
    }

    public static void register()
    {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent, null)));
    }

    @Override
    protected void init()
    {
        if(category == null)
        {
            String[] categories = {MinecraftRequiemCommonConfig.COSTS, MinecraftRequiemCommonConfig.KILLER_QUEEN, MinecraftRequiemCommonConfig.STANDS};
            for(int i = 0; i < categories.length; i++)
            {
                String name = categories[i];
                Component tooltip = Component.translatable(KEY + name + ".tooltip");
                addRenderableWidget(new Button(width / 2 - 155, 50 + i * 24, 310, 20, Component.translatable(KEY + name),
                        button -> minecraft.setScreen(new ConfigScreen(this, name)),
                        (button, poseStack, mouseX, mouseY) -> renderTooltip(poseStack, font.split(tooltip, 200), mouseX, mouseY)));
            }
        }
        else
        {
            list = new OptionsList(minecraft, width, height, 32, height - 32, 25);
            for(OptionInstance<?> option : options(category)) list.addBig(option);
            addWidget(list);
        }

        addRenderableWidget(new Button(width / 2 - 100, height - 27, 200, 20, CommonComponents.GUI_DONE, button -> onClose()));
    }

    private static OptionInstance<?>[] options(String category)
    {
        return switch(category)
        {
            case MinecraftRequiemCommonConfig.COSTS -> new OptionInstance<?>[] {
                    intOption("abilityCooldown", MinecraftRequiemCommonConfig.ABILITY_COOLDOWN, 0, 1200),
                    intOption("theWorldCost", MinecraftRequiemCommonConfig.THE_WORLD_COST, 0, 20),
                    intOption("d4cCost", MinecraftRequiemCommonConfig.D4C_COST, 0, 20),
                    intOption("fireballCost", MinecraftRequiemCommonConfig.MAGICIANS_RED_COST, 0, 20),
                    intOption("cMoonCost", MinecraftRequiemCommonConfig.C_MOON_COST, 0, 20),
                    intOption("weatherReportCost", MinecraftRequiemCommonConfig.WEATHER_REPORT_COST, 0, 20),
                    intOption("act3Cost", MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST, 0, 20),
                    intOption("bombCost", MinecraftRequiemCommonConfig.KILLER_QUEEN_COST, 0, 20),
                    intOption("epitaphCost", MinecraftRequiemCommonConfig.KING_CRIMSON_COST, 0, 20),
                    intOption("greenDayCost", MinecraftRequiemCommonConfig.GREEN_DAY_COST, 0, 20)};
            case MinecraftRequiemCommonConfig.KILLER_QUEEN -> new OptionInstance<?>[] {
                    blockDamageOption("firstBombBlockDamage", MinecraftRequiemCommonConfig.BOMB_DESTRUCTION),
                    blockDamageOption("secondBombBlockDamage", MinecraftRequiemCommonConfig.HEART_ATTACK_DESTRUCTION)};
            default -> new OptionInstance<?>[] {
                    OptionInstance.createBoolean(KEY + "onlyStandUsersSeeStands", tooltip("onlyStandUsersSeeStands"),
                            MinecraftRequiemCommonConfig.ONLY_STAND_USERS_SEE_STANDS.get(), MinecraftRequiemCommonConfig.ONLY_STAND_USERS_SEE_STANDS::set),
                    // In tenths, so the slider moves in steps of 0.1.
                    new OptionInstance<>(KEY + "standOpacity", tooltip("standOpacity"),
                            (caption, tenths) -> Options.genericValueLabel(caption, Component.literal(String.valueOf(tenths / 10.0))),
                            new OptionInstance.IntRange(1, 10), (int) Math.round(MinecraftRequiemClientConfig.STAND_OPACITY.get() * 10),
                            tenths -> MinecraftRequiemClientConfig.STAND_OPACITY.set(tenths / 10.0))};
        };
    }

    private static OptionInstance<Integer> intOption(String name, ForgeConfigSpec.IntValue value, int min, int max)
    {
        return new OptionInstance<>(KEY + name, tooltip(name),
                (caption, number) -> Options.genericValueLabel(caption, Component.literal(number.toString())),
                new OptionInstance.IntRange(min, max), value.get(), value::set);
    }

    private static OptionInstance<Explosion.BlockInteraction> blockDamageOption(String name, ForgeConfigSpec.EnumValue<Explosion.BlockInteraction> value)
    {
        return new OptionInstance<>(KEY + name, tooltip(name),
                // A cycle button puts the caption in front by itself.
                (caption, interaction) -> Component.literal(interaction.name()),
                new OptionInstance.Enum<>(Arrays.asList(Explosion.BlockInteraction.values()),
                        Codec.STRING.xmap(Explosion.BlockInteraction::valueOf, Explosion.BlockInteraction::name)),
                value.get(), value::set);
    }

    private static <T> OptionInstance.TooltipSupplierFactory<T> tooltip(String name)
    {
        return OptionInstance.cachedConstantTooltip(Component.translatable(KEY + name + ".tooltip"));
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick)
    {
        renderBackground(poseStack);
        if(list != null) list.render(poseStack, mouseX, mouseY, partialTick);
        drawCenteredString(poseStack, font, title, width / 2, 15, 0xFFFFFF);
        super.render(poseStack, mouseX, mouseY, partialTick);

        if(list != null)
        {
            List<FormattedCharSequence> tooltip = OptionsSubScreen.tooltipAt(list, mouseX, mouseY);
            renderTooltip(poseStack, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public void onClose()
    {
        if(category != null)
        {
            MinecraftRequiemCommonConfig.SPEC.save();
            MinecraftRequiemClientConfig.SPEC.save();
        }
        minecraft.setScreen(parent);
    }
}
