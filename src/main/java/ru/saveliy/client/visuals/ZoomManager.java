package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import ru.saveliy.client.ui.RenderUtils;

public class ZoomManager {

    private static float currentZoom = 1.0f;
    private static float targetZoom = 3.2f; // Кратность приближения по умолчанию

    public static boolean isZooming() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!VisualConfig.zoomEnabled || client.player == null || client.currentScreen != null) {
            return false;
        }
        return GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
    }

    public static void onScroll(double vertical) {
        if (!isZooming()) return;
        targetZoom = (float) Math.max(1.5, Math.min(10.0, targetZoom + vertical * 0.45));
    }

    public static float getFovMultiplier(float delta) {
        float goal = isZooming() ? targetZoom : 1.0f;
        float speed = Math.min(1.0f, 0.25f * (delta > 0 ? delta : 1.0f));
        currentZoom = RenderUtils.lerp(currentZoom, goal, speed);
        return currentZoom;
    }

    public static double getSensitivityMultiplier() {
        return currentZoom > 1.05f ? (1.0 / Math.sqrt(currentZoom)) : 1.0;
    }
}
