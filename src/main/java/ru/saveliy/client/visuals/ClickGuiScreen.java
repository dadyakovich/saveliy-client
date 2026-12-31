package ru.saveliy.client.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.saveliy.client.ui.RenderUtils;
import ru.saveliy.client.ui.ThemeManager;

public class ClickGuiScreen extends Screen {

    private int px = -1, py = -1, dragX = 0, dragY = 0;
    private boolean dragging = false;
    private int tab = 0; // 0 = Интерфейс, 1 = Визуалы 3D, 2 = PvP Утилиты

    public ClickGuiScreen() {
        super(Text.literal("Saveliy ClickGUI"));
    }

    @Override
    protected void init() {
        super.init();
        if (px == -1 || py == -1) {
            px = (this.width - 384) / 2;
            py = (this.height - 252) / 2;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (dragging) { px = mouseX - dragX; py = mouseY - dragY; }

        int w = 384, h = 252;
        int prim = ThemeManager.primary();
        int secRgb = ThemeManager.secondaryRgb();

        RenderUtils.drawIosCard(context, px, py, w, h, 14, 0xF00B0D14, (0x66 << 24) | secRgb);
        RenderUtils.fillRoundedRect(context, px + 1, py + 1, 102, h - 2, 13, 0xCC0F121D);
        context.fill(px + 103, py + 10, px + 104, py + h - 10, 0x22FFFFFF);

        RenderUtils.drawClientLogo(context, px + 22, py + 14, 18);
        context.drawText(this.textRenderer, "Saveliy", px + 36, py + 15, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, "v1.3.0", px + 36, py + 25, prim, false);

        drawTab(context, "Интерфейс", px + 8, py + 48, 88, tab == 0, mouseX, mouseY);
        drawTab(context, "Визуалы 3D", px + 8, py + 76, 88, tab == 1, mouseX, mouseY);
        drawTab(context, "PvP Утилиты", px + 8, py + 104, 88, tab == 2, mouseX, mouseY);

        int themeY = py + h - 64;
        boolean themeHov = RenderUtils.isHovered(mouseX, mouseY, px + 8, themeY, 88, 24);
        RenderUtils.drawIosCard(context, px + 8, themeY, 88, 24, 7, themeHov ? 0xDD1A1F33 : 0xAA121624, (0x88 << 24) | ThemeManager.primaryRgb());
        RenderUtils.fillRoundedRect(context, px + 14, themeY + 8, 8, 8, 4, prim);
        context.drawText(this.textRenderer, ThemeManager.current().title.split(" ")[0], px + 26, themeY + 8, 0xFFFFFFFF, false);

        int btnY = py + h - 34;
        boolean hov = RenderUtils.isHovered(mouseX, mouseY, px + 8, btnY, 88, 24);
        RenderUtils.drawIosCard(context, px + 8, btnY, 88, 24, 7, hov ? prim : ((0xCC << 24) | secRgb), 0x66FFFFFF);
        context.drawText(this.textRenderer, "Позиция HUD", px + 18, btnY + 8, 0xFFFFFFFF, false);

        int cx1 = px + 114, cx2 = px + 246, cw = 126;
        if (tab == 0) {
            drawMod(context, "Watermark", VisualConfig.watermarkEnabled, cx1, py + 16, cw, mouseX, mouseY);
            drawMod(context, "TargetHUD", VisualConfig.targetHudEnabled, cx2, py + 16, cw, mouseX, mouseY);
            drawMod(context, "Armor & Totems", VisualConfig.armorHudEnabled, cx1, py + 56, cw, mouseX, mouseY);
            drawMod(context, "Cooldowns", VisualConfig.cooldownsEnabled, cx2, py + 56, cw, mouseX, mouseY);
            drawMod(context, "Active Potions", VisualConfig.potionsEnabled, cx1, py + 96, cw, mouseX, mouseY);
            drawMod(context, "Keystrokes", VisualConfig.keystrokesEnabled, cx2, py + 96, cw, mouseX, mouseY);
            drawMod(context, "Combo & Reach", VisualConfig.comboCounterEnabled, cx1, py + 136, cw, mouseX, mouseY);
            drawMod(context, "ArrayList", VisualConfig.arrayListEnabled, cx2, py + 136, cw, mouseX, mouseY);
        } else if (tab == 1) {
            drawMod(context, "TargetESP", VisualConfig.targetEspEnabled, cx1, py + 16, cw, mouseX, mouseY);
            drawMod(context, "Trails", VisualConfig.trailsEnabled, cx2, py + 16, cw, mouseX, mouseY);
            drawMod(context, "JumpCircles", VisualConfig.jumpCirclesEnabled, cx1, py + 56, cw, mouseX, mouseY);
            drawMod(context, "HitParticles", VisualConfig.hitParticlesEnabled, cx2, py + 56, cw, mouseX, mouseY);
            drawMod(context, "KillEffect", VisualConfig.killEffectEnabled, cx1, py + 96, cw, mouseX, mouseY);
            drawMod(context, "PvP Crosshair", VisualConfig.crosshairEnabled, cx2, py + 96, cw, mouseX, mouseY);
            drawMod(context, "HitSound", VisualConfig.hitSoundEnabled, cx1, py + 136, cw, mouseX, mouseY);
        } else {
            drawMod(context, "AutoSprint", VisualConfig.autoSprintEnabled, cx1, py + 16, cw, mouseX, mouseY);
            drawMod(context, "KeepSprint", VisualConfig.keepSprintEnabled, cx2, py + 16, cw, mouseX, mouseY);
            drawMod(context, "Fullbright", VisualConfig.fullbrightEnabled, cx1, py + 56, cw, mouseX, mouseY);
            drawMod(context, "NoHurtCam", VisualConfig.noHurtCamEnabled, cx2, py + 56, cw, mouseX, mouseY);
            drawMod(context, "NoFireOverlay", VisualConfig.noFireOverlayEnabled, cx1, py + 96, cw, mouseX, mouseY);
            drawMod(context, "Zoom (C)", VisualConfig.zoomEnabled, cx2, py + 96, cw, mouseX, mouseY);
            drawMod(context, "SwingAnim", VisualConfig.swingAnimEnabled, cx1, py + 136, cw, mouseX, mouseY);
        }
    }

    private void drawTab(DrawContext ctx, String name, int x, int y, int w, boolean active, int mx, int my) {
        boolean hov = RenderUtils.isHovered(mx, my, x, y, w, 22);
        int bg = active ? ((0x55 << 24) | ThemeManager.secondaryRgb()) : (hov ? 0x22FFFFFF : 0x00000000);
        if (bg != 0) RenderUtils.fillRoundedRect(ctx, x, y, w, 22, 6, bg);
        ctx.drawText(this.textRenderer, name, x + 7, y + 7, active ? 0xFFFFFFFF : 0xFF8E96B8, false);
    }

    private void drawMod(DrawContext ctx, String name, boolean on, int x, int y, int w, int mx, int my) {
        boolean hov = RenderUtils.isHovered(mx, my, x, y, w, 32);
        int border = on ? ((0x88 << 24) | ThemeManager.primaryRgb()) : ((0x33 << 24) | ThemeManager.secondaryRgb());
        RenderUtils.drawIosCard(ctx, x, y, w, 32, 8, hov ? 0xDD171B2B : 0xAA111522, border);
        ctx.drawText(this.textRenderer, name, x + 8, y + 12, on ? 0xFFFFFFFF : 0xFFA0A8C8, false);

        int sw = 26, sh = 14, sx = x + w - sw - 7, sy = y + 9;
        RenderUtils.fillRoundedRect(ctx, sx, sy, sw, sh, 7, on ? ThemeManager.primary() : 0xFF252A40);
        RenderUtils.fillRoundedRect(ctx, on ? (sx + sw - 12) : (sx + 2), sy + 2, 10, 10, 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();

        if (RenderUtils.isHovered(mx, my, px + 8, py + 48, 88, 22)) { tab = 0; return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 76, 88, 22)) { tab = 1; return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 104, 88, 22)) { tab = 2; return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 188, 88, 24)) { ThemeManager.nextTheme(); return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 218, 88, 24)) {
            if (this.client != null) { VisualConfig.targetHudEnabled = true; this.client.setScreen(new HudEditorScreen(this)); }
            return true;
        }

        int cx1 = px + 114, cx2 = px + 246, cw = 126;
        if (tab == 0) {
            if (toggle(mx, my, cx1, py + 16, cw)) { VisualConfig.watermarkEnabled = !VisualConfig.watermarkEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 16, cw)) { VisualConfig.targetHudEnabled = !VisualConfig.targetHudEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 56, cw)) { VisualConfig.armorHudEnabled = !VisualConfig.armorHudEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 56, cw)) { VisualConfig.cooldownsEnabled = !VisualConfig.cooldownsEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 96, cw)) { VisualConfig.potionsEnabled = !VisualConfig.potionsEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 96, cw)) { VisualConfig.keystrokesEnabled = !VisualConfig.keystrokesEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 136, cw)) { VisualConfig.comboCounterEnabled = !VisualConfig.comboCounterEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 136, cw)) { VisualConfig.arrayListEnabled = !VisualConfig.arrayListEnabled; return saveAndTrue(); }
        } else if (tab == 1) {
            if (toggle(mx, my, cx1, py + 16, cw)) { VisualConfig.targetEspEnabled = !VisualConfig.targetEspEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 16, cw)) { VisualConfig.trailsEnabled = !VisualConfig.trailsEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 56, cw)) { VisualConfig.jumpCirclesEnabled = !VisualConfig.jumpCirclesEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 56, cw)) { VisualConfig.hitParticlesEnabled = !VisualConfig.hitParticlesEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 96, cw)) { VisualConfig.killEffectEnabled = !VisualConfig.killEffectEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 96, cw)) { VisualConfig.crosshairEnabled = !VisualConfig.crosshairEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 136, cw)) { VisualConfig.hitSoundEnabled = !VisualConfig.hitSoundEnabled; return saveAndTrue(); }
        } else {
            if (toggle(mx, my, cx1, py + 16, cw)) { VisualConfig.autoSprintEnabled = !VisualConfig.autoSprintEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 16, cw)) { VisualConfig.keepSprintEnabled = !VisualConfig.keepSprintEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 56, cw)) { VisualConfig.fullbrightEnabled = !VisualConfig.fullbrightEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 56, cw)) { VisualConfig.noHurtCamEnabled = !VisualConfig.noHurtCamEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 96, cw)) { VisualConfig.noFireOverlayEnabled = !VisualConfig.noFireOverlayEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 96, cw)) { VisualConfig.zoomEnabled = !VisualConfig.zoomEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 136, cw)) { VisualConfig.swingAnimEnabled = !VisualConfig.swingAnimEnabled; return saveAndTrue(); }
        }

        if (RenderUtils.isHovered(mx, my, px, py, 384, 36)) {
            dragging = true;
            dragX = (int) mx - px;
            dragY = (int) my - py;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean toggle(double mx, double my, int x, int y, int w) {
        return RenderUtils.isHovered(mx, my, x, y, w, 32);
    }

    private boolean saveAndTrue() {
        VisualConfig.save();
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}