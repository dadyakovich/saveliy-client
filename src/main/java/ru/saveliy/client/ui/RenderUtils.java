package ru.saveliy.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public class RenderUtils {

    public static final int ACCENT_PRIMARY = 0xFF0A84FF;
    public static final int ACCENT_SECONDARY = 0xFF5E5CE6;
    public static final int ACCENT_GLOW = 0x445E5CE6;

    private static final Identifier CIRCLE_TEX_ID = Identifier.of("saveliyclient", "dynamic/smooth_circle");
    private static boolean textureInitialized = false;
    private static final int TEX_SIZE = 64;
    private static final int HALF_TEX = 32;

    private static void ensureTexture() {
        if (textureInitialized) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getTextureManager() == null) return;

        NativeImage image = new NativeImage(TEX_SIZE, TEX_SIZE, false);
        double r = HALF_TEX - 0.5;
        double rSq = r * r;

        // Один раз генерируем идеальный круг с SSAA 4x4 в видеопамяти
        for (int y = 0; y < TEX_SIZE; y++) {
            for (int x = 0; x < TEX_SIZE; x++) {
                int hits = 0;
                for (int sx = 0; sx < 4; sx++) {
                    for (int sy = 0; sy < 4; sy++) {
                        double dx = (x + (sx + 0.5) * 0.25) - HALF_TEX;
                        double dy = (y + (sy + 0.5) * 0.25) - HALF_TEX;
                        if (dx * dx + dy * dy <= rSq) {
                            hits++;
                        }
                    }
                }
                int alpha = (255 * hits) / 16;
                int abgr = (alpha << 24) | 0x00FFFFFF;
                image.setColor(x, y, abgr);
            }
        }

        NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> "saveliy_smooth_circle", image);
        client.getTextureManager().registerTexture(CIRCLE_TEX_ID, texture);
        textureInitialized = true;
    }

    public static void drawIosCard(DrawContext context, int x, int y, int width, int height, int radius, int bgColor, int borderColor) {
        fillRoundedRect(context, x, y, width, height, radius, bgColor);
        if (width > radius * 2) {
            context.fill(x + radius, y, x + width - radius, y + 1, borderColor);
            context.fill(x + radius, y + height - 1, x + width - radius, y + height, (borderColor & 0x00FFFFFF) | 0x22000000);
        }
    }

    public static void drawClientLogo(DrawContext context, int centerX, int topY, int size) {
        int x = centerX - size / 2;
        int radius = size / 4 + 2;

        fillRoundedRect(context, x - 2, topY - 2, size + 4, size + 4, radius + 2, 0x335E5CE6);
        fillRoundedRect(context, x, topY, size, size, radius, ACCENT_SECONDARY);
        fillRoundedRect(context, x + 1, topY + 1, size - 2, size - 2, Math.max(2, radius - 1), ACCENT_PRIMARY);

        if (size > 16) {
            context.fill(x + radius, topY + 1, x + size - radius, topY + 2, 0x99FFFFFF);
        }

        // Адаптивная отрисовка буквы "S" (тонкие 1px линии для мини-логотипа в Watermark)
        int p = size <= 16 ? 3 : size / 4;
        int w = size - p * 2;
        int h = size <= 16 ? 1 : Math.max(2, size / 10);
        int midY = topY + size / 2;

        // Верхняя перекладина
        context.fill(x + p, topY + p, x + p + w, topY + p + h, 0xFFFFFFFF);
        // Левая верхняя стенка
        context.fill(x + p, topY + p, x + p + h, midY + (h > 1 ? 1 : 0), 0xFFFFFFFF);
        // Средняя перекладина
        context.fill(x + p, midY - (h / 2), x + p + w, midY - (h / 2) + h, 0xFFFFFFFF);
        // Правая нижняя стенка
        context.fill(x + p + w - h, midY, x + p + w, topY + size - p, 0xFFFFFFFF);
        // Нижняя перекладина
        context.fill(x + p, topY + size - p - h, x + p + w, topY + size - p, 0xFFFFFFFF);
    }


    public static void drawClientBackground(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, 0xFF070913, 0xFF11162B);
        context.fillGradient(0, 0, width, height / 2, 0x335E5CE6, 0x00000000);
        context.fillGradient(0, height / 2, width, height, 0x00000000, 0x2A0A84FF);
    }

    /**
     * Мгновенная отрисовка закругленного прямоугольника силами GPU (через 9-patch текстуру).
     */
    public static void fillRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0 || ((color >>> 24) & 0xFF) == 0) return;

        ensureTexture();
        if (!textureInitialized) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        int r = Math.min(radius, Math.min(width / 2, height / 2));

        // Центральный и боковые прямоугольники (быстрый batching)
        if (width > r * 2) {
            context.fill(x + r, y, x + width - r, y + height, color);
        }
        if (height > r * 2 && r > 0) {
            context.fill(x, y + r, x + r, y + height - r, color);
            context.fill(x + width - r, y + r, x + width, y + height - r, color);
        }

        if (r <= 0) return;

        // 4 сглаженных угла одной текстурой на GPU (всего 4 вызова вместо сотен циклов)
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_TEX_ID, x, y, 0f, 0f, r, r, HALF_TEX, HALF_TEX, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_TEX_ID, x + width - r, y, (float) HALF_TEX, 0f, r, r, HALF_TEX, HALF_TEX, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_TEX_ID, x, y + height - r, 0f, (float) HALF_TEX, r, r, HALF_TEX, HALF_TEX, TEX_SIZE, TEX_SIZE, color);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_TEX_ID, x + width - r, y + height - r, (float) HALF_TEX, (float) HALF_TEX, r, r, HALF_TEX, HALF_TEX, TEX_SIZE, TEX_SIZE, color);
    }

    /**
     * Сверхбыстрая отрисовка целого гладкого круга одним вызовом GPU (идеально для TargetESP).
     */
    public static void drawSmoothCircle(DrawContext context, int centerX, int centerY, int diameter, int color) {
        if (diameter <= 0 || ((color >>> 24) & 0xFF) == 0) return;
        ensureTexture();
        int half = diameter / 2;
        if (!textureInitialized) {
            context.fill(centerX - half, centerY - half, centerX + half, centerY + half, color);
            return;
        }
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE_TEX_ID, centerX - half, centerY - half, 0f, 0f, diameter, diameter, TEX_SIZE, TEX_SIZE, TEX_SIZE, TEX_SIZE, color);
    }

    public static boolean isHovered(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public static float lerp(float current, float target, float speed) {
        return current + (target - current) * speed;
    }

    public static int lerpColor(int startColor, int endColor, float progress) {
        if (progress <= 0.0f) return startColor;
        if (progress >= 1.0f) return endColor;
        int a1 = (startColor >>> 24) & 0xFF;
        int r1 = (startColor >>> 16) & 0xFF;
        int g1 = (startColor >>> 8) & 0xFF;
        int b1 = startColor & 0xFF;

        int a2 = (endColor >>> 24) & 0xFF;
        int r2 = (endColor >>> 16) & 0xFF;
        int g2 = (endColor >>> 8) & 0xFF;
        int b2 = endColor & 0xFF;

        int a = Math.round(a1 + (a2 - a1) * progress);
        int r = Math.round(r1 + (r2 - r1) * progress);
        int g = Math.round(g1 + (g2 - g1) * progress);
        int b = Math.round(b1 + (b2 - b1) * progress);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

        /**
     * Рисует скругленную рамку-маску поверх квадратной аватарки, делая её углы плавными.
     */
    public static void drawRoundedFrame(DrawContext context, int x, int y, int width, int height, int radius, int frameColor, int borderColor) {
        if (radius <= 0) return;
        int r = Math.min(radius, Math.min(width / 2, height / 2));
        int baseAlpha = (frameColor >>> 24) & 0xFF;
        int rgb = frameColor & 0x00FFFFFF;
        double rSq = r * r;

        for (int i = 0; i < r; i++) {
            for (int j = 0; j < r; j++) {
                int outsideHits = 0;
                for (int sx = 0; sx < 4; sx++) {
                    for (int sy = 0; sy < 4; sy++) {
                        double dx = r - (i + (sx + 0.5) * 0.25);
                        double dy = r - (j + (sy + 0.5) * 0.25);
                        if (dx * dx + dy * dy > rSq) {
                            outsideHits++;
                        }
                    }
                }
                if (outsideHits > 0) {
                    int alpha = (baseAlpha * outsideHits) / 16;
                    int col = (alpha << 24) | rgb;
                    context.fill(x + i, y + j, x + i + 1, y + j + 1, col);
                    context.fill(x + width - i - 1, y + j, x + width - i, y + j + 1, col);
                    context.fill(x + i, y + height - j - 1, x + i + 1, y + height - j, col);
                    context.fill(x + width - i - 1, y + height - j - 1, x + width - i, y + height - j, col);
                }
            }
        }
    }

}
