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

    public static int targetHudX = -1;
    public static int targetHudY = -1;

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
        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isRemoved()) {
            return null;
        }
        if (System.currentTimeMillis() - lastTargetTime > 3500L) {
            return null;
        }
        return currentTarget;
    }

    public static void save() {
        try {
            ConfigData data = new ConfigData();
            data.watermarkEnabled = watermarkEnabled;
            data.targetHudEnabled = targetHudEnabled;
            data.targetEspEnabled = targetEspEnabled;
            data.armorHudEnabled = armorHudEnabled;
            data.jumpCirclesEnabled = jumpCirclesEnabled;
            data.targetHudX = targetHudX;
            data.targetHudY = targetHudY;
            data.savedAlts = savedAlts;
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (Exception ignored) {
        }
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) return;
            ConfigData data = GSON.fromJson(Files.readString(CONFIG_PATH), ConfigData.class);
            if (data != null) {
                watermarkEnabled = data.watermarkEnabled;
                targetHudEnabled = data.targetHudEnabled;
                targetEspEnabled = data.targetEspEnabled;
                armorHudEnabled = data.armorHudEnabled;
                jumpCirclesEnabled = data.jumpCirclesEnabled;
                targetHudX = data.targetHudX;
                targetHudY = data.targetHudY;
                if (data.savedAlts != null) {
                    savedAlts = new ArrayList<>(data.savedAlts);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static class ConfigData {
        boolean watermarkEnabled = true;
        boolean targetHudEnabled = true;
        boolean targetEspEnabled = true;
        boolean armorHudEnabled = true;
        boolean jumpCirclesEnabled = true;
        int targetHudX = -1;
        int targetHudY = -1;
        List<String> savedAlts = new ArrayList<>();
    }
}
