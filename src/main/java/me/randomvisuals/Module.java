package me.randomvisuals;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public static final List<Module> ALL = new ArrayList<>();

    public final String name, category;
    public boolean enabled;
    public int bind = -1;
    public String[] modes;
    public int mode;
    // HUD elements only
    public boolean movable;
    public int x, y, w, h;
    public float scale = 1f;

    private Module(String name, String category, boolean enabled) {
        this.name = name;
        this.category = category;
        this.enabled = enabled;
        ALL.add(this);
    }

    private static Module of(String category, String name, boolean on) {
        return new Module(name, category, on);
    }

    private static Module hud(String category, String name, boolean on, int x, int y) {
        Module m = new Module(name, category, on);
        m.movable = true;
        m.x = x;
        m.y = y;
        return m;
    }

    private Module modes(String... names) {
        modes = names;
        return this;
    }

    public String modeName() {
        return modes == null ? "" : modes[Math.floorMod(mode, modes.length)];
    }

    public void toggle() {
        enabled = !enabled;
        Tweaks.toggled(this);
        if (this == MAX_FPS) {
            for (Module m : ALL) {
                if (m != this && m.category.equals("Optimize") && m.enabled != enabled) m.toggle();
            }
        }
    }

    public static final Module
        WATERMARK   = hud("HUD", "Watermark", true, 6, 6).modes("Full", "Short"),
        INFO        = hud("HUD", "FPS and Info", true, 6, 24),
        KEYBINDS    = hud("HUD", "Keybinds", true, 6, 66),
        EFFECTS     = hud("HUD", "Potions", true, 6, 100),
        ARMOR       = hud("HUD", "Armor Status", true, 6, 134),
        INVENTORY   = hud("HUD", "Inventory", true, 250, 6),
        KEYS        = hud("HUD", "Keystrokes", false, 6, 170),
        COMPASS     = hud("HUD", "Direction", false, 160, 6),

        TARGET      = hud("PvP", "TargetHUD", true, 230, 150),
        COOLDOWNS   = hud("PvP", "Cooldowns", true, 100, 100),
        ITEMS       = hud("PvP", "Item Counter", true, 100, 170),
        CPS         = hud("PvP", "CPS", true, 80, 66),
        COMBO       = hud("PvP", "Combo", true, 80, 84),
        CROSSHAIR   = of("PvP", "Crosshair", false).modes("Cross", "Dot", "Circle", "T-Shape", "Square"),
        HIT_SOUND   = of("PvP", "Hit Sound", true),
        SPRINT      = of("PvP", "Toggle Sprint", false),
        LOW_HP      = of("PvP", "Low HP Alert", true),

        FOOD        = hud("PvE", "Food and Saturation", false, 160, 24),
        WORLD       = hud("PvE", "Light and Biome", false, 160, 50),
        DEATH       = hud("PvE", "Death Point", true, 160, 80),
        DURABILITY  = of("PvE", "Durability Alert", true),

        ZOOM        = of("Graphics", "Zoom (C)", true),
        FULLBRIGHT  = of("Graphics", "Full Bright", false),
        NO_SHAKE    = of("Graphics", "No Hurt Shake", false),
        NO_BOBBING  = of("Graphics", "No View Bobbing", false),
        PARTICLES   = of("Graphics", "Hit Particles", true).modes("Stars", "Crit", "Hearts", "Flame", "Magic"),
        JUMP        = of("Graphics", "Jump Circles", true).modes("Single", "Double"),
        TRAILS      = of("Graphics", "Trails", false).modes("Line", "Ribbon"),
        CHINA_HAT   = of("Graphics", "China Hat", false).modes("Theme", "Rainbow"),
        LOW_FIRE    = of("Graphics", "Low Fire", true).modes("Low", "Lowest"),
        LOW_SHIELD  = of("Graphics", "Low Shield", true).modes("Low", "Lowest"),

        ASPECT      = of("Screen", "Aspect Ratio", false).modes("4:3", "16:10", "21:9"),
        HAND        = of("Screen", "Custom Hand", false).modes("Far", "Side", "Low"),
        HIT_COLOR   = of("Screen", "Hit Color", false).modes("Theme", "Green", "Blue", "White"),
        SCOPE       = of("Screen", "Scope Overlay", false),

        MAX_FPS     = of("Optimize", "Max FPS (all)", false),

        TIME        = of("World", "Custom Time", false).modes("Day", "Noon", "Sunset", "Night", "Midnight"),
        WEATHER     = of("World", "Custom Weather", false).modes("Clear", "Rain", "Thunder"),

        NO_SHADOWS  = of("Optimize", "No Entity Shadows", false),
        NO_CLOUDS   = of("Optimize", "No Clouds", false),
        SHORT_VIEW  = of("Optimize", "Render Distance 8", false),
        SHORT_ENT   = of("Optimize", "Near Entities Only", false),
        NO_BLEND    = of("Optimize", "No Biome Blend", false),
        NO_VSYNC    = of("Optimize", "Disable VSync", false);
}
