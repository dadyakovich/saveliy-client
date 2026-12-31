package ru.saveliy.client.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.saveliy.client.ui.RenderUtils;
import ru.saveliy.client.ui.ThemeManager;

public class HudEditorScreen extends Screen {

    private final Screen parent;
    private String draggedElement = null;
    private int dragOffsetX = 0, dragOffsetY = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Saveliy HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if ("targetHud".equals(draggedElement)) {
            VisualConfig.targetHudX = Math.max(4, Math.min(this.width - 118, mouseX - dragOffsetX));
            VisualConfig.targetHudY = Math.max(4, Math.min(this.height - 38, mouseY - dragOffsetY));
        } else if ("potions".equals(draggedElement)) {
            VisualConfig.potionsX = Math.max(4, Math.min(this.width - 122, mouseX - dragOffsetX));
            VisualConfig.potionsY = Math.max(4, Math.min(this.height - 50, mouseY - dragOffsetY));
        } else if ("cooldowns".equals(draggedElement)) {
            VisualConfig.cooldownsX = Math.max(4, Math.min(this.width - 118, mouseX - dragOffsetX));
            VisualConfig.cooldownsY = Math.max(4, Math.min(this.height - 40, mouseY - dragOffsetY));
        } else if ("watermark".equals(draggedElement)) {
            VisualConfig.watermarkX = Math.max(4, Math.min(this.width - 180, mouseX - dragOffsetX));
            VisualConfig.watermarkY = Math.max(4, Math.min(this.height - 44, mouseY - dragOffsetY));
        } else if ("keystrokes".equals(draggedElement)) {
            VisualConfig.keystrokesX = Math.max(4, Math.min(this.width - 76, mouseX - dragOffsetX));
            VisualConfig.keystrokesY = Math.max(4, Math.min(this.height - 72, mouseY - dragOffsetY));
        } else if ("combo".equals(draggedElement)) {
            VisualConfig.comboX = Math.max(4, Math.min(this.width - 92, mouseX - dragOffsetX));
            VisualConfig.comboY = Math.max(4, Math.min(this.height - 32, mouseY - dragOffsetY));
        } else if ("arrayList".equals(draggedElement)) {
            VisualConfig.arrayListX = Math.max(80, Math.min(this.width - 4, mouseX - dragOffsetX));
            VisualConfig.arrayListY = Math.max(4, Math.min(this.height - 60, mouseY - dragOffsetY));
        }

        String hint = "ЛКМ: перетащить любой виджет • ПКМ: сброс позиции";
        int hintW = this.textRenderer.getWidth(hint) + 24;
        int hintX = (this.width - hintW) / 2;
        RenderUtils.drawIosCard(context, hintX, 12, hintW, 22, 11, 0xDD0A0E1C, (0x88 << 24) | ThemeManager.secondaryRgb());
        context.drawText(this.textRenderer, hint, hintX + 12, 19, 0xFFF2F2F7, false);

