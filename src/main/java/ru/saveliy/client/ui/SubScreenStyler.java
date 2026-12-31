package ru.saveliy.client.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import ru.saveliy.client.visuals.ClickGuiScreen;
import ru.saveliy.client.visuals.HudEditorScreen;

import java.util.ArrayList;
import java.util.List;

public class SubScreenStyler {

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            // Не трогаем наши кастомные экраны, чат, инвентарь, сундуки и серверные меню
            if (screen instanceof TitleScreen
                    || screen instanceof SaveliyMainMenu
                    || screen instanceof ClickGuiScreen
                    || screen instanceof HudEditorScreen
                    || screen instanceof AltManagerScreen
                    || screen instanceof ChatScreen
                    || screen instanceof HandledScreen<?>) {
                return;
            }

            List<ClickableWidget> originalButtons = new ArrayList<>(Screens.getButtons(screen));
            for (ClickableWidget widget : originalButtons) {
                if (widget instanceof ButtonWidget btn) {
                    Screens.getButtons(screen).remove(btn);
                    Screens.getButtons(screen).add(new StyledSubButton(btn));
                }
            }

            ScreenEvents.beforeRender(screen).register((scr, context, mouseX, mouseY, tickDelta) -> {
                // Красивый фон рисуем только в главном меню (вне мира), в игре затемнение не накладываем
                if (client.world == null) {
                    RenderUtils.drawClientBackground(context, scr.width, scr.height);

                    int headerWidth = Math.min(280, scr.width - 40);
                    int headerX = (scr.width - headerWidth) / 2;
                    int borderCol = (0x66 << 24) | ThemeManager.secondaryRgb();
                    RenderUtils.drawIosCard(context, headerX, 8, headerWidth, 24, 12, 0xCC0D101B, borderCol);
                    RenderUtils.fillRoundedRect(context, headerX + 9, 17, 6, 6, 3, ThemeManager.primary());
                    context.drawText(client.textRenderer, scr.getTitle(), headerX + 21, 16, 0xFFF2F2F7, false);
                }
            });
        });
    }

    private static class StyledSubButton extends ButtonWidget {
        private final ButtonWidget delegate;
        private float hoverAnim = 0.0f;

        public StyledSubButton(ButtonWidget delegate) {
            super(delegate.getX(), delegate.getY(), delegate.getWidth(), delegate.getHeight(), delegate.getMessage(), b -> {}, DEFAULT_NARRATION_SUPPLIER);
            this.delegate = delegate;
        }

        @Override
        public void onPress(net.minecraft.client.input.AbstractInput input) {
            delegate.onPress(input);
        }

        @Override
        protected void drawIcon(DrawContext context, int mouseX, int mouseY, float delta) {
            this.active = delegate.active;
            this.visible = delegate.visible;
            this.setMessage(delegate.getMessage());
            this.setX(delegate.getX());
            this.setY(delegate.getY());
            this.setWidth(delegate.getWidth());
            this.setHeight(delegate.getHeight());

            if (!this.visible) return;

            boolean hovered = this.active && this.isHovered();
            float speed = Math.min(1.0f, 0.25f * (delta > 0 ? delta : 1.0f));
            hoverAnim = RenderUtils.lerp(hoverAnim, hovered ? 1.0f : 0.0f, speed);

            int bg = !this.active
                    ? 0x440D101B
                    : RenderUtils.lerpColor(0x99121626, ThemeManager.primary(), hoverAnim);
            int border = !this.active
                    ? 0x22FFFFFF
                    : RenderUtils.lerpColor((0x55 << 24) | ThemeManager.secondaryRgb(), 0xCCFFFFFF, hoverAnim);
            int textColor = !this.active
                    ? 0xFF6E748C
                    : RenderUtils.lerpColor(0xFFE5E5EA, 0xFFFFFFFF, hoverAnim);

            int radius = Math.min(10, this.getHeight() / 2);
            RenderUtils.drawIosCard(context, this.getX(), this.getY(), this.getWidth(), this.getHeight(), radius, bg, border);

            var textRenderer = MinecraftClient.getInstance().textRenderer;
            var msg = this.getMessage();
            int textWidth = textRenderer.getWidth(msg);
            int textX = this.getX() + (this.getWidth() - textWidth) / 2;
            int textY = this.getY() + (this.getHeight() - 8) / 2;

            context.drawText(textRenderer, msg, textX, textY, textColor, false);
        }
    }
}
