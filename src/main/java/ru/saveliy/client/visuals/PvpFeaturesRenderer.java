package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import ru.saveliy.client.ui.RenderUtils;
import ru.saveliy.client.ui.ThemeManager;
import java.util.ArrayList;
import java.util.List;

public class PvpFeaturesRenderer {

    private static final List<Long> LEFT_CLICKS = new ArrayList<>();
    private static final List<Long> RIGHT_CLICKS = new ArrayList<>();
    private static boolean wasLeftDown = false, wasRightDown = false;

    public static void render(DrawContext context, MinecraftClient client, float speed) {
        if (client.player == null) return;
        updateCps(client);

        if (VisualConfig.crosshairEnabled && client.options.getPerspective().isFirstPerson()) {
            renderTacticalCrosshair(context, client);
        }
        if (VisualConfig.keystrokesEnabled) {
            renderKeystrokes(context, client, VisualConfig.keystrokesX, VisualConfig.keystrokesY);
        }
        if (VisualConfig.comboCounterEnabled) {
            renderComboCounter(context, client, VisualConfig.comboX, VisualConfig.comboY);
        }
        if (VisualConfig.arrayListEnabled) {
            renderArrayList(context, client);
        }
    }


    private static void updateCps(MinecraftClient client) {
        long now = System.currentTimeMillis();
        long win = client.getWindow().getHandle();
        boolean leftDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS && client.currentScreen == null;
        boolean rightDown = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS && client.currentScreen == null;

        if (leftDown && !wasLeftDown) LEFT_CLICKS.add(now);
        if (rightDown && !wasRightDown) RIGHT_CLICKS.add(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;

        LEFT_CLICKS.removeIf(t -> now - t > 1000L);
        RIGHT_CLICKS.removeIf(t -> now - t > 1000L);
    }

    /**
     * Статичный тактический PvP-прицел с 4 основными линиями, угловыми скобками и обводкой.
     */
    private static void renderTacticalCrosshair(DrawContext context, MinecraftClient client) {
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;

        boolean onTarget = client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity l && l.isAlive();
        int col = onTarget ? ThemeManager.primary() : 0xFFFFFFFF;

        int gap = 2;
        int len = 3;

        // 4 основные линии креста (верх, низ, лево, право)
        context.fill(cx, cy - gap - len, cx + 1, cy - gap, col);
        context.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + len, col);
        context.fill(cx - gap - len, cy, cx - gap, cy + 1, col);
        context.fill(cx + gap + 1, cy, cx + gap + 1 + len, cy + 1, col);

        // 4 мини-уголка
        int o = 3;
        int l = 2;

        // Верхний левый уголок
        context.fill(cx - o - l, cy - o - l, cx - o, cy - o - l + 1, col);
        context.fill(cx - o - l, cy - o - l + 1, cx - o - l + 1, cy - o, col);

        // Верхний правый уголок
        context.fill(cx + o + 1, cy - o - l, cx + o + 1 + l, cy - o - l + 1, col);
        context.fill(cx + o + l, cy - o - l + 1, cx + o + 1 + l, cy - o, col);

        // Нижний левый уголок
        context.fill(cx - o - l, cy + o + l, cx - o, cy + o + 1 + l, col);
        context.fill(cx - o - l, cy + o + 1, cx - o - l + 1, cy + o + l, col);

        // Нижний правый уголок
        context.fill(cx + o + 1, cy + o + l, cx + o + 1 + l, cy + o + 1 + l, col);
        context.fill(cx + o + l, cy + o + 1, cx + o + 1 + l, cy + o + l, col);
    }

    private static void renderKeystrokes(DrawContext context, MinecraftClient client, int x, int y) {
        int s = 22, g = 3;
        int acc = ThemeManager.primary();

        drawKey(context, client, "W", x + s + g, y, s, s, client.options.forwardKey.isPressed(), acc);
        drawKey(context, client, "A", x, y + s + g, s, s, client.options.leftKey.isPressed(), acc);
        drawKey(context, client, "S", x + s + g, y + s + g, s, s, client.options.backKey.isPressed(), acc);
        drawKey(context, client, "D", x + (s + g) * 2, y + s + g, s, s, client.options.rightKey.isPressed(), acc);

        int halfW = (s * 3 + g) / 2;
        int row3Y = y + (s + g) * 2;
        drawKey(context, client, LEFT_CLICKS.size() + " LMB", x, row3Y, halfW, 18, wasLeftDown, acc);
        drawKey(context, client, RIGHT_CLICKS.size() + " RMB", x + halfW + g, row3Y, halfW, 18, wasRightDown, acc);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient cl, String label, int x, int y, int w, int h, boolean pressed, int acc) {
        RenderUtils.drawIosCard(ctx, x, y, w, h, 6, pressed ? acc : 0xD80B0D14, pressed ? 0xAAFFFFFF : 0x555E5CE6);
        int tw = cl.textRenderer.getWidth(label);
        ctx.drawText(cl.textRenderer, label, x + (w - tw) / 2, y + (h - 7) / 2, 0xFFFFFFFF, false);
    }

