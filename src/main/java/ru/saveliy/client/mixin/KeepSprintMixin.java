package ru.saveliy.client.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.saveliy.client.visuals.VisualConfig;

@Mixin(PlayerEntity.class)
public class KeepSprintMixin {

    @Unique
    private boolean saveliy$wasSprinting = false;
    @Unique
    private Vec3d saveliy$savedVelocity = Vec3d.ZERO;

    @Inject(method = "attack", at = @At("HEAD"))
    private void captureSprintAndVelocity(Entity target, CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getEntityWorld().isClient()) {
            this.saveliy$wasSprinting = self.isSprinting();
            this.saveliy$savedVelocity = self.getVelocity();
        }
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void restoreSprintAndVelocity(Entity target, CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getEntityWorld().isClient() && VisualConfig.keepSprintEnabled && this.saveliy$wasSprinting) {
            self.setSprinting(true);
            Vec3d cur = self.getVelocity();
            // Возвращаем горизонтальную скорость X и Z, которую ваниль урезала на 40% при ударе
            self.setVelocity(this.saveliy$savedVelocity.x, cur.y, this.saveliy$savedVelocity.z);
        }
    }
}
