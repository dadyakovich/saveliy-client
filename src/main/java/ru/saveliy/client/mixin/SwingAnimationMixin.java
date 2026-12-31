package ru.saveliy.client.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.saveliy.client.visuals.VisualConfig;

@Mixin(HeldItemRenderer.class)
public class SwingAnimationMixin {

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER))
    private void applyCustomSwing(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (!VisualConfig.swingAnimEnabled || hand != Hand.MAIN_HAND || item.isEmpty()) return;

        int side = player.getMainArm() == Arm.RIGHT ? 1 : -1;
        // Смещаем предмет чуть ближе и ниже для более агрессивного PvP-хвата
        matrices.translate(side * 0.04f, -0.03f, -0.04f);

        if (swingProgress > 0.0f) {
            float sinSq = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
            float sin = MathHelper.sin(swingProgress * (float) Math.PI);

            matrices.translate(side * -0.14f * sinSq, 0.06f * sin, -0.10f * sinSq);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -38.0f * sinSq));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-62.0f * sinSq));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -24.0f * sin));
        }
    }
}
