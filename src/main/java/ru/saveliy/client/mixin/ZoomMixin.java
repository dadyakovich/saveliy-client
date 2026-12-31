package ru.saveliy.client.mixin;

import net.minecraft.client.Mouse;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.saveliy.client.visuals.ZoomManager;

@Mixin(GameRenderer.class)
public class ZoomMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void applySmoothZoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        float mult = ZoomManager.getFovMultiplier(tickDelta);
        if (mult > 1.005f) {
            cir.setReturnValue(cir.getReturnValue() / mult);
        }
    }
}
