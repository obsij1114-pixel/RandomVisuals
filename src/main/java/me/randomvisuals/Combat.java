package me.randomvisuals;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;

/** Click and combo statistics. */
public final class Combat {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackWasDown;
    private static int combo;
    private static long lastHit;

    public static void hit() {
        long now = System.currentTimeMillis();
        // Count at most one combo step per 450 ms, roughly the damage immunity time
        if (now - lastHit < 450) return;
        combo++;
        lastHit = now;
    }

    public static void tick(MinecraftClient mc) {
        boolean down = mc.options.attackKey.isPressed();
        if (down && !attackWasDown) CLICKS.add(System.currentTimeMillis());
        attackWasDown = down;
        if (mc.player == null || mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }

    public static int cps() {
        long limit = System.currentTimeMillis() - 1000;
        while (!CLICKS.isEmpty() && CLICKS.peek() < limit) CLICKS.poll();
        return CLICKS.size();
    }

    public static int combo() {
        return combo;
    }
}
