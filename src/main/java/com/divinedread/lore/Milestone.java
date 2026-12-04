package com.divinedread.lore;

/**
 * Вехи прогресса. Каждая открывает одну страницу Священной книги
 * (страницы 0 и 1 открыты всегда, веха N открывает страницу 2 + N).
 */
public enum Milestone {
    ALTAR_LIT,
    CRUCIFIX,
    THORN_CROWN,
    HALLS,
    FALSE_GOD_SEEN,
    FALSE_GOD_SLAIN,
    /** Пустой Бог посмотрел на игрока. */
    HOLLOW_GOD,
    /** Игрок нашёл выход из God Us. */
    GOD_US_ESCAPED;

    public static final int ALWAYS_OPEN_PAGES = 2;
    public static final int TOTAL_PAGES = ALWAYS_OPEN_PAGES + values().length;

    public int bit() {
        return 1 << ordinal();
    }

    public int page() {
        return ALWAYS_OPEN_PAGES + ordinal();
    }
}
