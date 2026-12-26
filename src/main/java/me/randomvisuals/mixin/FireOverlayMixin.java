package me.randomvisuals.mixin;

import me.randomvisuals.Module;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class FireOverlayMixin {
    @Unique
    private static MatrixStack randomvisuals$pushed;

    @ModifyVariable(method = "renderFireOverlay", at = @At("HEAD"), argsOnly = true)
    private static MatrixStack randomvisuals$lower(MatrixStack matrices) {
        if (Module.LOW_FIRE.enabled) {
            matrices.push();
            matrices.translate(0f, Module.LOW_FIRE.mode == 1 ? -0.4f : -0.25f, 0f);
            randomvisuals$pushed = matrices;
        }
        return matrices;
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void randomvisuals$restore(CallbackInfo ci) {
        if (randomvisuals$pushed != null) {
            randomvisuals$pushed.pop();
            randomvisuals$pushed = null;
        }
    }
}
