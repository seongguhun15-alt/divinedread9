package com.divinedread.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/divinedread-common.toml */
public final class DreadConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue HOLLOW_GOD_ENABLED;
    public static final ForgeConfigSpec.IntValue MIN_MINUTES;
    public static final ForgeConfigSpec.IntValue MAX_MINUTES;
    public static final ForgeConfigSpec.BooleanValue IN_CREATIVE;
    public static final ForgeConfigSpec.BooleanValue BREAK_BLOCKS;
    public static final ForgeConfigSpec.BooleanValue DELETE_WORLD;
    public static final ForgeConfigSpec.BooleanValue CROSSES_ENABLED;
    public static final ForgeConfigSpec.IntValue CROSSES_MIN_MINUTES;
    public static final ForgeConfigSpec.IntValue CROSSES_MAX_MINUTES;
    public static final ForgeConfigSpec.BooleanValue CHOIR_ENABLED;
    public static final ForgeConfigSpec.IntValue CHOIR_MIN_MINUTES;
    public static final ForgeConfigSpec.IntValue CHOIR_MAX_MINUTES;
    public static final ForgeConfigSpec.BooleanValue OLD_TEXTURES;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("hollow_god");
        HOLLOW_GOD_ENABLED = b.comment("Приходит ли Пустой Бог сам (команды работают всегда).")
                .define("enabled", true);
        MIN_MINUTES = b.comment("Минимум минут игры в Верхнем мире между появлениями.")
                .defineInRange("min_minutes", 40, 1, 10000);
        MAX_MINUTES = b.comment("Максимум минут игры в Верхнем мире между появлениями.")
                .defineInRange("max_minutes", 90, 1, 10000);
        IN_CREATIVE = b.comment("Приходит ли он к игрокам в творческом режиме.")
                .define("in_creative", false);
        BREAK_BLOCKS = b.comment("Ломает ли он блоки на пути.")
                .define("break_blocks", true);
        b.pop();

        b.push("god_us");
        DELETE_WORLD = b.comment(
                        "Удалять одиночный мир, если Он поймал игрока в God Us.",
                        "ВНИМАНИЕ: мир удаляется безвозвратно. На сервере вместо этого игрок теряет инвентарь и умирает.")
                .define("delete_world", true);
        b.pop();

        b.push("events");
        CROSSES_ENABLED = b.comment("Кресты появляются рядом с игроком.").define("crosses", true);
        CROSSES_MIN_MINUTES = b.defineInRange("crosses_min_minutes", 8, 1, 10000);
        CROSSES_MAX_MINUTES = b.defineInRange("crosses_max_minutes", 20, 1, 10000);
        CHOIR_ENABLED = b.comment("Большой крест и хоровод из семи безликих, потом измерение Хора.").define("choir", true);
        CHOIR_MIN_MINUTES = b.defineInRange("choir_min_minutes", 60, 1, 10000);
        CHOIR_MAX_MINUTES = b.defineInRange("choir_max_minutes", 120, 1, 10000);
        b.pop();

        b.push("client");
        OLD_TEXTURES = b.comment("Включать старые текстуры Minecraft (Programmer Art) при запуске игры.")
                .define("old_textures", true);
        b.pop();
        SPEC = b.build();
    }

    private DreadConfig() {}
}
