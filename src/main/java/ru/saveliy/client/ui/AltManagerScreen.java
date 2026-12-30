package ru.saveliy.client.ui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import ru.saveliy.client.mixin.MinecraftClientAccessor;
import ru.saveliy.client.visuals.VisualConfig;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class AltManagerScreen extends Screen {

    private final Screen parent;
    private TextFieldWidget nameField;
    private String statusMessage = "";

    public AltManagerScreen(Screen parent) {
        super(Text.literal("Saveliy AltManager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int cardW = 250;
        int cardX = (this.width - cardW) / 2;
        int cardY = (this.height - 250) / 2;

        this.nameField = new TextFieldWidget(this.textRenderer, cardX + 16, cardY + 46, cardW - 32, 22, Text.literal("Никнейм"));
        this.nameField.setMaxLength(16);
        this.nameField.setPlaceholder(Text.literal("Введите ник (3-16 символов)..."));
        this.addDrawableChild(this.nameField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtils.drawClientBackground(context, this.width, this.height);

        int cardW = 250;
        int cardH = 256;
        int cardX = (this.width - cardW) / 2;
        int cardY = (this.height - cardH) / 2;

        RenderUtils.drawIosCard(context, cardX, cardY, cardW, cardH, 18, 0xCC0A0E1C, 0x885E5CE6);

        String currentName = (this.client != null && this.client.getSession() != null)
                ? this.client.getSession().getUsername() : "Player";
        String title = "AltManager";
        String sub = "Активен: " + currentName;

        context.drawText(this.textRenderer, title, cardX + (cardW - this.textRenderer.getWidth(title)) / 2, cardY + 13, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, sub, cardX + (cardW - this.textRenderer.getWidth(sub)) / 2, cardY + 25, 0xFF8E9BFF, false);

        super.render(context, mouseX, mouseY, delta);

        // Кнопки "Войти" и "Рандом"
        int btnY = cardY + 75;
        int halfW = (cardW - 38) / 2;
        drawActionBtn(context, "Войти", cardX + 16, btnY, halfW, 24, 0xFF0A84FF, mouseX, mouseY);
        drawActionBtn(context, "Рандом", cardX + 22 + halfW, btnY, halfW, 24, 0xCC5E5CE6, mouseX, mouseY);

        if (!statusMessage.isEmpty()) {
            context.drawText(this.textRenderer, statusMessage, cardX + (cardW - this.textRenderer.getWidth(statusMessage)) / 2, cardY + 104, 0xFF32D74B, false);
        }

        // Список сохранённых ников (до 4 последних)
        int listY = cardY + 118;
        int maxShown = Math.min(4, VisualConfig.savedAlts.size());
        for (int i = 0; i < maxShown; i++) {
            String alt = VisualConfig.savedAlts.get(i);
            int rowY = listY + i * 24;
            boolean active = alt.equals(currentName);
            boolean hovered = RenderUtils.isHovered(mouseX, mouseY, cardX + 16, rowY, cardW - 32, 20);

            int bg = active ? 0xAA0A84FF : (hovered ? 0xAA1E2442 : 0x6613182E);
            RenderUtils.drawIosCard(context, cardX + 16, rowY, cardW - 32, 20, 7, bg, 0x445E5CE6);
            context.drawText(this.textRenderer, alt, cardX + 24, rowY + 6, 0xFFFFFFFF, false);
            context.drawText(this.textRenderer, "✕", cardX + cardW - 28, rowY + 6, 0xFFFF6961, false);
        }

        // Кнопка "Назад"
        drawActionBtn(context, "Назад", cardX + 16, cardY + cardH - 32, cardW - 32, 22, 0x881E2442, mouseX, mouseY);
    }

    private void drawActionBtn(DrawContext context, String text, int x, int y, int w, int h, int color, int mouseX, int mouseY) {
        boolean hov = RenderUtils.isHovered(mouseX, mouseY, x, y, w, h);
        int finalCol = hov ? RenderUtils.lerpColor(color, 0xFFFFFFFF, 0.18f) : color;
        RenderUtils.drawIosCard(context, x, y, w, h, 8, finalCol, 0x66FFFFFF);
        context.drawText(this.textRenderer, text, x + (w - this.textRenderer.getWidth(text)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int cardW = 250;
            int cardH = 256;
            int cardX = (this.width - cardW) / 2;
            int cardY = (this.height - cardH) / 2;
            int btnY = cardY + 75;
            int halfW = (cardW - 38) / 2;

            // Кнопка "Войти"
            if (RenderUtils.isHovered(click.x(), click.y(), cardX + 16, btnY, halfW, 24)) {
                String nick = nameField.getText().trim();
                if (nick.length() >= 3 && nick.length() <= 16) {
                    loginOffline(nick);
                } else {
                    statusMessage = "Ник: от 3 до 16 символов";
                }
                return true;
            }

            // Кнопка "Рандом"
            if (RenderUtils.isHovered(click.x(), click.y(), cardX + 22 + halfW, btnY, halfW, 24)) {
                String randomNick = "Saveliy_" + (1000 + new Random().nextInt(8999));
                nameField.setText(randomNick);
                loginOffline(randomNick);
                return true;
            }

            // Клик по списку ников
            int listY = cardY + 118;
            int maxShown = Math.min(4, VisualConfig.savedAlts.size());
            for (int i = 0; i < maxShown; i++) {
                int rowY = listY + i * 24;
                String alt = VisualConfig.savedAlts.get(i);
                // Удаление на крестик
                if (RenderUtils.isHovered(click.x(), click.y(), cardX + cardW - 34, rowY, 18, 20)) {
                    VisualConfig.savedAlts.remove(i);
                    VisualConfig.save();
                    return true;
                }
                // Вход по клику на строку
                if (RenderUtils.isHovered(click.x(), click.y(), cardX + 16, rowY, cardW - 50, 20)) {
                    loginOffline(alt);
                    return true;
                }
            }

            // Кнопка "Назад"
            if (RenderUtils.isHovered(click.x(), click.y(), cardX + 16, cardY + cardH - 32, cardW - 32, 22)) {
                if (this.client != null) this.client.setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private void loginOffline(String username) {
        if (this.client == null) return;
        UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
        Session newSession = new Session(username, offlineUuid, "", Optional.empty(), Optional.empty());
        ((MinecraftClientAccessor) this.client).setSession(newSession);

        VisualConfig.savedAlts.remove(username);
        VisualConfig.savedAlts.add(0, username);
        if (VisualConfig.savedAlts.size() > 8) {
            VisualConfig.savedAlts = VisualConfig.savedAlts.subList(0, 8);
        }
        VisualConfig.save();
        statusMessage = "Вход выполнен: " + username;
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
