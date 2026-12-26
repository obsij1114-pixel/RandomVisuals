package me.randomvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    public static double[] deathPos;
    private static LivingEntity target;
    private static long targetTime;
    private static float shownRatio = 1f;

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }

    public static String keyName(int code) {
        return InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString();
    }

    public static void render(DrawContext c, boolean editing) {
        MinecraftClient mc = mc();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        for (Module m : Module.ALL) {
            if (!m.enabled || !m.movable) continue;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate((float) m.x, (float) m.y);
            c.getMatrices().scale(m.scale, m.scale);
            draw(c, m, editing);
            c.getMatrices().popMatrix();
        }
        overlays(c);
    }

    /** Rectangle with rounded corners. */
    public static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        c.fill(x, y + 3, x + w, y + h - 3, color);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    private static void panel(DrawContext c, Theme t, Module m, int w, int h) {
        m.w = w;
        m.h = h;
        round(c, 0, 0, w, h, t.bg());
        c.fill(0, 4, 2, h - 4, t.accent());
    }

    private static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(mc().textRenderer, s, x, y, color, false);
    }

    /** A panel with a title and a list of lines. */
    private static void list(DrawContext c, Theme t, Module m, String title, List<String> lines) {
        TextRenderer font = mc().textRenderer;
        int w = title == null ? 0 : font.getWidth(title);
        for (String s : lines) w = Math.max(w, font.getWidth(s));
        int head = title == null ? 0 : 11;
        panel(c, t, m, w + 12, head + lines.size() * 11 + 5);
        if (title != null) text(c, title, 6, 4, t.accent());
        for (int i = 0; i < lines.size(); i++) text(c, lines.get(i), 6, 4 + head + i * 11, t.text());
    }

    private static void item(DrawContext c, ItemStack stack, int x, int y) {
        c.drawItem(stack, x, y);
        c.drawStackOverlay(mc().textRenderer, stack, x, y);
    }

    private static void draw(DrawContext c, Module m, boolean editing) {
        MinecraftClient mc = mc();
        Theme t = m.category.equals("PvP") ? Theme.pvp() : Theme.hud();
        m.w = 0;
        m.h = 0;

        if (m == Module.WATERMARK) {
            String brand = "RandomVisuals";
            String rest = Module.WATERMARK.mode == 1 ? ""
                    : "  |  " + mc.getSession().getUsername() + "  |  " + mc.getCurrentFps() + " fps";
            int bw = mc.textRenderer.getWidth(brand);
            panel(c, t, m, bw + mc.textRenderer.getWidth(rest) + 16, 17);
            text(c, brand, 8, 5, t.accent());
            text(c, rest, 8 + bw, 5, t.text());
        } else if (m == Module.INFO) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null
                    : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            list(c, t, m, null, List.of(
                    "FPS: " + mc.getCurrentFps(),
                    "Ping: " + (e == null ? 0 : e.getLatency()) + " ms",
                    "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ()));
        } else if (m == Module.KEYBINDS) {
            List<String> lines = new ArrayList<>();
            for (Module other : Module.ALL) {
                if (other.bind >= 0) {
                    lines.add(other.name + " [" + keyName(other.bind) + "]" + (other.enabled ? " on" : " off"));
                }
            }
            if (!lines.isEmpty() || editing) list(c, t, m, "Keybinds", lines);
        } else if (m == Module.EFFECTS) {
            List<StatusEffectInstance> effects = new ArrayList<>();
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                if (!Tweaks.isFullBright(e)) effects.add(e);
            }
            if (effects.isEmpty() && !editing) return;
            panel(c, t, m, 140, 17 + effects.size() * 12);
            text(c, "Potions", 8, 5, t.accent());
            for (int i = 0; i < effects.size(); i++) {
                StatusEffectInstance e = effects.get(i);
                int y = 17 + i * 12;
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "**:**" : String.format("%d:%02d", sec / 60, sec % 60);
                String name = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1);
                c.fill(8, y + 1, 13, y + 6, 0xFF000000 | e.getEffectType().value().getColor());
                text(c, mc.textRenderer.trimToWidth(name, 90), 17, y, t.text());
                text(c, time, 134 - mc.textRenderer.getWidth(time), y, !e.isInfinite() && sec < 10 ? 0xFFFF5555 : t.sub());
            }
        } else if (m == Module.ARMOR) {
            panel(c, t, m, 80, 30);
            for (int i = 0; i < ARMOR.length; i++) {
                ItemStack s = mc.player.getEquippedStack(ARMOR[i]);
                item(c, s, 4 + i * 19, 2);
                if (s.isDamageable()) {
                    int bar = 16 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
                    c.fill(4 + i * 19, 18, 20 + i * 19, 19, t.row());
                    c.fill(4 + i * 19, 18, 4 + i * 19 + bar, 19, t.accent());
                    int percent = (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage();
                    text(c, String.valueOf(percent), 4 + i * 19, 20, percent < 20 ? 0xFFFF5555 : t.sub());
                }
            }
        } else if (m == Module.INVENTORY) {
            panel(c, t, m, 9 * 18 + 6, 3 * 18 + 6);
            for (int slot = 9; slot < 36; slot++) {
                int i = slot - 9;
                item(c, mc.player.getInventory().getStack(slot), 4 + (i % 9) * 18, 4 + (i / 9) * 18);
            }
        } else if (m == Module.KEYS) {
            m.w = 62;
            m.h = 76;
            key(c, t, "W", mc.options.forwardKey, 21, 0, 20);
            key(c, t, "A", mc.options.leftKey, 0, 21, 20);
            key(c, t, "S", mc.options.backKey, 21, 21, 20);
            key(c, t, "D", mc.options.rightKey, 42, 21, 20);
            key(c, t, "LMB", mc.options.attackKey, 0, 42, 30);
            key(c, t, "RMB", mc.options.useKey, 32, 42, 30);
            round(c, 0, 63, 62, 13, mc.options.jumpKey.isPressed() ? t.accent() : t.bg());
            c.fill(19, 69, 43, 70, t.text());
        } else if (m == Module.COMPASS) {
            list(c, t, m, null, List.of("Facing: " + mc.player.getHorizontalFacing().asString()));
        } else if (m == Module.TARGET) {
            target(c, t, m, editing);
        } else if (m == Module.COOLDOWNS) {
            cooldowns(c, t, m, editing);
        } else if (m == Module.ITEMS) {
            Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_PEARL};
            panel(c, t, m, 50, items.length * 18 + 4);
            for (int i = 0; i < items.length; i++) {
                int count = 0;
                for (int s = 0; s < mc.player.getInventory().size(); s++) {
                    ItemStack stack = mc.player.getInventory().getStack(s);
                    if (stack.isOf(items[i])) count += stack.getCount();
                }
                c.drawItem(new ItemStack(items[i]), 4, 2 + i * 18);
                text(c, "x" + count, 24, 6 + i * 18, t.text());
            }
        } else if (m == Module.CPS) {
            list(c, t, m, null, List.of("CPS: " + Combat.cps()));
        } else if (m == Module.COMBO) {
            list(c, t, m, null, List.of("Combo: " + Combat.combo()));
        } else if (m == Module.FOOD) {
            list(c, t, m, null, List.of("Food: " + mc.player.getHungerManager().getFoodLevel(),
                    String.format("Saturation: %.1f", mc.player.getHungerManager().getSaturationLevel())));
        } else if (m == Module.WORLD) {
            BlockPos pos = mc.player.getBlockPos();
            String biome = mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?");
            list(c, t, m, null, List.of("Light: " + mc.world.getLightLevel(LightType.BLOCK, pos), "Biome: " + biome));
        } else if (m == Module.DEATH && (deathPos != null || editing)) {
            String s = "Death: -";
            if (deathPos != null) {
                double dx = deathPos[0] - mc.player.getX(), dz = deathPos[2] - mc.player.getZ();
                s = String.format("Death: %.0f %.0f %.0f (%.0f m)", deathPos[0], deathPos[1], deathPos[2],
                        Math.sqrt(dx * dx + dz * dz));
            }
            list(c, t, m, null, List.of(s));
        }
    }

    private static void target(DrawContext c, Theme t, Module m, boolean editing) {
        MinecraftClient mc = mc();
        if (mc.targetedEntity instanceof LivingEntity living) {
            target = living;
            targetTime = System.currentTimeMillis();
        }
        boolean fresh = target != null && target.isAlive() && System.currentTimeMillis() - targetTime < 1500;
        LivingEntity e = fresh ? target : (editing ? mc.player : null);
        if (e == null) return;

        panel(c, t, m, 150, 56);
        float ratio = Math.max(0, Math.min(1, e.getHealth() / e.getMaxHealth()));
        text(c, mc.textRenderer.trimToWidth(e.getName().getString(), 138), 6, 5, t.text());
        text(c, String.format("HP %.1f  +%.1f", e.getHealth(), e.getAbsorptionAmount()), 6, 16, t.sub());
        for (int i = 0; i < ARMOR.length; i++) item(c, e.getEquippedStack(ARMOR[i]), 6 + i * 18, 28);
        item(c, e.getMainHandStack(), 84, 28);
        item(c, e.getOffHandStack(), 102, 28);
        c.fill(6, 49, 144, 52, t.row());
        shownRatio += (ratio - shownRatio) * Math.min(1f, mc.getRenderTickCounter().getTickProgress(false) * 0.2f + 0.05f);
        c.fill(6, 49, 6 + (int) (138 * Math.max(ratio, shownRatio)), 52, 0x80FFFFFF);
        c.fill(6, 49, 6 + (int) (138 * ratio), 52, t.accent());
    }

    private static void cooldowns(DrawContext c, Theme t, Module m, boolean editing) {
        MinecraftClient mc = mc();
        List<ItemStack> active = new ArrayList<>();
        List<Item> seen = new ArrayList<>();
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isEmpty() || seen.contains(s.getItem())) continue;
            if (mc.player.getItemCooldownManager().getCooldownProgress(s, 0f) > 0) {
                active.add(s);
                seen.add(s.getItem());
            }
        }
        if (active.isEmpty() && !editing) return;
        panel(c, t, m, 110, 16 + active.size() * 19);
        text(c, "Cooldowns", 6, 4, t.accent());
        for (int i = 0; i < active.size(); i++) {
            float left = mc.player.getItemCooldownManager().getCooldownProgress(active.get(i), 0f);
            c.drawItem(active.get(i), 4, 15 + i * 19);
            c.fill(26, 21 + i * 19, 104, 25 + i * 19, t.row());
            c.fill(26, 21 + i * 19, 26 + (int) (78 * left), 25 + i * 19, t.accent());
        }
    }

    private static void key(DrawContext c, Theme t, String label, KeyBinding bind, int x, int y, int w) {
        round(c, x, y, w, 20, bind.isPressed() ? t.accent() : t.bg());
        text(c, label, x + (w - mc().textRenderer.getWidth(label)) / 2, y + 6, t.text());
    }

    /** Elements fixed to the middle of the screen. */
    private static void overlays(DrawContext c) {
        MinecraftClient mc = mc();
        int cx = c.getScaledWindowWidth() / 2, cy = c.getScaledWindowHeight() / 2;

        if (Module.CROSSHAIR.enabled && mc.options.getPerspective().isFirstPerson()) {
            crosshair(c, cx, cy, Theme.pvp().accent());
        }
        if (Module.SCOPE.enabled && mc.player.isUsingSpyglass() && mc.options.getPerspective().isFirstPerson()) {
            int color = Theme.pvp().accent();
            c.fill(cx - 60, cy, cx - 4, cy + 1, color);
            c.fill(cx + 5, cy, cx + 61, cy + 1, color);
            c.fill(cx, cy - 60, cx + 1, cy - 4, color);
            c.fill(cx, cy + 5, cx + 1, cy + 61, color);
            for (int i = 1; i <= 4; i++) c.fill(cx - 4, cy + i * 12, cx + 5, cy + i * 12 + 1, color);
        }
        if (Module.LOW_HP.enabled && mc.player.isAlive() && mc.player.getHealth() <= 7f) {
            warn(c, "LOW HP!", cx, cy + 20);
        }
        if (Module.DURABILITY.enabled) {
            List<ItemStack> check = new ArrayList<>();
            for (EquipmentSlot slot : ARMOR) check.add(mc.player.getEquippedStack(slot));
            check.add(mc.player.getMainHandStack());
            for (ItemStack s : check) {
                if (s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10) {
                    warn(c, "About to break: " + s.getName().getString(), cx, cy + 32);
                    break;
                }
            }
        }
    }

    private static void crosshair(DrawContext c, int x, int y, int color) {
        switch (Module.CROSSHAIR.modeName()) {
            case "Dot" -> c.fill(x - 1, y - 1, x + 1, y + 1, color);
            case "Circle" -> {
                for (int i = 0; i < 32; i++) {
                    double a = Math.PI * 2 * i / 32;
                    int px = x + (int) Math.round(Math.cos(a) * 5), py = y + (int) Math.round(Math.sin(a) * 5);
                    c.fill(px, py, px + 1, py + 1, color);
                }
                c.fill(x, y, x + 1, y + 1, color);
            }
            case "Square" -> {
                c.fill(x - 4, y - 4, x + 5, y - 3, color);
                c.fill(x - 4, y + 4, x + 5, y + 5, color);
                c.fill(x - 4, y - 3, x - 3, y + 4, color);
                c.fill(x + 4, y - 3, x + 5, y + 4, color);
                c.fill(x, y, x + 1, y + 1, color);
            }
            default -> {
                c.fill(x - 6, y, x - 2, y + 1, color);
                c.fill(x + 3, y, x + 7, y + 1, color);
                c.fill(x, y + 3, x + 1, y + 7, color);
                if (!Module.CROSSHAIR.modeName().equals("T-Shape")) c.fill(x, y - 6, x + 1, y - 2, color);
            }
        }
    }

    private static void warn(DrawContext c, String s, int cx, int y) {
        c.drawTextWithShadow(mc().textRenderer, s, cx - mc().textRenderer.getWidth(s) / 2, y, 0xFFFF5555);
    }
}
