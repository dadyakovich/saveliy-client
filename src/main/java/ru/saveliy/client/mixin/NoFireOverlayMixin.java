package ru.saveliy.client.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.saveliy.client.visuals.VisualConfig;

@Mixin(InGameOverlayRenderer.class)
public class NoFireOverlayMixin {

    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void lowerFireOverlay(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
        if (VisualConfig.noFireOverlayEnabled) {
            matrices.translate(0.0f, -0.32f, 0.0f);
        }
    }
}
