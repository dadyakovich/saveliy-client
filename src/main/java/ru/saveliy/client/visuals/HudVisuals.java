package ru.saveliy.client.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import ru.saveliy.client.ui.RenderUtils;
import ru.saveliy.client.ui.ThemeManager;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class HudVisuals {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static float targetHpAnim = 0f, targetAppearAnim = 0f;
    private static LivingEntity cachedTarget = null;

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
                VisualConfig.updateTarget(living);
            }

            float delta = tickCounter.getDynamicDeltaTicks();
            float speed = Math.min(1.0f, 0.25f * (delta > 0 ? delta : 1.0f));
            float tickDelta = tickCounter.getTickProgress(true);

            if (VisualConfig.jumpCirclesEnabled) JumpCirclesRenderer.render(context, client, tickDelta);
            if (VisualConfig.targetEspEnabled) TargetEspRenderer.renderGhostsOverlay(context, client, tickDelta);
            ExtraWorldVisuals.render(context, client, tickDelta);
            if (VisualConfig.watermarkEnabled) renderWatermark(context, client);
            if (VisualConfig.armorHudEnabled) ArmorHudRenderer.render(context, client);
            ExtraHudWidgets.render(context, client);
            PvpFeaturesRenderer.render(context, client, speed);
            if (VisualConfig.targetHudEnabled) renderTargetHud(context, client, speed);
        });
    }

    private static void renderWatermark(DrawContext context, MinecraftClient client) {
        String name = client.getSession() != null ? client.getSession().getUsername() : "Player";
        int fps = client.getCurrentFps();
        String time = LocalTime.now().format(TIME_FMT);

        int ping = 0;
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        double bps = Math.hypot(client.player.getX() - client.player.lastX, client.player.getZ() - client.player.lastZ) * 20.0;
        String coords = (int) Math.floor(client.player.getX()) + " " + (int) Math.floor(client.player.getY()) + " " + (int) Math.floor(client.player.getZ());

        int x = VisualConfig.watermarkX, y = VisualConfig.watermarkY, h = 19;
        int secAlpha = (0xCC << 24) | ThemeManager.secondaryRgb();
        int borderCol = (0x66 << 24) | ThemeManager.secondaryRgb();

        String badge = "Saveliy", sep = "  •  ", fpsStr = fps + " FPS";
        int badgeW = client.textRenderer.getWidth(badge) + 12;
        int w1 = 22 + badgeW + client.textRenderer.getWidth(sep + name + sep + fpsStr + sep + time) + 8;

        RenderUtils.drawIosCard(context, x, y, w1, h, 7, 0xE60B0D14, borderCol);
        RenderUtils.drawClientLogo(context, x + 10, y + 3, 13);
        RenderUtils.fillRoundedRect(context, x + 20, y + 3, badgeW, 13, 4, secAlpha);
        context.drawText(client.textRenderer, badge, x + 26, y + 6, 0xFFFFFFFF, false);

        int cx = x + 20 + badgeW;
        drawSeg(context, client, sep, cx, y + 6, 0xFF4A526E); cx += client.textRenderer.getWidth(sep);
        drawSeg(context, client, name, cx, y + 6, 0xFFF2F2F7); cx += client.textRenderer.getWidth(name);
        drawSeg(context, client, sep, cx, y + 6, 0xFF4A526E); cx += client.textRenderer.getWidth(sep);
        drawSeg(context, client, fpsStr, cx, y + 6, 0xFFF2F2F7); cx += client.textRenderer.getWidth(fpsStr);
        drawSeg(context, client, sep, cx, y + 6, 0xFF4A526E); cx += client.textRenderer.getWidth(sep);
        drawSeg(context, client, time, cx, y + 6, 0xFF9AA5CE);

        int y2 = y + h + 3;
        String pingStr = ping + "ms", bpsStr = String.format("%.2f BPS", bps);
        int w2 = 16 + client.textRenderer.getWidth(coords + sep + pingStr + sep + bpsStr) + 8;

        RenderUtils.drawIosCard(context, x, y2, w2, h, 7, 0xE60B0D14, (0x55 << 24) | ThemeManager.secondaryRgb());
        RenderUtils.fillRoundedRect(context, x + 6, y2 + 7, 5, 5, 2, ThemeManager.primary());

        int cx2 = x + 15;
        drawSeg(context, client, coords, cx2, y2 + 6, 0xFFF2F2F7); cx2 += client.textRenderer.getWidth(coords);
        drawSeg(context, client, sep, cx2, y2 + 6, 0xFF4A526E); cx2 += client.textRenderer.getWidth(sep);
        drawSeg(context, client, pingStr, cx2, y2 + 6, 0xFFF2F2F7); cx2 += client.textRenderer.getWidth(pingStr);
        drawSeg(context, client, sep, cx2, y2 + 6, 0xFF4A526E); cx2 += client.textRenderer.getWidth(sep);
        drawSeg(context, client, bpsStr, cx2, y2 + 6, 0xFF9AA5CE);
    }

    private static void drawSeg(DrawContext ctx, MinecraftClient cl, String s, int x, int y, int col) {
        ctx.drawText(cl.textRenderer, s, x, y, col, false);
    }

    private static void renderTargetHud(DrawContext context, MinecraftClient client, float speed) {
        boolean isEditing = client.currentScreen instanceof ClickGuiScreen || client.currentScreen instanceof HudEditorScreen;
        LivingEntity active = VisualConfig.getActiveTarget();

        if (active != null) { cachedTarget = active; targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 1f, speed); }
        else if (isEditing) { cachedTarget = client.player; targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 1f, speed); }
        else { targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 0f, speed * 1.1f); }

        if (targetAppearAnim < 0.08f || cachedTarget == null) return;

        int boxW = 114, boxH = 34;
        if (VisualConfig.targetHudX == -1 || VisualConfig.targetHudY == -1) {
            VisualConfig.targetHudX = (client.getWindow().getScaledWidth() / 2) + 16;
            VisualConfig.targetHudY = (client.getWindow().getScaledHeight() / 2) + 16;
        }

        int x = VisualConfig.targetHudX, y = VisualConfig.targetHudY;
        float hp = Math.max(0f, cachedTarget.getHealth());
        float maxHp = Math.max(1f, cachedTarget.getMaxHealth());
        float abs = Math.max(0f, cachedTarget.getAbsorptionAmount());
        targetHpAnim = RenderUtils.lerp(targetHpAnim, Math.min(1f, hp / maxHp), speed);

        float hurt = cachedTarget.hurtTime > 0 ? (cachedTarget.hurtTime / 10f) : 0f;
        int bgAlpha = Math.round(targetAppearAnim * 235);
        int bgCol = (bgAlpha << 24) | RenderUtils.lerpColor(0x0B0D14, 0x360C18, hurt);
        int baseBrd = isEditing ? ThemeManager.primaryRgb() : RenderUtils.lerpColor(ThemeManager.secondaryRgb(), 0xFF3B30, hurt);
        int brdCol = (Math.round(targetAppearAnim * (isEditing ? 230 : 165)) << 24) | baseBrd;

        float scaleAnim = 0.75f + 0.25f * targetAppearAnim;
        float centerX = x + boxW * 0.5f, centerY = y + boxH * 0.5f;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(centerX, centerY);
        context.getMatrices().scale(scaleAnim, scaleAnim);
        context.getMatrices().translate(-centerX, -centerY);

        RenderUtils.drawIosCard(context, x, y, boxW, boxH, 9, bgCol, brdCol);

        int headSize = 24, hx = x + 5, hy = y + 5;
        if (cachedTarget instanceof AbstractClientPlayerEntity pt) {
            PlayerSkinDrawer.draw(context, pt.getSkin(), hx, hy, headSize);
            RenderUtils.drawRoundedFrame(context, hx, hy, headSize, headSize, 6, bgCol, brdCol);
        } else {
            RenderUtils.fillRoundedRect(context, hx, hy, headSize, headSize, 6, (bgAlpha << 24) | 0x1A1F36);
            RenderUtils.drawClientLogo(context, hx + 12, hy + 3, 18);
        }

        int tx = hx + headSize + 6;
        int ta = Math.max(20, Math.round(targetAppearAnim * 255));
        String name = cachedTarget.getName().getString();
        if (name.length() > 11) name = name.substring(0, 11) + "..";
        context.drawText(client.textRenderer, name, tx, y + 5, (ta << 24) | 0xFFFFFF, false);

        String hpText = abs > 0 ? String.format("HP: %.1f (+%.0f)", hp, abs) : String.format("HP: %.1f", hp);
        context.drawText(client.textRenderer, hpText, tx, y + 15, (ta << 24) | 0xA5B0D6, false);

        int bx = tx, by = y + 26, bw = boxW - (tx - x) - 6;
        RenderUtils.fillRoundedRect(context, bx, by, bw, 3, 1, (Math.round(targetAppearAnim * 170) << 24) | 0x191E33);
        int fillW = Math.max(3, Math.round(bw * targetHpAnim));
        int fillRgb = RenderUtils.lerpColor(ThemeManager.primaryRgb(), 0xFF3B30, hurt);
        RenderUtils.fillRoundedRect(context, bx, by, fillW, 3, 1, (ta << 24) | fillRgb);

        context.getMatrices().popMatrix();
    }
}
