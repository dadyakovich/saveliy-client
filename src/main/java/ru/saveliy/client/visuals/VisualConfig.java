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
    public static boolean watermarkEnabled = true;
    public static boolean targetHudEnabled = true;
    public static boolean targetEspEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean jumpCirclesEnabled = true;
    public static boolean potionsEnabled = true;
    public static boolean cooldownsEnabled = true;
    public static boolean hitParticlesEnabled = true;

    // Координаты перетаскиваемых HUD-виджетов (-1 = позиция по умолчанию)
    public static int targetHudX = -1, targetHudY = -1;
    public static int potionsX = -1, potionsY = -1;
    public static int cooldownsX = -1, cooldownsY = -1;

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

    public static LivingEntity getActiveTarget() {
        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isRemoved()) return null;
        return (System.currentTimeMillis() - lastTargetTime > 3500L) ? null : currentTarget;
    }

    public static void save() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(new Data()));
        } catch (Exception ignored) {}
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) return;
            Data d = GSON.fromJson(Files.readString(CONFIG_PATH), Data.class);
            if (d == null) return;
            watermarkEnabled = d.watermarkEnabled; targetHudEnabled = d.targetHudEnabled;
            targetEspEnabled = d.targetEspEnabled; armorHudEnabled = d.armorHudEnabled;
            jumpCirclesEnabled = d.jumpCirclesEnabled; potionsEnabled = d.potionsEnabled;
            cooldownsEnabled = d.cooldownsEnabled; hitParticlesEnabled = d.hitParticlesEnabled;
            targetHudX = d.targetHudX; targetHudY = d.targetHudY;
            potionsX = d.potionsX; potionsY = d.potionsY;
            cooldownsX = d.cooldownsX; cooldownsY = d.cooldownsY;
            if (d.savedAlts != null) savedAlts = new ArrayList<>(d.savedAlts);
        } catch (Exception ignored) {}
    }

    private static class Data {
        boolean watermarkEnabled = VisualConfig.watermarkEnabled, targetHudEnabled = VisualConfig.targetHudEnabled;
        boolean targetEspEnabled = VisualConfig.targetEspEnabled, armorHudEnabled = VisualConfig.armorHudEnabled;
        boolean jumpCirclesEnabled = VisualConfig.jumpCirclesEnabled, potionsEnabled = VisualConfig.potionsEnabled;
        boolean cooldownsEnabled = VisualConfig.cooldownsEnabled, hitParticlesEnabled = VisualConfig.hitParticlesEnabled;
        int targetHudX = VisualConfig.targetHudX, targetHudY = VisualConfig.targetHudY;
        int potionsX = VisualConfig.potionsX, potionsY = VisualConfig.potionsY;
        int cooldownsX = VisualConfig.cooldownsX, cooldownsY = VisualConfig.cooldownsY;
        List<String> savedAlts = VisualConfig.savedAlts;
    }
}
