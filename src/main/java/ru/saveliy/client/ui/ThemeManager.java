package ru.saveliy.client.ui;

import ru.saveliy.client.visuals.VisualConfig;

public class ThemeManager {

    public enum Theme {
        INDIGO("Indigo Blue", 0xFF0A84FF, 0xFF5E5CE6),
        CRIMSON("Crimson Red", 0xFFFF3B30, 0xFFB81D38),
        EMERALD("Emerald Mint", 0xFF32D74B, 0xFF0B8A4E),
        VIOLET("Cyber Violet", 0xFFBF5AF2, 0xFF7D3CF8),
        MONO("Monochrome", 0xFFFFFFFF, 0xFF8E8E93);

        public final String title;
        public final int primary;
        public final int secondary;

        Theme(String title, int primary, int secondary) {
            this.title = title;
            this.primary = primary;
            this.secondary = secondary;
        }
    }

    public static Theme current() {
        Theme[] values = Theme.values();
        int idx = VisualConfig.themeIndex;
        if (idx < 0 || idx >= values.length) return Theme.INDIGO;
        return values[idx];
    }

    public static void nextTheme() {
        VisualConfig.themeIndex = (VisualConfig.themeIndex + 1) % Theme.values().length;
        VisualConfig.save();
    }

    public static int primary() { return current().primary; }
    public static int secondary() { return current().secondary; }
    public static int primaryRgb() { return current().primary & 0x00FFFFFF; }
    public static int secondaryRgb() { return current().secondary & 0x00FFFFFF; }
}
