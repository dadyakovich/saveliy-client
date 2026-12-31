package ru.saveliy.client.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.saveliy.client.visuals.VisualConfig;

@Mixin(GameRenderer.class)
public class NoHurtCamMixin {

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void cancelHurtTilt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (VisualConfig.noHurtCamEnabled) {
            ci.cancel();
        }
    }
}
