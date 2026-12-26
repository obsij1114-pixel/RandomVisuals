package me.randomvisuals.mixin;

import me.randomvisuals.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void randomvisuals$aspect(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        if (!Module.ASPECT.enabled) return;
        float wanted = switch (Module.ASPECT.modeName()) {
            case "4:3" -> 4f / 3f;
            case "16:10" -> 1.6f;
            default -> 21f / 9f;
        };
        MinecraftClient mc = MinecraftClient.getInstance();
        float real = (float) mc.getWindow().getFramebufferWidth() / mc.getWindow().getFramebufferHeight();
        Matrix4f matrix = cir.getReturnValue();
        matrix.m00(matrix.m00() * real / wanted);
    }
}
