package ru.saveliy.client.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class VisualConfig {
    public static int themeIndex = 0;

    // HUD
    public static boolean watermarkEnabled = true;
    public static boolean targetHudEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean potionsEnabled = true;
    public static boolean cooldownsEnabled = true;
    public static boolean keystrokesEnabled = false;
    public static boolean comboCounterEnabled = true;
    public static boolean arrayListEnabled = true;

    // Визуалы и PvP-утилиты
    public static boolean targetEspEnabled = true;
    public static boolean trailsEnabled = true;
    public static boolean jumpCirclesEnabled = true;
    public static boolean hitParticlesEnabled = true;
    public static boolean killEffectEnabled = true;
    public static boolean crosshairEnabled = true;
    public static boolean hitSoundEnabled = true;
    public static boolean autoSprintEnabled = true;
    public static boolean keepSprintEnabled = true;
    public static boolean fullbrightEnabled = true;
    public static boolean noHurtCamEnabled = true;
    public static boolean noFireOverlayEnabled = true;
    public static boolean zoomEnabled = true;
    public static boolean swingAnimEnabled = true;

    // Координаты виджетов
    public static int watermarkX = 8, watermarkY = 8;
    public static int targetHudX = -1, targetHudY = -1;
    public static int potionsX = -1, potionsY = -1;
    public static int cooldownsX = -1, cooldownsY = -1;
    public static int keystrokesX = 8, keystrokesY = 110;
    public static int comboX = 8, comboY = 185;
    public static int arrayListX = -1, arrayListY = 8;

    // Динамические данные боя
    public static int comboCount = 0;
    public static double lastHitRange = 0.0;
    public static long lastHitTime = 0L;

    public static List<String> savedAlts = new ArrayList<>();
    public static LivingEntity currentTarget = null;
    public static long lastTargetTime = 0L;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("saveliyclient.json");

    public static void updateTarget(LivingEntity target) {
        if (target != null && target.isAlive()) {
            currentTarget = target;
            lastTargetTime = System.currentTimeMillis();
        }
    }

    public static void registerHit(LivingEntity target, double range) {
        updateTarget(target);
        if (System.currentTimeMillis() - lastHitTime > 4000L) {
            comboCount = 1;
        } else {
            comboCount++;
        }
        lastHitRange = range;
        lastHitTime = System.currentTimeMillis();
    }

    public static LivingEntity getActiveTarget() {
        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isRemoved()) return null;
        return (System.currentTimeMillis() - lastTargetTime > 3500L) ? null : currentTarget;
    }

    public static void save() {
        try { Files.writeString(CONFIG_PATH, GSON.toJson(new Data())); } catch (Exception ignored) {}
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) return;
            Data d = GSON.fromJson(Files.readString(CONFIG_PATH), Data.class);
            if (d == null) return;
            themeIndex = d.themeIndex;
            watermarkEnabled = d.watermarkEnabled; targetHudEnabled = d.targetHudEnabled;
            armorHudEnabled = d.armorHudEnabled; potionsEnabled = d.potionsEnabled;
            cooldownsEnabled = d.cooldownsEnabled; keystrokesEnabled = d.keystrokesEnabled;
            comboCounterEnabled = d.comboCounterEnabled; arrayListEnabled = d.arrayListEnabled;
            targetEspEnabled = d.targetEspEnabled; trailsEnabled = d.trailsEnabled;
            jumpCirclesEnabled = d.jumpCirclesEnabled; hitParticlesEnabled = d.hitParticlesEnabled;
            killEffectEnabled = d.killEffectEnabled; crosshairEnabled = d.crosshairEnabled;
            hitSoundEnabled = d.hitSoundEnabled; autoSprintEnabled = d.autoSprintEnabled;
            keepSprintEnabled = d.keepSprintEnabled; fullbrightEnabled = d.fullbrightEnabled;
            noHurtCamEnabled = d.noHurtCamEnabled; noFireOverlayEnabled = d.noFireOverlayEnabled;
            zoomEnabled = d.zoomEnabled; swingAnimEnabled = d.swingAnimEnabled;
            watermarkX = d.watermarkX; watermarkY = d.watermarkY;
            targetHudX = d.targetHudX; targetHudY = d.targetHudY;
            potionsX = d.potionsX; potionsY = d.potionsY;
            cooldownsX = d.cooldownsX; cooldownsY = d.cooldownsY;
            keystrokesX = d.keystrokesX; keystrokesY = d.keystrokesY;
            comboX = d.comboX; comboY = d.comboY;
            arrayListX = d.arrayListX; arrayListY = d.arrayListY;
            if (d.savedAlts != null) savedAlts = new ArrayList<>(d.savedAlts);
        } catch (Exception ignored) {}
    }

    private static class Data {
        int themeIndex = VisualConfig.themeIndex;
        boolean watermarkEnabled = VisualConfig.watermarkEnabled, targetHudEnabled = VisualConfig.targetHudEnabled;
        boolean armorHudEnabled = VisualConfig.armorHudEnabled, potionsEnabled = VisualConfig.potionsEnabled;
        boolean cooldownsEnabled = VisualConfig.cooldownsEnabled, keystrokesEnabled = VisualConfig.keystrokesEnabled;
        boolean comboCounterEnabled = VisualConfig.comboCounterEnabled, arrayListEnabled = VisualConfig.arrayListEnabled;
        boolean targetEspEnabled = VisualConfig.targetEspEnabled, trailsEnabled = VisualConfig.trailsEnabled;
        boolean jumpCirclesEnabled = VisualConfig.jumpCirclesEnabled, hitParticlesEnabled = VisualConfig.hitParticlesEnabled;
        boolean killEffectEnabled = VisualConfig.killEffectEnabled, crosshairEnabled = VisualConfig.crosshairEnabled;
        boolean hitSoundEnabled = VisualConfig.hitSoundEnabled, autoSprintEnabled = VisualConfig.autoSprintEnabled;
        boolean keepSprintEnabled = VisualConfig.keepSprintEnabled, fullbrightEnabled = VisualConfig.fullbrightEnabled;
        boolean noHurtCamEnabled = VisualConfig.noHurtCamEnabled, noFireOverlayEnabled = VisualConfig.noFireOverlayEnabled;
        boolean zoomEnabled = VisualConfig.zoomEnabled, swingAnimEnabled = VisualConfig.swingAnimEnabled;
        int watermarkX = VisualConfig.watermarkX, watermarkY = VisualConfig.watermarkY;
        int targetHudX = VisualConfig.targetHudX, targetHudY = VisualConfig.targetHudY;
        int potionsX = VisualConfig.potionsX, potionsY = VisualConfig.potionsY;
        int cooldownsX = VisualConfig.cooldownsX, cooldownsY = VisualConfig.cooldownsY;
        int keystrokesX = VisualConfig.keystrokesX, keystrokesY = VisualConfig.keystrokesY;
        int comboX = VisualConfig.comboX, comboY = VisualConfig.comboY;
        int arrayListX = VisualConfig.arrayListX, arrayListY = VisualConfig.arrayListY;
        List<String> savedAlts = VisualConfig.savedAlts;
    }
}
