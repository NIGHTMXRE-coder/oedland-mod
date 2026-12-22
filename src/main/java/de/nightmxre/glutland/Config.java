package de.nightmxre.glutland;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue RADIATION;
    public static final ForgeConfigSpec.IntValue CELL_MINUTES;
    public static final ForgeConfigSpec.DoubleValue FOCUS_BONUS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        RADIATION = b.defineInRange("radiationMultiplier", 1.0, 0.0, 10.0);
        CELL_MINUTES = b.defineInRange("fusionCellMinutes", 20, 1, 600);
        FOCUS_BONUS = b.defineInRange("focusDamageBonus", 0.5, 0.0, 5.0);
        SPEC = b.build();
    }
}
