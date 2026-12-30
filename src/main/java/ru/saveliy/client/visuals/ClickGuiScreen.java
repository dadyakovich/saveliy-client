package ru.saveliy.client.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.saveliy.client.ui.RenderUtils;

public class ClickGuiScreen extends Screen {

    private int px = -1, py = -1, dragX = 0, dragY = 0;
    private boolean dragging = false;
    private int tab = 0; // 0 = HUD, 1 = Мир

    public ClickGuiScreen() {
        super(Text.literal("Saveliy ClickGUI"));
    }

    @Override
    protected void init() {
        super.init();
        if (px == -1 || py == -1) {
            px = (this.width - 376) / 2;
            py = (this.height - 236) / 2;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (dragging) { px = mouseX - dragX; py = mouseY - dragY; }

        int w = 376, h = 236;
        RenderUtils.drawIosCard(context, px, py, w, h, 14, 0xF00B0D14, 0x665E5CE6);
        RenderUtils.fillRoundedRect(context, px + 1, py + 1, 96, h - 2, 13, 0xCC0F121D);
        context.fill(px + 97, py + 10, px + 98, py + h - 10, 0x22FFFFFF);

        RenderUtils.drawClientLogo(context, px + 22, py + 14, 18);
        context.drawText(this.textRenderer, "Saveliy", px + 36, py + 15, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, "v1.1", px + 36, py + 25, 0xFF7B8BFF, false);

        drawTab(context, "Интерфейс", px + 8, py + 48, 82, tab == 0, mouseX, mouseY);
        drawTab(context, "Визуалы 3D", px + 8, py + 76, 82, tab == 1, mouseX, mouseY);

        int btnY = py + h - 34;
        boolean hov = RenderUtils.isHovered(mouseX, mouseY, px + 8, btnY, 82, 24);
        RenderUtils.drawIosCard(context, px + 8, btnY, 82, 24, 7, hov ? 0xFF0A84FF : 0xCC5E5CE6, 0x66FFFFFF);
        context.drawText(this.textRenderer, "Позиция HUD", px + 15, btnY + 8, 0xFFFFFFFF, false);

        int cx1 = px + 108, cx2 = px + 240, cw = 126;
        if (tab == 0) {
            drawMod(context, "Watermark", VisualConfig.watermarkEnabled, cx1, py + 16, cw, mouseX, mouseY);
            drawMod(context, "TargetHUD", VisualConfig.targetHudEnabled, cx2, py + 16, cw, mouseX, mouseY);
            drawMod(context, "Armor & Totems", VisualConfig.armorHudEnabled, cx1, py + 56, cw, mouseX, mouseY);
            drawMod(context, "Cooldowns", VisualConfig.cooldownsEnabled, cx2, py + 56, cw, mouseX, mouseY);
            drawMod(context, "Active Potions", VisualConfig.potionsEnabled, cx1, py + 96, cw, mouseX, mouseY);
        } else {
            drawMod(context, "TargetESP", VisualConfig.targetEspEnabled, cx1, py + 16, cw, mouseX, mouseY);
            drawMod(context, "JumpCircles", VisualConfig.jumpCirclesEnabled, cx2, py + 16, cw, mouseX, mouseY);
            drawMod(context, "HitParticles", VisualConfig.hitParticlesEnabled, cx1, py + 56, cw, mouseX, mouseY);
        }

    }

    private void drawTab(DrawContext ctx, String name, int x, int y, int w, boolean active, int mx, int my) {
        boolean hov = RenderUtils.isHovered(mx, my, x, y, w, 22);
        int bg = active ? 0x555E5CE6 : (hov ? 0x22FFFFFF : 0x00000000);
        if (bg != 0) RenderUtils.fillRoundedRect(ctx, x, y, w, 22, 6, bg);
        ctx.drawText(this.textRenderer, name, x + 8, y + 7, active ? 0xFFFFFFFF : 0xFF8E96B8, false);
    }

    private void drawMod(DrawContext ctx, String name, boolean on, int x, int y, int w, int mx, int my) {
        boolean hov = RenderUtils.isHovered(mx, my, x, y, w, 32);
        RenderUtils.drawIosCard(ctx, x, y, w, 32, 8, hov ? 0xDD171B2B : 0xAA111522, on ? 0x770A84FF : 0x335E5CE6);
        ctx.drawText(this.textRenderer, name, x + 8, y + 12, on ? 0xFFFFFFFF : 0xFFA0A8C8, false);

        int sw = 26, sh = 14, sx = x + w - sw - 7, sy = y + 9;
        RenderUtils.fillRoundedRect(ctx, sx, sy, sw, sh, 7, on ? 0xFF0A84FF : 0xFF252A40);
        RenderUtils.fillRoundedRect(ctx, on ? (sx + sw - 12) : (sx + 2), sy + 2, 10, 10, 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();

        if (RenderUtils.isHovered(mx, my, px + 8, py + 48, 82, 22)) { tab = 0; return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 76, 82, 22)) { tab = 1; return true; }
        if (RenderUtils.isHovered(mx, my, px + 8, py + 202, 82, 24)) {
            if (this.client != null) { VisualConfig.targetHudEnabled = true; this.client.setScreen(new HudEditorScreen(this)); }
            return true;
        }

        int cx1 = px + 108, cx2 = px + 240, cw = 126;
        if (tab == 0) {
            if (toggle(mx, my, cx1, py + 16, cw)) { VisualConfig.watermarkEnabled = !VisualConfig.watermarkEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 16, cw)) { VisualConfig.targetHudEnabled = !VisualConfig.targetHudEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 56, cw)) { VisualConfig.armorHudEnabled = !VisualConfig.armorHudEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 56, cw)) { VisualConfig.cooldownsEnabled = !VisualConfig.cooldownsEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 96, cw)) { VisualConfig.potionsEnabled = !VisualConfig.potionsEnabled; return saveAndTrue(); }
        } else {
            if (toggle(mx, my, cx1, py + 16, cw)) { VisualConfig.targetEspEnabled = !VisualConfig.targetEspEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx2, py + 16, cw)) { VisualConfig.jumpCirclesEnabled = !VisualConfig.jumpCirclesEnabled; return saveAndTrue(); }
            if (toggle(mx, my, cx1, py + 56, cw)) { VisualConfig.hitParticlesEnabled = !VisualConfig.hitParticlesEnabled; return saveAndTrue(); }
        }


        if (RenderUtils.isHovered(mx, my, px, py, 376, 36)) {
            dragging = true; dragX = (int) mx - px; dragY = (int) my - py; return true;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean toggle(double mx, double my, int x, int y, int w) { return RenderUtils.isHovered(mx, my, x, y, w, 32); }
    private boolean saveAndTrue() { VisualConfig.save(); return true; }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() { return false; }
}
