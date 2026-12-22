package com.lamplighter;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ALLOW_EXTINGUISH_TORCHES = BUILDER
            .comment("Позволять Свеченосцу гасить обычные факелы игрока (превращать их в огарки).")
            .define("allowExtinguishTorches", true);

    public static final ForgeConfigSpec.IntValue EXTINGUISH_RADIUS = BUILDER
            .comment("Радиус поиска факелов для гашения (в блоках).")
            .defineInRange("extinguishRadius", 10, 3, 24);

    public static final ForgeConfigSpec.BooleanValue ALLOW_FALSE_LANTERNS = BUILDER
            .comment("Позволять Свеченосцу оставлять Ложные фонари в пещерах как приманки.")
            .define("allowFalseLanterns", true);

    public static final ForgeConfigSpec.IntValue BELL_STUN_TICKS = BUILDER
            .comment("Длительность оглушения Свеченосца от Звонка шахтёра (20 тиков = 1 сек).")
            .defineInRange("bellStunTicks", 120, 40, 400);

    public static final ForgeConfigSpec.IntValue SALT_TORCH_SAFE_RADIUS = BUILDER
            .comment("Радиус защиты Соляного факела, в который Свеченосец не заходит.")
            .defineInRange("saltTorchSafeRadius", 7, 3, 16);

    public static final ForgeConfigSpec.DoubleValue STOLEN_LIGHT_SPEED_BONUS = BUILDER
            .comment("Бонус к скорости охоты за каждый погашенный факел.")
            .defineInRange("stolenLightSpeedBonus", 0.025D, 0.0D, 0.1D);

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
