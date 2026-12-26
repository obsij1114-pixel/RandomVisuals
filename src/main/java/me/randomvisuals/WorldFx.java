package me.randomvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Jump circles, trails and China hat, drawn as lines in the world. */
public final class WorldFx {
    private record Point(Vec3d pos, long time) {}

    private static final ArrayDeque<Point> CIRCLES = new ArrayDeque<>();
    private static final ArrayDeque<Point> TRAIL = new ArrayDeque<>();

    public static void jump(Vec3d pos) {
        CIRCLES.add(new Point(pos, System.currentTimeMillis()));
    }

    public static void clear() {
        CIRCLES.clear();
        TRAIL.clear();
    }

    private static int alpha(int color, float a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (color & 0xFFFFFF);
    }

    private static void ring(Vec3d center, double radius, int color, float width) {
        Vec3d last = center.add(radius, 0, 0);
        for (int i = 1; i <= 48; i++) {
            double a = Math.PI * 2 * i / 48;
            Vec3d next = center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
            GizmoDrawing.line(last, next, color, width);
            last = next;
        }
    }

    public static void render() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        float tick = mc.getRenderTickCounter().getTickProgress(true);
        Vec3d pos = mc.player.getLerpedPos(tick);
        int accent = Theme.hud().accent();

        while (!CIRCLES.isEmpty() && now - CIRCLES.peek().time() > 800) CIRCLES.poll();
        for (Point p : CIRCLES) {
            float age = (now - p.time()) / 800f;
            double radius = 0.3 + 1.2 * (1 - (1 - age) * (1 - age));
            ring(p.pos(), radius, alpha(accent, 1 - age), 3f);
            if (Module.JUMP.mode == 1) ring(p.pos(), radius * 0.65, alpha(accent, (1 - age) * 0.6f), 2f);
        }

        if (Module.TRAILS.enabled) {
            TRAIL.add(new Point(pos, now));
            while (!TRAIL.isEmpty() && now - TRAIL.peek().time() > 600) TRAIL.poll();
            Iterator<Point> it = TRAIL.iterator();
            Point last = it.hasNext() ? it.next() : null;
            while (it.hasNext()) {
                Point next = it.next();
                int color = alpha(accent, 1 - (now - next.time()) / 600f);
                int strips = Module.TRAILS.mode == 1 ? 8 : 1;
                for (int i = 0; i < strips; i++) {
                    double h = 0.1 + i * 0.12;
                    GizmoDrawing.line(last.pos().add(0, h, 0), next.pos().add(0, h, 0), color, 3f);
                }
                last = next;
            }
        } else {
            TRAIL.clear();
        }

        if (Module.CHINA_HAT.enabled && !mc.options.getPerspective().isFirstPerson() && !mc.player.isInvisible()) {
            Vec3d brim = pos.add(0, mc.player.getHeight() + 0.03, 0);
            Vec3d apex = brim.add(0, 0.32, 0);
            for (int i = 0; i < 64; i++) {
                double a = Math.PI * 2 * i / 64, b = Math.PI * 2 * (i + 1) / 64;
                int color = Module.CHINA_HAT.mode == 1
                        ? java.awt.Color.HSBtoRGB((i / 64f + now % 3000 / 3000f) % 1f, 0.7f, 1f)
                        : accent;
                Vec3d p = brim.add(Math.cos(a) * 0.55, 0, Math.sin(a) * 0.55);
                Vec3d q = brim.add(Math.cos(b) * 0.55, 0, Math.sin(b) * 0.55);
                GizmoDrawing.line(p, q, alpha(color, 1f), 3f);
                GizmoDrawing.line(apex, p, alpha(color, 0.55f), 2f);
            }
        }
    }
}
