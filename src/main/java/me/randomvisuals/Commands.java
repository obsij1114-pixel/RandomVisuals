package me.randomvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.Arrays;

/** One key press sends one chat message or command. No repeats, no sequences. */
public final class Commands {
    public static final int SLOTS = 6;
    public static final String[] TEXT = new String[SLOTS];
    public static final int[] KEY = new int[SLOTS];
    private static final boolean[] HELD = new boolean[SLOTS];
    private static long lastSent;

    static {
        Arrays.fill(TEXT, "");
        Arrays.fill(KEY, -1);
    }

    public static void tick(MinecraftClient mc) {
        for (int i = 0; i < SLOTS; i++) {
            boolean down = KEY[i] >= 0 && InputUtil.isKeyPressed(mc.getWindow(), KEY[i]);
            boolean pressed = down && !HELD[i];
            HELD[i] = down;
            if (!pressed || mc.currentScreen != null || mc.player == null) continue;

            String s = TEXT[i].trim();
            // One second pause protects from spam kicks
            if (s.isEmpty() || System.currentTimeMillis() - lastSent < 1000) continue;
            lastSent = System.currentTimeMillis();
            if (s.startsWith("/")) mc.player.networkHandler.sendChatCommand(s.substring(1));
            else mc.player.networkHandler.sendChatMessage(s);
        }
    }
}