        private static void renderComboCounter(DrawContext context, MinecraftClient client, int x, int y) {
        boolean isEditing = client.currentScreen instanceof HudEditorScreen;
        boolean recentlyHit = (System.currentTimeMillis() - VisualConfig.lastHitTime) < 4000L && VisualConfig.comboCount > 0;
        if (!recentlyHit && !isEditing) return;

        int combo = isEditing && !recentlyHit ? 4 : VisualConfig.comboCount;
        double range = isEditing && !recentlyHit ? 2.85 : VisualConfig.lastHitRange;

        String line1 = "Combo: " + combo + "x";
        String line2 = String.format("Reach: %.2f m", range);
        int w = 88, h = 28;

        RenderUtils.drawIosCard(context, x, y, w, h, 7, 0xE20B0D14, isEditing ? ThemeManager.primary() : ((0x66 << 24) | ThemeManager.secondaryRgb()));
        RenderUtils.fillRoundedRect(context, x + 5, y + 6, 4, 4, 2, ThemeManager.primary());
        context.drawText(client.textRenderer, line1, x + 13, y + 5, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, line2, x + 13, y + 15, 0xFF9AA5CE, false);
    }

    private static void renderArrayList(DrawContext context, MinecraftClient client) {
        List<String> active = new ArrayList<>();
        if (VisualConfig.autoSprintEnabled) active.add("AutoSprint");
        if (VisualConfig.keepSprintEnabled) active.add("KeepSprint");
        if (VisualConfig.targetEspEnabled) active.add("TargetESP");
        if (VisualConfig.killEffectEnabled) active.add("KillEffect");
        if (VisualConfig.fullbrightEnabled) active.add("Fullbright");
        if (VisualConfig.noHurtCamEnabled) active.add("NoHurtCam");
        if (VisualConfig.noFireOverlayEnabled) active.add("NoFireOverlay");
        if (VisualConfig.swingAnimEnabled) active.add("SwingAnim");
        if (VisualConfig.trailsEnabled) active.add("Trails");
        if (VisualConfig.jumpCirclesEnabled) active.add("JumpCircles");
        if (VisualConfig.hitParticlesEnabled) active.add("HitParticles");
        if (VisualConfig.crosshairEnabled) active.add("PvP Crosshair");
        if (VisualConfig.zoomEnabled) active.add("Zoom [C]");

        if (active.isEmpty()) return;

        // Сортируем от самого длинного названия к самому короткому (классическая лесенка)
        active.sort((a, b) -> Integer.compare(client.textRenderer.getWidth(b), client.textRenderer.getWidth(a)));

        int screenW = client.getWindow().getScaledWidth();
        if (VisualConfig.arrayListX == -1) {
            VisualConfig.arrayListX = screenW - 8;
        }

        int rightX = VisualConfig.arrayListX;
        int curY = VisualConfig.arrayListY;
        int prim = ThemeManager.primaryRgb();
        int sec = ThemeManager.secondaryRgb();
        double time = (System.currentTimeMillis() % 4000L) / 4000.0;

        for (int i = 0; i < active.size(); i++) {
            String name = active.get(i);
            int tw = client.textRenderer.getWidth(name);
            int boxW = tw + 11;
            int boxH = 13;
            int bx = rightX - boxW;

            float wave = (float) ((Math.sin((i * 0.45) + time * Math.PI * 2.0) + 1.0) * 0.5);
            int accent = (0xFF << 24) | RenderUtils.lerpColor(prim, sec, wave);

            context.fill(bx, curY, rightX, curY + boxH, 0xCC0B0D14);
            context.fill(rightX - 2, curY, rightX, curY + boxH, accent);
            context.drawText(client.textRenderer, name, bx + 4, curY + 3, 0xFFF2F2F7, false);
            curY += boxH;
        }
    }
}
