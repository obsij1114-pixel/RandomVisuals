package me.randomvisuals;

import me.randomvisuals.mixin.OverlayTextureAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;

public final class Tweaks {
    private static Integer fovBeforeZoom;
    private static boolean wasOnGround = true;
    private static float[] rainBefore;

    /** True for the client-only night vision added by Full Bright. */
    public static boolean isFullBright(StatusEffectInstance e) {
        return Module.FULLBRIGHT.enabled && e.getEffectType().equals(StatusEffects.NIGHT_VISION) && e.isInfinite();
    }

    public static void tick(MinecraftClient mc, KeyBinding zoomKey) {
        GameOptions o = mc.options;
        boolean zoom = Module.ZOOM.enabled && zoomKey.isPressed() && mc.currentScreen == null;
        if (zoom && fovBeforeZoom == null) {
            fovBeforeZoom = o.getFov().getValue();
            o.getFov().setValue(30);
        } else if (!zoom && fovBeforeZoom != null) {
            o.getFov().setValue(fovBeforeZoom);
            fovBeforeZoom = null;
        }

        if (mc.player == null || mc.world == null) {
            Hud.deathPos = null;
            rainBefore = null;
            WorldFx.clear();
            return;
        }
        if (mc.player.isDead()) {
            Hud.deathPos = new double[]{mc.player.getX(), mc.player.getY(), mc.player.getZ()};
        }
        if (Module.FULLBRIGHT.enabled && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
        }

        hitColor(mc);

        boolean onGround = mc.player.isOnGround();
        if (Module.JUMP.enabled && wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            WorldFx.jump(new Vec3d(mc.player.getX(), mc.player.getY() + 0.05, mc.player.getZ()));
        }
        wasOnGround = onGround;

        // Client side only: the server keeps its own time and weather
        if (Module.TIME.enabled) {
            long[] times = {1000, 6000, 12500, 14000, 18000};
            mc.world.setTime(mc.world.getTime(), times[Math.floorMod(Module.TIME.mode, times.length)], false);
        }
        if (Module.WEATHER.enabled) {
            if (rainBefore == null) rainBefore = new float[]{
                    mc.world.getRainGradient(1f), mc.world.getThunderGradient(1f)};
            mc.world.setRainGradient(Module.WEATHER.mode == 0 ? 0f : 1f);
            mc.world.setThunderGradient(Module.WEATHER.mode == 2 ? 1f : 0f);
        } else if (rainBefore != null) {
            mc.world.setRainGradient(rainBefore[0]);
            mc.world.setThunderGradient(rainBefore[1]);
            rainBefore = null;
        }
    }

    private static final int VANILLA_HURT = 0xB2FF0000;
    private static int hurtColor = VANILLA_HURT;

    /** Repaints the upper half of the overlay texture, which tints entities that took damage. */
    private static void hitColor(MinecraftClient mc) {
        int wanted = VANILLA_HURT;
        if (Module.HIT_COLOR.enabled) {
            int rgb = switch (Module.HIT_COLOR.modeName()) {
                case "Green" -> 0x00FF55;
                case "Blue" -> 0x3388FF;
                case "White" -> 0xFFFFFF;
                default -> Theme.pvp().accent() & 0xFFFFFF;
            };
            wanted = 0xB2000000 | rgb;
        }
        if (wanted == hurtColor) return;
        NativeImageBackedTexture texture =
                ((OverlayTextureAccessor) mc.gameRenderer.getOverlayTexture()).randomvisuals$texture();
        NativeImage image = texture.getImage();
        if (image == null) return;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) image.setColorArgb(x, y, wanted);
        }
        texture.upload();
        hurtColor = wanted;
    }

    /** Applies or restores vanilla settings after a module is switched. */
    public static void toggled(Module m) {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;

        if (m == Module.NO_SHAKE) swap(m, "tilt", o.getDamageTiltStrength(), 0.0);
        else if (m == Module.NO_BOBBING) swap(m, "bob", o.getBobView(), false);
        else if (m == Module.NO_SHADOWS) swap(m, "shadows", o.getEntityShadows(), false);
        else if (m == Module.SHORT_VIEW) swap(m, "view", o.getViewDistance(), 8);
        else if (m == Module.SHORT_ENT) swap(m, "entities", o.getEntityDistanceScaling(), 0.5);
        else if (m == Module.NO_BLEND) swap(m, "blend", o.getBiomeBlendRadius(), 0);
        else if (m == Module.NO_VSYNC) swap(m, "vsync", o.getEnableVsync(), false);
        else if (m == Module.SPRINT) o.getSprintToggled().setValue(m.enabled);
        else if (m == Module.NO_CLOUDS) {
            if (m.enabled) {
                Config.backup.addProperty("clouds", o.getCloudRenderMode().getValue().name());
                o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            } else if (Config.backup.has("clouds")) {
                o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(Config.backup.get("clouds").getAsString()));
            }
        } else if (m == Module.FULLBRIGHT && !m.enabled && mc.player != null) {
            StatusEffectInstance e = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (e != null && e.isInfinite()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        o.write();
    }

    @SuppressWarnings("unchecked")
    private static <T> void swap(Module m, String key, SimpleOption<T> option, T value) {
        if (m.enabled) {
            Object old = option.getValue();
            if (old instanceof Boolean b) Config.backup.addProperty(key, b);
            else Config.backup.addProperty(key, (Number) old);
            option.setValue(value);
        } else if (Config.backup.has(key)) {
            Object restored;
            if (value instanceof Boolean) restored = Config.backup.get(key).getAsBoolean();
            else if (value instanceof Integer) restored = Config.backup.get(key).getAsInt();
            else restored = Config.backup.get(key).getAsDouble();
            option.setValue((T) restored);
        }
    }
}
