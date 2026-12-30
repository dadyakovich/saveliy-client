package ru.saveliy.client.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.saveliy.client.ui.RenderUtils;

public class ClickGuiScreen extends Screen {

    private int panelX = -1;
    private int panelY = -1;
    private boolean draggingPanel = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private float wmSwitchAnim = VisualConfig.watermarkEnabled ? 1f : 0f;
    private float thSwitchAnim = VisualConfig.targetHudEnabled ? 1f : 0f;
    private float espSwitchAnim = VisualConfig.targetEspEnabled ? 1f : 0f;
    private float armorSwitchAnim = VisualConfig.armorHudEnabled ? 1f : 0f;
    private float jumpSwitchAnim = VisualConfig.jumpCirclesEnabled ? 1f : 0f;

    public ClickGuiScreen() {
        super(Text.literal("Saveliy Client ClickGUI"));
    }

    @Override
    protected void init() {
        super.init();
        if (panelX == -1 || panelY == -1) {
            panelX = (this.width - 270) / 2;
            panelY = (this.height - 332) / 2;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (draggingPanel) {
            panelX = mouseX - dragOffsetX;
            panelY = mouseY - dragOffsetY;
        }

        float speed = Math.min(1.0f, 0.25f * (delta > 0 ? delta : 1.0f));
        wmSwitchAnim = RenderUtils.lerp(wmSwitchAnim, VisualConfig.watermarkEnabled ? 1f : 0f, speed);
        thSwitchAnim = RenderUtils.lerp(thSwitchAnim, VisualConfig.targetHudEnabled ? 1f : 0f, speed);
        espSwitchAnim = RenderUtils.lerp(espSwitchAnim, VisualConfig.targetEspEnabled ? 1f : 0f, speed);
        armorSwitchAnim = RenderUtils.lerp(armorSwitchAnim, VisualConfig.armorHudEnabled ? 1f : 0f, speed);
        jumpSwitchAnim = RenderUtils.lerp(jumpSwitchAnim, VisualConfig.jumpCirclesEnabled ? 1f : 0f, speed);

        int cardW = 270;
        int cardH = 332;

        RenderUtils.drawIosCard(context, panelX, panelY, cardW, cardH, 18, 0xEE0A0E1C, 0x885E5CE6);

        RenderUtils.drawClientLogo(context, panelX + 22, panelY + 13, 20);
        context.drawText(this.textRenderer, "Saveliy Client", panelX + 38, panelY + 14, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, "Visuals • Автосохранение", panelX + 38, panelY + 25, 0xFF8E9BFF, false);

        context.fill(panelX + 14, panelY + 42, panelX + cardW - 14, panelY + 43, 0x335E5CE6);

        int rowX = panelX + 12;
        int rowW = cardW - 24;

        drawModuleCard(context, "Watermark", "Инфо-панель в стиле Nursultan", wmSwitchAnim, rowX, panelY + 50, rowW, mouseX, mouseY);
        drawModuleCard(context, "TargetHUD", "Карточка цели, HP и аватар", thSwitchAnim, rowX, panelY + 96, rowW, mouseX, mouseY);
        drawModuleCard(context, "TargetESP", "Светящиеся призраки вокруг цели", espSwitchAnim, rowX, panelY + 142, rowW, mouseX, mouseY);
        drawModuleCard(context, "Armor & Totems", "Прочность брони и счётчик тотемов", armorSwitchAnim, rowX, panelY + 188, rowW, mouseX, mouseY);
        drawModuleCard(context, "JumpCircles", "Неоновые круги при прыжках", jumpSwitchAnim, rowX, panelY + 234, rowW, mouseX, mouseY);

        int btnY = panelY + 286;
        int btnH = 30;
        boolean btnHovered = RenderUtils.isHovered(mouseX, mouseY, rowX, btnY, rowW, btnH);

        RenderUtils.drawIosCard(context, rowX, btnY, rowW, btnH, 10, btnHovered ? 0xFF0A84FF : 0xCC5E5CE6, 0x99FFFFFF);
        String btnText = "Настроить позицию HUD";
        context.drawText(this.textRenderer, btnText, rowX + (rowW - this.textRenderer.getWidth(btnText)) / 2, btnY + 11, 0xFFFFFFFF, false);
    }
    private void drawModuleCard(DrawContext context, String title, String desc, float anim, int x, int y, int w, int mouseX, int mouseY) {
        int h = 40;
        boolean hovered = RenderUtils.isHovered(mouseX, mouseY, x, y, w, h);
        int bg = hovered ? 0xCC19203B : 0x8813182E;
        int border = RenderUtils.lerpColor(0x335E5CE6, 0x880A84FF, anim);

        RenderUtils.drawIosCard(context, x, y, w, h, 11, bg, border);

        context.drawText(this.textRenderer, title, x + 11, y + 8, 0xFFFFFFFF, false);
        context.drawText(this.textRenderer, desc, x + 11, y + 21, 0xFF8E96B8, false);

        int switchW = 34;
        int switchH = 18;
        int switchX = x + w - switchW - 10;
        int switchY = y + (h - switchH) / 2;

        int switchBg = RenderUtils.lerpColor(0xFF252A40, 0xFF0A84FF, anim);
        RenderUtils.fillRoundedRect(context, switchX, switchY, switchW, switchH, 9, switchBg);

        int knobX = switchX + 2 + Math.round(anim * (switchW - 18));
        RenderUtils.fillRoundedRect(context, knobX, switchY + 2, 14, 14, 7, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int cardW = 270;
            int rowX = panelX + 12;
            int rowW = cardW - 24;

            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 50, rowW, 40)) {
                VisualConfig.watermarkEnabled = !VisualConfig.watermarkEnabled;
                VisualConfig.save();
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 96, rowW, 40)) {
                VisualConfig.targetHudEnabled = !VisualConfig.targetHudEnabled;
                VisualConfig.save();
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 142, rowW, 40)) {
                VisualConfig.targetEspEnabled = !VisualConfig.targetEspEnabled;
                VisualConfig.save();
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 188, rowW, 40)) {
                VisualConfig.armorHudEnabled = !VisualConfig.armorHudEnabled;
                VisualConfig.save();
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 234, rowW, 40)) {
                VisualConfig.jumpCirclesEnabled = !VisualConfig.jumpCirclesEnabled;
                VisualConfig.save();
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), rowX, panelY + 286, rowW, 30)) {
                if (this.client != null) {
                    VisualConfig.targetHudEnabled = true;
                    this.client.setScreen(new HudEditorScreen(this));
                }
                return true;
            }
            if (RenderUtils.isHovered(click.x(), click.y(), panelX, panelY, cardW, 42)) {
                draggingPanel = true;
                dragOffsetX = (int) click.x() - panelX;
                dragOffsetY = (int) click.y() - panelY;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0) {
            draggingPanel = false;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
