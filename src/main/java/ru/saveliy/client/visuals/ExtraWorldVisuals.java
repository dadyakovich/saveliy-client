package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.saveliy.client.ui.RenderUtils;
import ru.saveliy.client.ui.ThemeManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ExtraWorldVisuals {

    private static final List<HitParticle> PARTICLES = new ArrayList<>();
    private static final List<TrailPoint> TRAIL = new ArrayList<>();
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

    public static void spawnKillEffect(Entity target) {
        if (!VisualConfig.killEffectEnabled || target == null) return;
        double cx = target.getX(), cy = target.getY(), cz = target.getZ();
        for (int y = 0; y < 18; y++) {
            PARTICLES.add(new HitParticle(
                    cx + (RNG.nextDouble() - 0.5) * 0.25,
                    cy + y * 0.25,
                    cz + (RNG.nextDouble() - 0.5) * 0.25,
                    0, 0.04, 0, System.currentTimeMillis()
            ));
        }
        for (int i = 0; i < 30; i++) {
            double vx = (RNG.nextDouble() - 0.5) * 0.28;
            double vy = RNG.nextDouble() * 0.25;
            double vz = (RNG.nextDouble() - 0.5) * 0.28;
            PARTICLES.add(new HitParticle(cx, cy + 0.8, cz, vx, vy, vz, System.currentTimeMillis()));
        }
    }

    public static void render(DrawContext context, MinecraftClient client, float tickDelta) {
        if (client.player == null || client.gameRenderer == null) return;
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        double halfW = client.getWindow().getScaledWidth() * 0.5;
        double halfH = client.getWindow().getScaledHeight() * 0.5;
        double scale = halfH / Math.tan(Math.toRadians(client.options.getFov().getValue() * 0.5));
        QUAT.set(camera.getRotation()).conjugate();

        if (VisualConfig.trailsEnabled && !client.options.getPerspective().isFirstPerson()) {
            updateAndRenderTrails(context, client, camPos, halfW, halfH, scale, tickDelta);
        } else if (!TRAIL.isEmpty()) {
            TRAIL.clear();
        }

        if (!PARTICLES.isEmpty()) {
            renderParticles(context, camPos, halfW, halfH, scale);
        }
    }

    private static void updateAndRenderTrails(DrawContext context, MinecraftClient client, Vec3d camPos, double halfW, double halfH, double scale, float tickDelta) {
        long now = System.currentTimeMillis();
        double px = MathHelper.lerp(tickDelta, client.player.lastRenderX, client.player.getX());
        double py = MathHelper.lerp(tickDelta, client.player.lastRenderY, client.player.getY()) + 0.03;
        double pz = MathHelper.lerp(tickDelta, client.player.lastRenderZ, client.player.getZ());

        if (TRAIL.isEmpty() || TRAIL.get(TRAIL.size() - 1).distSq(px, py, pz) > 0.005) {
            TRAIL.add(new TrailPoint(px, py, pz, now));
        }

        TRAIL.removeIf(pt -> now - pt.time > 650L);
        if (TRAIL.size() < 2) return;

        int prim = ThemeManager.primaryRgb();
        int sec = ThemeManager.secondaryRgb();

        int prevSx = 0, prevSy = 0;
        boolean hasPrev = false;

        for (int i = 0; i < TRAIL.size(); i++) {
            TrailPoint pt = TRAIL.get(i);
            float age = (now - pt.time) / 650f;
            float life = 1.0f - Math.min(1.0f, age);

            VEC.set((float) (pt.x - camPos.x), (float) (pt.y - camPos.y), (float) (pt.z - camPos.z));
            QUAT.transform(VEC);
            if (VEC.z >= -0.25f) {
                hasPrev = false;
                continue;
            }

            float depth = -VEC.z;
            int sx = (int) (halfW + VEC.x * (scale / depth));
            int sy = (int) (halfH - VEC.y * (scale / depth));

            if (hasPrev) {
                int alpha = Math.round(220 * life);
                int rgb = RenderUtils.lerpColor(sec, prim, life);
                int thickness = Math.max(2, Math.round(6.0f * life / Math.max(1.0f, depth * 0.35f)));
                drawThickSegment(context, prevSx, prevSy, sx, sy, thickness, (alpha << 24) | rgb);
            }

            prevSx = sx;
            prevSy = sy;
            hasPrev = true;
        }
    }

    private static void drawThickSegment(DrawContext ctx, int x1, int y1, int x2, int y2, int size, int color) {
        int dist = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (dist > 300) return;
        int steps = Math.max(1, dist / 2);
        for (int s = 0; s <= steps; s++) {
            float t = s / (float) steps;
            int x = Math.round(x1 + (x2 - x1) * t);
            int y = Math.round(y1 + (y2 - y1) * t);
            RenderUtils.drawSmoothCircle(ctx, x, y, size, color);
        }
    }

    private static void renderParticles(DrawContext context, Vec3d camPos, double halfW, double halfH, double scale) {
        long now = System.currentTimeMillis();
        int prim = ThemeManager.primaryRgb();
        int sec = ThemeManager.secondaryRgb();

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
            int col = ((int) (230 * (1f - age)) << 24) | RenderUtils.lerpColor(prim, sec, age);
            RenderUtils.drawSmoothCircle(context, sx, sy, Math.max(3, (int) (10.0 * (1f - age) / Math.max(1.1, depth * 0.35))), col);
        }
    }

    private record TrailPoint(double x, double y, double z, long time) {
        double distSq(double ox, double oy, double oz) {
            double dx = x - ox, dy = y - oy, dz = z - oz;
            return dx * dx + dy * dy + dz * dz;
        }
    }
    private record HitParticle(double x, double y, double z, double vx, double vy, double vz, long time) {}
}
