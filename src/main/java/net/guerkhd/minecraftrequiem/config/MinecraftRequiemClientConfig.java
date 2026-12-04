package net.guerkhd.minecraftrequiem.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * config/minecraftrequiem-client.toml: how this client draws stands.
 */
public class MinecraftRequiemClientConfig
{
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue STAND_OPACITY;

    static
    {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("How stands are shown").push(MinecraftRequiemCommonConfig.STANDS);
        STAND_OPACITY = builder.comment("How solid stands are drawn. 1.0 = solid.")
                .defineInRange("standOpacity", 0.5, 0.1, 1.0);
        builder.pop();

        SPEC = builder.build();
    }
}
