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
    public static final ForgeConfigSpec.IntValue TRIAL_SECONDS;
    public static final ForgeConfigSpec.BooleanValue DELETE_WORLD;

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
        TRIAL_SECONDS = b.comment("Сколько секунд даётся на поиск выхода (по умолчанию 2:50).")
                .defineInRange("trial_seconds", 170, 10, 3600);
        DELETE_WORLD = b.comment(
                        "Удалять одиночный мир, если Он поймал игрока в God Us.",
                        "ВНИМАНИЕ: мир удаляется безвозвратно. На сервере вместо этого игрок теряет инвентарь и умирает.")
                .define("delete_world", true);
        b.pop();
        SPEC = b.build();
    }

    private DreadConfig() {}
}
