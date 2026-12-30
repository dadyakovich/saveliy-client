package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.saveliy.client.ui.RenderUtils;

public class TargetEspRenderer {

    private static final Vector3f REUSABLE_VEC = new Vector3f();
    private static final Quaternionf REUSABLE_QUAT = new Quaternionf();

    public static void renderGhostsOverlay(DrawContext context, MinecraftClient client, float tickDelta) {
        LivingEntity target = VisualConfig.getActiveTarget();
        if (target == null || client.gameRenderer == null) return;

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = client.player != null ? client.player.getCameraPosVec(tickDelta) : camera.getCameraPos();

        double tx = MathHelper.lerp(tickDelta, target.lastRenderX, target.getX());
        double ty = MathHelper.lerp(tickDelta, target.lastRenderY, target.getY());
        double tz = MathHelper.lerp(tickDelta, target.lastRenderZ, target.getZ());

        double dxCam = tx - camPos.x;
        double dyCam = (ty + target.getHeight() * 0.5) - camPos.y;
        double dzCam = tz - camPos.z;
        double distSq = dxCam * dxCam + dyCam * dyCam + dzCam * dzCam;
        if (distSq < 0.25 || distSq > 4096.0) return;

        double height = target.getHeight();
        double radius = Math.max(0.65, target.getWidth() * 0.95);
        double time = (System.currentTimeMillis() % 100000L) * 0.001;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        double halfW = screenW * 0.5;
        double halfH = screenH * 0.5;
        double fov = client.options.getFov().getValue();
        double scaleFactor = halfH / Math.tan(Math.toRadians(fov * 0.5));

        REUSABLE_QUAT.set(camera.getRotation()).conjugate();

        int ghostCount = 3;
        int trailLength = 10;

        for (int g = 0; g < ghostCount; g++) {
            double phaseOffset = (Math.PI * 2.0 / ghostCount) * g;

            for (int t = trailLength - 1; t >= 0; t--) {
                float progress = 1.0f - (t / (float) trailLength);
                double trailTime = time - (t * 0.04);

                double angle = trailTime * 3.4 + phaseOffset;
                double wx = tx + Math.cos(angle) * radius;
                double wz = tz + Math.sin(angle) * radius;
                double wy = ty + (height * 0.5) + Math.sin(trailTime * 2.6 + phaseOffset * 1.5) * (height * 0.38);

                REUSABLE_VEC.set((float) (wx - camPos.x), (float) (wy - camPos.y), (float) (wz - camPos.z));
                REUSABLE_QUAT.transform(REUSABLE_VEC);

                if (REUSABLE_VEC.z >= -0.1f) continue;

                float depth = -REUSABLE_VEC.z;
                double invDepth = scaleFactor / depth;
                int sx = (int) (halfW + REUSABLE_VEC.x * invDepth);
                int sy = (int) (halfH - REUSABLE_VEC.y * invDepth);

                if (sx < -30 || sx > screenW + 30 || sy < -30 || sy > screenH + 30) continue;

                int size = Math.max(3, (int) ((13.0 * progress + 3.0) / Math.max(1.2, depth * 0.35)));
                int alpha = (int) (230 * progress * progress);
                int rgb = RenderUtils.lerpColor(0x5E5CE6, 0x0A84FF, progress);

                if (t < 3) {
                    int glowAlpha = (int) (alpha * 0.32f);
                    RenderUtils.drawSmoothCircle(context, sx, sy, size + 6, (glowAlpha << 24) | rgb);
                }

                RenderUtils.drawSmoothCircle(context, sx, sy, size, (alpha << 24) | rgb);
            }
        }
    }
}
