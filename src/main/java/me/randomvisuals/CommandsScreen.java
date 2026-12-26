package me.randomvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CommandsScreen extends Screen {
    private final Screen parent;
    private final ButtonWidget[] keys = new ButtonWidget[Commands.SLOTS];
    private int waiting = -1;

    public CommandsScreen(Screen parent) {
        super(Text.literal("Commands"));
        this.parent = parent;
    }

    private Text keyLabel(int i) {
        if (i == waiting) return Text.literal("press key");
        return Text.literal(Commands.KEY[i] < 0 ? "no key" : Hud.keyName(Commands.KEY[i]));
    }

    private void refresh() {
        for (int i = 0; i < Commands.SLOTS; i++) keys[i].setMessage(keyLabel(i));
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        for (int i = 0; i < Commands.SLOTS; i++) {
            final int slot = i;
            int y = 40 + i * 24;
            TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, 220, 18, Text.literal("Command"));
            field.setMaxLength(200);
            field.setText(Commands.TEXT[i]);
            field.setChangedListener(s -> Commands.TEXT[slot] = s);
            addDrawableChild(field);
            keys[i] = addDrawableChild(ButtonWidget.builder(keyLabel(i), button -> {
                waiting = slot;
                refresh();
            }).dimensions(x + 226, y - 1, 74, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(width / 2 - 40, 190, 80, 20).build());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        Theme t = Theme.gui();
        Hud.round(c, width / 2 - 160, 14, 320, 202, t.bg());
        c.drawText(textRenderer, "Command keys (example: /home)", width / 2 - 150, 24, t.accent(), false);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (waiting >= 0) {
            int key = input.key();
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE) Commands.KEY[waiting] = -1;
            else if (key != GLFW.GLFW_KEY_RIGHT_SHIFT) Commands.KEY[waiting] = key;
            waiting = -1;
            refresh();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        client.setScreen(parent);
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
