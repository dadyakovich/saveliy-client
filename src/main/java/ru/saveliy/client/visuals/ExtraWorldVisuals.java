package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.saveliy.client.ui.RenderUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ExtraWorldVisuals {

    private static final List<HitParticle> PARTICLES = new ArrayList<>();
    private static final Random RNG = new Random();
    private static final Vector3f VEC = new Vector3f();
    private static final Quaternionf QUAT = new Quaternionf();

    public static void spawnHitParticles(Entity target) {
        if (!VisualConfig.hitParticlesEnabled || target == null) return;
        double cx = target.getX(), cy = target.getY() + target.getHeight() * 0.55, cz = target.getZ();
        for (int i = 0; i < 14; i++) {
            double vx = (RNG.nextDouble() - 0.5) * 0.16;
            double vy = (RNG.nextDouble() - 0.2) * 0.14;
            double vz = (RNG.nextDouble() - 0.5) * 0.16;
            PARTICLES.add(new HitParticle(cx, cy, cz, vx, vy, vz, System.currentTimeMillis()));
        }
    }

    public static void render(DrawContext context, MinecraftClient client, float tickDelta) {
        if (!VisualConfig.hitParticlesEnabled || PARTICLES.isEmpty() || client.player == null || client.gameRenderer == null) return;
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = client.player.getCameraPosVec(tickDelta);
        double halfW = client.getWindow().getScaledWidth() * 0.5;
        double halfH = client.getWindow().getScaledHeight() * 0.5;
        double scale = halfH / Math.tan(Math.toRadians(client.options.getFov().getValue() * 0.5));
        QUAT.set(camera.getRotation()).conjugate();

        long now = System.currentTimeMillis();
        Iterator<HitParticle> it = PARTICLES.iterator();
        while (it.hasNext()) {
            HitParticle p = it.next();
            float age = (now - p.time) / 750f;
            if (age >= 1f) { it.remove(); continue; }
            double wx = p.x + p.vx * (age * 16), wy = p.y + p.vy * (age * 16) - (age * age * 0.35), wz = p.z + p.vz * (age * 16);
            VEC.set((float) (wx - camPos.x), (float) (wy - camPos.y), (float) (wz - camPos.z));
            QUAT.transform(VEC);
            if (VEC.z >= -0.1f) continue;
            float depth = -VEC.z;
            int sx = (int) (halfW + VEC.x * (scale / depth));
            int sy = (int) (halfH - VEC.y * (scale / depth));
            int col = ((int) (230 * (1f - age)) << 24) | RenderUtils.lerpColor(0x0A84FF, 0x5E5CE6, age);
            RenderUtils.drawSmoothCircle(context, sx, sy, Math.max(3, (int) (10.0 * (1f - age) / Math.max(1.1, depth * 0.35))), col);
        }
    }

    private record HitParticle(double x, double y, double z, double vx, double vy, double vz, long time) {}
}
