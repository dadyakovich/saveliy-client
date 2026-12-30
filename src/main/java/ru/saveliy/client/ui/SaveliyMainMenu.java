package ru.saveliy.client.ui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SaveliyMainMenu extends Screen {

    private final List<IosButton> buttons = new ArrayList<>();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public SaveliyMainMenu() {
        super(Text.literal("Saveliy Client Main Menu"));
    }

    @Override
    protected void init() {
        super.init();
        buttons.clear();

        int btnWidth = 200;
        int btnHeight = 26;
        int startX = (this.width - btnWidth) / 2;
        int startY = (this.height / 2) - 44;
        int spacing = 31;

        buttons.add(new IosButton("Одиночная игра", startX, startY, btnWidth, btnHeight, ButtonStyle.ACCENT, () -> {
            if (this.client != null) this.client.setScreen(new SelectWorldScreen(this));
        }));

        buttons.add(new IosButton("Сетевая игра", startX, startY + spacing, btnWidth, btnHeight, ButtonStyle.DEFAULT, () -> {
            if (this.client != null) this.client.setScreen(new MultiplayerScreen(this));
        }));

        buttons.add(new IosButton("Аккаунты (AltManager)", startX, startY + spacing * 2, btnWidth, btnHeight, ButtonStyle.DEFAULT, () -> {
            if (this.client != null) this.client.setScreen(new AltManagerScreen(this));
        }));

        buttons.add(new IosButton("Настройки", startX, startY + spacing * 3, btnWidth, btnHeight, ButtonStyle.DEFAULT, () -> {
            if (this.client != null) this.client.setScreen(new OptionsScreen(this, this.client.options));
        }));

        buttons.add(new IosButton("Выйти из игры", startX, startY + spacing * 4, btnWidth, btnHeight, ButtonStyle.DANGER, () -> {
            if (this.client != null) this.client.scheduleStop();
        }));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtils.drawClientBackground(context, this.width, this.height);

        String timeStr = LocalTime.now().format(timeFormatter);
        String userStr = (this.client != null && this.client.getSession() != null)
                ? this.client.getSession().getUsername()
                : "Player";
        String pillText = timeStr + "  •  " + userStr;
        int pillTextW = this.textRenderer.getWidth(pillText);
        int pillWidth = pillTextW + 34;
        int pillX = (this.width - pillWidth) / 2;
        RenderUtils.drawIosCard(context, pillX, 14, pillWidth, 22, 11, 0xAA121629, 0x665E5CE6);
        RenderUtils.fillRoundedRect(context, pillX + 9, 22, 6, 6, 3, RenderUtils.ACCENT_PRIMARY);
        context.drawText(this.textRenderer, pillText, pillX + 21, 21, 0xFFF2F2F7, false);

        int cardWidth = 232;
        int cardHeight = 242;
        int cardX = (this.width - cardWidth) / 2;
        int cardY = (this.height / 2) - 114;
        RenderUtils.drawIosCard(context, cardX, cardY, cardWidth, cardHeight, 20, 0x99121629, 0x775E5CE6);

        RenderUtils.drawClientLogo(context, this.width / 2, cardY + 12, 28);

        String titleText = "Saveliy Client";
        String subTitleText = "PvP Visuals • 1.21.11";
        context.drawText(this.textRenderer, titleText, (this.width - this.textRenderer.getWidth(titleText)) / 2, cardY + 45, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, subTitleText, (this.width - this.textRenderer.getWidth(subTitleText)) / 2, cardY + 56, 0xFF8E9BFF, false);

        for (IosButton button : buttons) {
            button.render(context, this.textRenderer, mouseX, mouseY, delta);
        }

        int barWidth = 115;
        RenderUtils.fillRoundedRect(context, (this.width - barWidth) / 2, this.height - 10, barWidth, 4, 2, 0x998E9BFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (IosButton btn : buttons) {
                if (btn.mouseClicked(click.x(), click.y())) {
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private enum ButtonStyle {
        ACCENT, DEFAULT, DANGER
    }

    private static class IosButton {
        private final String label;
        private final int x, y, width, height;
        private final ButtonStyle style;
        private final Runnable action;
        private float hoverProgress = 0.0f;

        public IosButton(String label, int x, int y, int width, int height, ButtonStyle style, Runnable action) {
            this.label = label;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.style = style;
            this.action = action;
        }

        public void render(DrawContext context, net.minecraft.client.font.TextRenderer textRenderer, int mouseX, int mouseY, float delta) {
            boolean hovered = RenderUtils.isHovered(mouseX, mouseY, x, y, width, height);

            float speed = Math.min(1.0f, 0.28f * (delta > 0 ? delta : 1.0f));
            hoverProgress = RenderUtils.lerp(hoverProgress, hovered ? 1.0f : 0.0f, speed);

            int expand = Math.round(hoverProgress * 2);
            int animX = x - expand;
            int animW = width + expand * 2;

            int baseBg, hoverBg;
            int baseBorder, hoverBorder;
            int baseText, hoverText;

            if (style == ButtonStyle.ACCENT) {
                baseBg = 0xCC5E5CE6;
                hoverBg = 0xFF0A84FF;
                baseBorder = 0x77FFFFFF;
                hoverBorder = 0xDDFFFFFF;
                baseText = 0xFFF2F2F7;
                hoverText = 0xFFFFFFFF;
            } else if (style == ButtonStyle.DANGER) {
                baseBg = 0x44FF3B30;
                hoverBg = 0xCCFF3B30;
                baseBorder = 0x55FF6961;
                hoverBorder = 0xCCFF8A80;
                baseText = 0xFFFF7A70;
                hoverText = 0xFFFFFFFF;
            } else {
                baseBg = 0x661E2442;
                hoverBg = 0xCC0A84FF;
                baseBorder = 0x445E5CE6;
                hoverBorder = 0xBBFFFFFF;
                baseText = 0xFFE5E5EA;
                hoverText = 0xFFFFFFFF;
            }

            int currentBg = RenderUtils.lerpColor(baseBg, hoverBg, hoverProgress);
            int currentBorder = RenderUtils.lerpColor(baseBorder, hoverBorder, hoverProgress);
            int currentText = RenderUtils.lerpColor(baseText, hoverText, hoverProgress);

            RenderUtils.drawIosCard(context, animX, y, animW, height, 10, currentBg, currentBorder);
            int textWidth = textRenderer.getWidth(label);
            context.drawText(textRenderer, label, animX + (animW - textWidth) / 2, y + (height - 8) / 2, currentText, false);
        }

        public boolean mouseClicked(double mouseX, double mouseY) {
            if (RenderUtils.isHovered(mouseX, mouseY, x, y, width, height)) {
                action.run();
                return true;
            }
            return false;
        }
    }
}
