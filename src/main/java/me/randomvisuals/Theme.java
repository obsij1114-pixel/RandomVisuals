package me.randomvisuals;

public record Theme(String name, int bg, int row, int accent, int text, int sub) {
    public static final Theme[] ALL = {
        // Dark
        new Theme("Midnight Violet", 0xE0121018, 0xFF1D1928, 0xFF9D7CFF, 0xFFFFFFFF, 0xFFA59DBB),
        new Theme("Deep Ocean",      0xE00C141C, 0xFF14222F, 0xFF35B6FF, 0xFFFFFFFF, 0xFF8FA9BD),
        new Theme("Crimson Night",   0xE0170E11, 0xFF27171C, 0xFFFF4D6A, 0xFFFFFFFF, 0xFFB99AA1),
        new Theme("Emerald Coal",    0xE00E1412, 0xFF17231F, 0xFF3DDC97, 0xFFFFFFFF, 0xFF93B1A5),
        new Theme("Amber Graphite",  0xE0151412, 0xFF24221D, 0xFFFFB23F, 0xFFFFFFFF, 0xFFB5AD9C),
        // Light
        new Theme("Snow Blue",       0xE8F4F7FB, 0xFFE3EAF4, 0xFF2F6FE4, 0xFF17202E, 0xFF5B6778),
        new Theme("Sakura",          0xE8FFF4F7, 0xFFFBE3EA, 0xFFD6477A, 0xFF2E1A21, 0xFF7C5A65),
        new Theme("Mint Cream",      0xE8F3FBF7, 0xFFDFF3EA, 0xFF0F9D6B, 0xFF132720, 0xFF52706A),
        new Theme("Lavender",        0xE8F7F4FF, 0xFFEAE3FB, 0xFF7550D8, 0xFF211A33, 0xFF665C80),
        new Theme("Peach Sand",      0xE8FFF7F0, 0xFFFCE8D9, 0xFFD9661F, 0xFF33200F, 0xFF7F6450)
    };

    // Selected indexes: HUD, menu, PvP elements
    public static int hud = 0, gui = 0, pvp = 2;

    public static Theme hud() { return ALL[Math.floorMod(hud, ALL.length)]; }
    public static Theme gui() { return ALL[Math.floorMod(gui, ALL.length)]; }
    public static Theme pvp() { return ALL[Math.floorMod(pvp, ALL.length)]; }
}
