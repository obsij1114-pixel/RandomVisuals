package me.randomvisuals.mixin;

import me.randomvisuals.Module;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void randomvisuals$lower(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                     float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                     OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (Module.HAND.enabled) {
            float side = hand == Hand.MAIN_HAND ? 1f : -1f;
            switch (Module.HAND.modeName()) {
                case "Side" -> matrices.translate(0.15f * side, 0f, 0f);
                case "Low" -> matrices.translate(0f, -0.15f, 0f);
                default -> matrices.translate(0f, 0f, -0.25f);
            }
        }
        if (Module.LOW_SHIELD.enabled && item.isOf(Items.SHIELD)) {
            matrices.translate(0f, Module.LOW_SHIELD.mode == 1 ? -0.35f : -0.2f, 0f);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void randomvisuals$restore(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                       float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                       OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