        int btnW = 110, btnH = 26, btnX = (this.width - btnW) / 2, btnY = this.height - 42;
        boolean hovered = RenderUtils.isHovered(mouseX, mouseY, btnX, btnY, btnW, btnH);
        RenderUtils.drawIosCard(context, btnX, btnY, btnW, btnH, 10, hovered ? ThemeManager.primary() : ThemeManager.secondary(), 0xAAFFFFFF);
        String btnText = "Готово";
        context.drawText(this.textRenderer, btnText, btnX + (btnW - this.textRenderer.getWidth(btnText)) / 2, btnY + 9, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();

        int btnW = 110, btnH = 26, btnX = (this.width - btnW) / 2, btnY = this.height - 42;
        if (click.button() == 0 && RenderUtils.isHovered(mx, my, btnX, btnY, btnW, btnH)) {
            VisualConfig.save();
            if (this.client != null) this.client.setScreen(parent);
            return true;
        }

        if (VisualConfig.targetHudEnabled && VisualConfig.targetHudX != -1 && RenderUtils.isHovered(mx, my, VisualConfig.targetHudX, VisualConfig.targetHudY, 114, 34)) {
            if (click.button() == 0) { startDrag("targetHud", mx, my, VisualConfig.targetHudX, VisualConfig.targetHudY); return true; }
            if (click.button() == 1) { VisualConfig.targetHudX = (this.width / 2) + 16; VisualConfig.targetHudY = (this.height / 2) + 16; VisualConfig.save(); return true; }
        }
        if (VisualConfig.potionsEnabled && VisualConfig.potionsX != -1 && RenderUtils.isHovered(mx, my, VisualConfig.potionsX, VisualConfig.potionsY, 118, 48)) {
            if (click.button() == 0) { startDrag("potions", mx, my, VisualConfig.potionsX, VisualConfig.potionsY); return true; }
            if (click.button() == 1) { VisualConfig.potionsX = this.width - 126; VisualConfig.potionsY = this.height / 2 - 15; VisualConfig.save(); return true; }
        }
        if (VisualConfig.cooldownsEnabled && VisualConfig.cooldownsX != -1 && RenderUtils.isHovered(mx, my, VisualConfig.cooldownsX, VisualConfig.cooldownsY, 114, 38)) {
            if (click.button() == 0) { startDrag("cooldowns", mx, my, VisualConfig.cooldownsX, VisualConfig.cooldownsY); return true; }
            if (click.button() == 1) { VisualConfig.cooldownsX = 8; VisualConfig.cooldownsY = 54; VisualConfig.save(); return true; }
        }
        if (VisualConfig.watermarkEnabled && RenderUtils.isHovered(mx, my, VisualConfig.watermarkX, VisualConfig.watermarkY, 180, 42)) {
            if (click.button() == 0) { startDrag("watermark", mx, my, VisualConfig.watermarkX, VisualConfig.watermarkY); return true; }
            if (click.button() == 1) { VisualConfig.watermarkX = 8; VisualConfig.watermarkY = 8; VisualConfig.save(); return true; }
        }
        if (VisualConfig.keystrokesEnabled && RenderUtils.isHovered(mx, my, VisualConfig.keystrokesX, VisualConfig.keystrokesY, 72, 68)) {
            if (click.button() == 0) { startDrag("keystrokes", mx, my, VisualConfig.keystrokesX, VisualConfig.keystrokesY); return true; }
            if (click.button() == 1) { VisualConfig.keystrokesX = 8; VisualConfig.keystrokesY = 110; VisualConfig.save(); return true; }
        }
        if (VisualConfig.comboCounterEnabled && RenderUtils.isHovered(mx, my, VisualConfig.comboX, VisualConfig.comboY, 88, 28)) {
            if (click.button() == 0) { startDrag("combo", mx, my, VisualConfig.comboX, VisualConfig.comboY); return true; }
            if (click.button() == 1) { VisualConfig.comboX = 8; VisualConfig.comboY = 185; VisualConfig.save(); return true; }
        }
        if (VisualConfig.arrayListEnabled && VisualConfig.arrayListX != -1 && RenderUtils.isHovered(mx, my, VisualConfig.arrayListX - 80, VisualConfig.arrayListY, 80, 90)) {
            if (click.button() == 0) { startDrag("arrayList", mx, my, VisualConfig.arrayListX, VisualConfig.arrayListY); return true; }
            if (click.button() == 1) { VisualConfig.arrayListX = this.width - 8; VisualConfig.arrayListY = 8; VisualConfig.save(); return true; }
        }

        return super.mouseClicked(click, doubled);
    }

    private void startDrag(String name, double mx, double my, int curX, int curY) {
        draggedElement = name; dragOffsetX = (int) mx - curX; dragOffsetY = (int) my - curY;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && draggedElement != null) { draggedElement = null; VisualConfig.save(); }
        return super.mouseReleased(click);
    }

    @Override
    public void close() { if (this.client != null) this.client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
