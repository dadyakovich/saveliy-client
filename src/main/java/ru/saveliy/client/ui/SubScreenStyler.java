package ru.saveliy.client.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;

public class SubScreenStyler {

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof SelectWorldScreen || screen instanceof MultiplayerScreen) {
                ScreenEvents.afterRender(screen).register((scr, context, mouseX, mouseY, tickDelta) -> {
                    renderIosOverlay(scr, context);
                });
            }
        });
    }

    private static void renderIosOverlay(Screen screen, DrawContext context) {
        int width = screen.width;
        int height = screen.height;
        var textRenderer = screen.getTextRenderer();

        RenderUtils.drawIosCard(context, 12, height - 56, width - 24, 50, 14, 0xEE0D1122, 0x775E5CE6);

        for (ClickableWidget widget : Screens.getButtons(screen)) {
            if (widget instanceof ButtonWidget btn && btn.visible) {
                int x = btn.getX();
                int y = btn.getY();
                int w = btn.getWidth();
                int h = btn.getHeight();
                boolean hovered = btn.isHovered();
                boolean active = btn.active;

                int bgColor;
                int borderColor;
                int textColor;

                if (!active) {
                    bgColor = 0xAA14192E;
                    borderColor = 0x33FFFFFF;
                    textColor = 0xFF636366;
                } else if (hovered) {
                    bgColor = 0xFF0A84FF;
                    borderColor = 0xBBFFFFFF;
                    textColor = 0xFFFFFFFF;
                } else {
                    bgColor = 0xEE1C223D;
                    borderColor = 0x775E5CE6;
                    textColor = 0xFFF2F2F7;
                }

                RenderUtils.drawIosCard(context, x, y, w, h, 9, bgColor, borderColor);

                context.drawCenteredTextWithShadow(
                        textRenderer,
                        btn.getMessage(),
                        x + w / 2,
                        y + (h - 8) / 2,
                        textColor
                );
            }
        }
    }
}
