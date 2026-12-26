package me.randomvisuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final String[] TABS = {"HUD", "PvP", "PvE", "Graphics", "Screen", "World", "Optimize", "Themes", "Commands"};
    private static final String[] TARGETS = {"HUD", "Menu", "PvP"};
    private static final int W = 340, H = 232, ROW = 20;

    private String tab = "HUD";
    private int themeTarget;
    private Module dragged, binding;
    private int dragX, dragY;

    public ClickGui() {
        super(Text.literal("RandomVisuals"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void label(DrawContext c, String s, int x, int y, int color) {
        c.drawText(textRenderer, s, x, y, color, false);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        Theme t = Theme.gui();
        int x = left(), y = top();
        Hud.round(c, x, y, W, H, t.bg());
        c.fill(x + 4, y, x + W - 4, y + 2, t.accent());
        label(c, "RandomVisuals", x + 8, y + 9, t.accent());

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 24 + i * 20;
            boolean selected = TABS[i].equals(tab);
            c.fill(x + 6, ty, x + 80, ty + 18, selected ? t.row() : 0);
            label(c, TABS[i], x + 12, ty + 5, selected ? t.accent() : t.sub());
        }

        if (tab.equals("Themes")) {
            for (int i = 0; i < TARGETS.length; i++) {
                int bx = x + 90 + i * 74;
                c.fill(bx, y + 6, bx + 70, y + 20, i == themeTarget ? t.accent() : t.row());
                label(c, TARGETS[i], bx + 8, y + 9, i == themeTarget ? t.bg() | 0xFF000000 : t.text());
            }
            int chosen = themeTarget == 0 ? Theme.hud : themeTarget == 1 ? Theme.gui : Theme.pvp;
            for (int i = 0; i < Theme.ALL.length; i++) {
                Theme th = Theme.ALL[i];
                int ry = y + 24 + i * ROW;
                c.fill(x + 86, ry, x + W - 6, ry + 18, th.row());
                c.fill(x + 90, ry + 4, x + 100, ry + 14, th.accent());
                label(c, th.name(), x + 106, ry + 5, th.text());
                if (i == chosen) label(c, "selected", x + W - 56, ry + 5, th.accent());
            }
        } else {
            int ry = y + 24;
            for (Module m : Module.ALL) {
                if (!m.category.equals(tab)) continue;
                Hud.round(c, x + 86, ry, W - 92, 18, t.row());
                if (in(mouseX, mouseY, x + 86, ry, W - 92, 18)) c.fill(x + 86, ry + 4, x + 88, ry + 14, t.accent());
                if (m.modes != null) label(c, "< " + m.modeName() + " >", x + 188, ry + 5, t.accent());
                label(c, m.name, x + 92, ry + 5, t.text());
                String key = m == binding ? "press key" : m.bind >= 0 ? "[" + Hud.keyName(m.bind) + "]" : "";
                label(c, key, x + W - 40 - textRenderer.getWidth(key), ry + 5, t.sub());
                c.fill(x + W - 34, ry + 5, x + W - 12, ry + 13, m.enabled ? t.accent() : t.sub());
                int knob = x + (m.enabled ? W - 20 : W - 34);
                c.fill(knob, ry + 4, knob + 8, ry + 14, 0xFFFFFFFF);
                ry += ROW;
            }
        }
        c.drawCenteredTextWithShadow(textRenderer,
                "LMB: toggle  RMB: bind  Drag HUD to move, scroll to resize", width / 2, y + H + 4, 0xFFFFFFFF);
        super.render(c, mouseX, mouseY, delta);
    }

    private Module elementAt(double mx, double my) {
        for (Module m : Module.ALL) {
            if (m.enabled && m.movable && m.w > 0
                    && in(mx, my, m.x, m.y, (int) (m.w * m.scale), (int) (m.h * m.scale))) return m;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), button = click.button();

        if (in(mx, my, x, y, W, H)) {
            for (int i = 0; i < TABS.length; i++) {
                if (in(mx, my, x + 6, y + 24 + i * 20, 74, 18)) {
                    if (TABS[i].equals("Commands")) {
                        client.setScreen(new CommandsScreen(this));
                        return true;
                    }
                    tab = TABS[i];
                    binding = null;
                    return true;
                }
            }
            if (tab.equals("Themes")) {
                for (int i = 0; i < TARGETS.length; i++) {
                    if (in(mx, my, x + 90 + i * 74, y + 6, 70, 14)) themeTarget = i;
                }
                for (int i = 0; i < Theme.ALL.length; i++) {
                    if (!in(mx, my, x + 86, y + 24 + i * ROW, W - 92, 18)) continue;
                    if (themeTarget == 0) Theme.hud = i;
                    else if (themeTarget == 1) Theme.gui = i;
                    else Theme.pvp = i;
                }
            } else {
                int ry = y + 24;
                for (Module m : Module.ALL) {
                    if (!m.category.equals(tab)) continue;
                    if (in(mx, my, x + 86, ry, W - 92, 18)) {
                        if (button == 1) binding = m;
                        else if (button == 0 && m.modes != null && mx >= x + 184 && mx < x + 264) {
                            m.mode = Math.floorMod(m.mode + 1, m.modes.length);
                        } else if (button == 0) m.toggle();
                    }
                    ry += ROW;
                }
            }
            return true;
        }

        Module m = elementAt(mx, my);
        if (m != null && button == 0) {
            dragged = m;
            dragX = (int) mx - m.x;
            dragY = (int) my - m.y;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragged == null) return super.mouseDragged(click, offsetX, offsetY);
        dragged.x = Math.max(0, Math.min(width - 10, (int) click.x() - dragX));
        dragged.y = Math.max(0, Math.min(height - 10, (int) click.y() - dragY));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Module m = elementAt(mx, my);
        if (m == null || in(mx, my, left(), top(), W, H)) return false;
        m.scale = Math.max(0.5f, Math.min(2.5f, m.scale + (float) Math.signum(vertical) * 0.1f));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding != null) {
            // Escape or Delete clears the bind, Right Shift stays reserved for the menu
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE) binding.bind = -1;
            else if (key != GLFW.GLFW_KEY_RIGHT_SHIFT) binding.bind = key;
            binding = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
