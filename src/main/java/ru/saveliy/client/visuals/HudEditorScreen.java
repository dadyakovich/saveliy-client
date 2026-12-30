package ru.saveliy.client.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.saveliy.client.ui.RenderUtils;

public class HudEditorScreen extends Screen {

    private final Screen parent;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Saveliy HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отключаем стандартный блюр Minecraft 1.21+, чтобы HUD был идеально чётким!
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (dragging) {
            VisualConfig.targetHudX = Math.max(4, Math.min(this.width - 132, mouseX - dragOffsetX));
            VisualConfig.targetHudY = Math.max(4, Math.min(this.height - 38, mouseY - dragOffsetY));
        }

        // Верхняя компактная подсказка
        String hint = "Перетащи TargetHUD (ЛКМ) • ПКМ: сброс в центр";
        int hintW = this.textRenderer.getWidth(hint) + 24;
        int hintX = (this.width - hintW) / 2;
        RenderUtils.drawIosCard(context, hintX, 12, hintW, 22, 11, 0xDD0A0E1C, 0x885E5CE6);
        context.drawText(this.textRenderer, hint, hintX + 12, 19, 0xFFF2F2F7, false);

        // Кнопка "Готово" внизу экрана
        int btnW = 110;
        int btnH = 26;
        int btnX = (this.width - btnW) / 2;
        int btnY = this.height - 42;
        boolean hovered = RenderUtils.isHovered(mouseX, mouseY, btnX, btnY, btnW, btnH);

        RenderUtils.drawIosCard(context, btnX, btnY, btnW, btnH, 10, hovered ? 0xFF0A84FF : 0xDD5E5CE6, 0xAAFFFFFF);
        String btnText = "Готово";
        context.drawText(this.textRenderer, btnText, btnX + (btnW - this.textRenderer.getWidth(btnText)) / 2, btnY + 9, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        // Клик по кнопке "Готово"
        int btnW = 110;
        int btnH = 26;
        int btnX = (this.width - btnW) / 2;
        int btnY = this.height - 42;
        if (click.button() == 0 && RenderUtils.isHovered(click.x(), click.y(), btnX, btnY, btnW, btnH)) {
            if (this.client != null) this.client.setScreen(parent);
            return true;
        }

        // Клик по карточке TargetHUD для перетаскивания
        if (VisualConfig.targetHudX != -1 && VisualConfig.targetHudY != -1) {
            if (RenderUtils.isHovered(click.x(), click.y(), VisualConfig.targetHudX, VisualConfig.targetHudY, 128, 34)) {
                if (click.button() == 0) {
                    dragging = true;
                    dragOffsetX = (int) click.x() - VisualConfig.targetHudX;
                    dragOffsetY = (int) click.y() - VisualConfig.targetHudY;
                    return true;
                } else if (click.button() == 1) {
                    VisualConfig.targetHudX = (this.width - 128) / 2;
                    VisualConfig.targetHudY = (this.height / 2) + 26;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) {
            dragging = false;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
