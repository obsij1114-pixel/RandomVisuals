package me.randomvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class RandomVisuals implements ClientModInitializer {
    private final Set<Module> held = new HashSet<>();

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("randomvisuals", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.randomvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.randomvisuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGui());
            }
            binds(client);
            Commands.tick(client);
            Combat.tick(client);
            Tweaks.tick(client, zoom);
        });

        HudElementRegistry.addLast(Identifier.of("randomvisuals", "hud"), (context, tickCounter) ->
                Hud.render(context, MinecraftClient.getInstance().currentScreen instanceof ClickGui));

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> WorldFx.render());

        // Hide the vanilla crosshair while the custom one is on
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
            if (!Module.CROSSHAIR.enabled) original.render(context, tickCounter);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            Combat.hit();
            if (Module.HIT_SOUND.enabled) player.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 0.4f, 1.4f);
            if (Module.PARTICLES.enabled) {
                for (int i = 0; i < 20; i++) {
                    world.addParticleClient(particle(),
                            entity.getX(), entity.getY() + entity.getHeight() / 2, entity.getZ(),
                            (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3);
                }
            }
            return ActionResult.PASS;
        });
    }

    private static SimpleParticleType particle() {
        return switch (Module.PARTICLES.modeName()) {
            case "Crit" -> ParticleTypes.CRIT;
            case "Hearts" -> ParticleTypes.HEART;
            case "Flame" -> ParticleTypes.FLAME;
            case "Magic" -> ParticleTypes.WITCH;
            default -> ParticleTypes.END_ROD;
        };
    }

    /** Toggles a module once per press of its bound key, only outside of screens. */
    private void binds(MinecraftClient client) {
        for (Module m : Module.ALL) {
            boolean down = m.bind >= 0 && InputUtil.isKeyPressed(client.getWindow(), m.bind);
            if (down && !held.contains(m) && client.currentScreen == null) {
                m.toggle();
                Config.save();
            }
            if (down) held.add(m);
            else held.remove(m);
        }
    }
}
