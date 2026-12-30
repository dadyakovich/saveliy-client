package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.saveliy.client.ui.RenderUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCirclesRenderer {

    private static final List<JumpCircle> CIRCLES = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static final Vector3f VEC = new Vector3f();
    private static final Quaternionf QUAT = new Quaternionf();

    public static void render(DrawContext context, MinecraftClient client, float tickDelta) {
        if (client.player == null || client.gameRenderer == null) return;

        boolean onGround = client.player.isOnGround();
        if (wasOnGround && !onGround && client.player.getVelocity().y > 0.1) {
            CIRCLES.add(new JumpCircle(client.player.getX(), client.player.getY() + 0.02, client.player.getZ()));
        }
        wasOnGround = onGround;

        if (CIRCLES.isEmpty()) return;

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = client.player.getCameraPosVec(tickDelta);
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        double halfW = screenW * 0.5;
        double halfH = screenH * 0.5;
        double fov = client.options.getFov().getValue();
        double scaleFactor = halfH / Math.tan(Math.toRadians(fov * 0.5));

        QUAT.set(camera.getRotation()).conjugate();

        long now = System.currentTimeMillis();
        Iterator<JumpCircle> it = CIRCLES.iterator();
        while (it.hasNext()) {
            JumpCircle c = it.next();
            float progress = (now - c.spawnTime) / 900.0f;
            if (progress >= 1.0f) {
                it.remove();
                continue;
            }

            double radius = 0.25 + progress * 1.15;
            int alpha = Math.round(210 * (1.0f - progress));
            int rgb = RenderUtils.lerpColor(0x0A84FF, 0x5E5CE6, progress);
            int color = (alpha << 24) | rgb;

            int points = 24;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0 / points) * i + progress * 1.5;
                double wx = c.x + Math.cos(angle) * radius;
                double wz = c.z + Math.sin(angle) * radius;

                VEC.set((float) (wx - camPos.x), (float) (c.y - camPos.y), (float) (wz - camPos.z));
                QUAT.transform(VEC);
                if (VEC.z >= -0.1f) continue;

                float depth = -VEC.z;
                double invDepth = scaleFactor / depth;
                int sx = (int) (halfW + VEC.x * invDepth);
                int sy = (int) (halfH - VEC.y * invDepth);
                int dotSize = Math.max(2, (int) (7.0 / Math.max(1.2, depth * 0.4)));

                RenderUtils.drawSmoothCircle(context, sx, sy, dotSize, color);
            }
        }
    }

    private record JumpCircle(double x, double y, double z, long spawnTime) {
        JumpCircle(double x, double y, double z) {
            this(x, y, z, System.currentTimeMillis());
        }
    }
}
