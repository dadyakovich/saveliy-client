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

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class HudVisuals {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static float targetHpAnim = 0f;
    private static float targetAppearAnim = 0f;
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

            if (VisualConfig.jumpCirclesEnabled) {
                JumpCirclesRenderer.render(context, client, tickDelta);
            }
            if (VisualConfig.armorHudEnabled) {
                ArmorHudRenderer.render(context, client);
            }
            if (VisualConfig.targetEspEnabled) {
                TargetEspRenderer.renderGhostsOverlay(context, client, tickDelta);
            }
            if (VisualConfig.watermarkEnabled) {
                renderNursultanWatermark(context, client);
            }
            if (VisualConfig.targetHudEnabled) {
                renderTargetHud(context, client, speed);
            }
        });
    }

    private static void renderNursultanWatermark(DrawContext context, MinecraftClient client) {
        String name = client.getSession() != null ? client.getSession().getUsername() : "Player";
        int fps = client.getCurrentFps();
        String time = LocalTime.now().format(TIME_FMT);

        int ping = 0;
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        double dx = client.player.getX() - client.player.lastX;
        double dz = client.player.getZ() - client.player.lastZ;
        double bps = Math.hypot(dx, dz) * 20.0;

        int posX = (int) Math.floor(client.player.getX());
        int posY = (int) Math.floor(client.player.getY());
        int posZ = (int) Math.floor(client.player.getZ());

        int startX = 8;
        int startY = 8;
        int barH = 18;
        String sep = "  |  ";
        String brandText = "Saveliy";
        String fpsText = fps + " Fps";

        int w1 = 30 + client.textRenderer.getWidth(brandText + sep + name + sep + fpsText + sep + time);
        RenderUtils.drawIosCard(context, startX, startY, w1, barH, 6, 0xDD0A0E1C, 0x775E5CE6);
        RenderUtils.drawClientLogo(context, startX + 10, startY + 3, 12);

        int curX = startX + 20;
        int textY1 = startY + 5;
        context.drawText(client.textRenderer, brandText, curX, textY1, 0xFF7B8BFF, false);
        curX += client.textRenderer.getWidth(brandText);
        context.drawText(client.textRenderer, sep, curX, textY1, 0xFF4E5675, false);
        curX += client.textRenderer.getWidth(sep);
        context.drawText(client.textRenderer, name, curX, textY1, 0xFFF2F2F7, false);
        curX += client.textRenderer.getWidth(name);
        context.drawText(client.textRenderer, sep, curX, textY1, 0xFF4E5675, false);
        curX += client.textRenderer.getWidth(sep);
        context.drawText(client.textRenderer, fpsText, curX, textY1, 0xFFF2F2F7, false);
        curX += client.textRenderer.getWidth(fpsText);
        context.drawText(client.textRenderer, sep, curX, textY1, 0xFF4E5675, false);
        curX += client.textRenderer.getWidth(sep);
        context.drawText(client.textRenderer, time, curX, textY1, 0xFF9AA5CE, false);
        int row2Y = startY + barH + 3;
        String coordsText = posX + " " + posY + " " + posZ;
        String pingText = ping + " Ping";
        String bpsText = String.format("%.2f BPS", bps);

        int w2 = 20 + client.textRenderer.getWidth(coordsText + sep + pingText + sep + bpsText);
        RenderUtils.drawIosCard(context, startX, row2Y, w2, barH, 6, 0xDD0A0E1C, 0x665E5CE6);
        RenderUtils.fillRoundedRect(context, startX + 5, row2Y + 6, 5, 5, 2, RenderUtils.ACCENT_PRIMARY);

        int curX2 = startX + 14;
        int textY2 = row2Y + 5;
        context.drawText(client.textRenderer, coordsText, curX2, textY2, 0xFFF2F2F7, false);
        curX2 += client.textRenderer.getWidth(coordsText);
        context.drawText(client.textRenderer, sep, curX2, textY2, 0xFF4E5675, false);
        curX2 += client.textRenderer.getWidth(sep);
        context.drawText(client.textRenderer, pingText, curX2, textY2, 0xFFF2F2F7, false);
        curX2 += client.textRenderer.getWidth(pingText);
        context.drawText(client.textRenderer, sep, curX2, textY2, 0xFF4E5675, false);
        curX2 += client.textRenderer.getWidth(sep);
        context.drawText(client.textRenderer, bpsText, curX2, textY2, 0xFF9AA5CE, false);
    }

    private static void renderTargetHud(DrawContext context, MinecraftClient client, float speed) {
        boolean isEditing = client.currentScreen instanceof ClickGuiScreen || client.currentScreen instanceof HudEditorScreen;
        LivingEntity active = VisualConfig.getActiveTarget();

        if (active != null) {
            cachedTarget = active;
            targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 1.0f, speed);
        } else if (isEditing) {
            cachedTarget = client.player;
            targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 1.0f, speed);
        } else {
            targetAppearAnim = RenderUtils.lerp(targetAppearAnim, 0.0f, speed * 0.75f);
        }

        if (targetAppearAnim < 0.05f || cachedTarget == null) return;

        int boxW = 128;
        int boxH = 34;
        if (VisualConfig.targetHudX == -1 || VisualConfig.targetHudY == -1) {
            VisualConfig.targetHudX = (client.getWindow().getScaledWidth() - boxW) / 2;
            VisualConfig.targetHudY = (client.getWindow().getScaledHeight() / 2) + 26;
        }

        int slideY = isEditing ? 0 : Math.round((1.0f - targetAppearAnim) * 6);
        int x = VisualConfig.targetHudX;
        int y = VisualConfig.targetHudY + slideY;

        float hp = Math.max(0f, cachedTarget.getHealth());
        float maxHp = Math.max(1f, cachedTarget.getMaxHealth());
        float absorption = Math.max(0f, cachedTarget.getAbsorptionAmount());
        targetHpAnim = RenderUtils.lerp(targetHpAnim, Math.min(1f, hp / maxHp), speed);

        float hurtFactor = cachedTarget.hurtTime > 0 ? (cachedTarget.hurtTime / 10.0f) : 0f;
        int baseBg = RenderUtils.lerpColor(0x0D1122, 0x380E1A, hurtFactor);
        int baseBorder = isEditing ? 0x0A84FF : RenderUtils.lerpColor(0x5E5CE6, 0xFF3B30, hurtFactor);

        int alpha = Math.round(targetAppearAnim * 225);
        int borderAlpha = Math.round(targetAppearAnim * (isEditing ? 230 : 150));
        int cardBgColor = (alpha << 24) | baseBg;
        int cardBorderColor = (borderAlpha << 24) | baseBorder;

        RenderUtils.drawIosCard(context, x, y, boxW, boxH, 9, cardBgColor, cardBorderColor);

        int headSize = 24;
        int headX = x + 5;
        int headY = y + 5;
        if (cachedTarget instanceof AbstractClientPlayerEntity playerTarget) {
            PlayerSkinDrawer.draw(context, playerTarget.getSkin(), headX, headY, headSize);
            RenderUtils.drawRoundedFrame(context, headX, headY, headSize, headSize, 6, cardBgColor, cardBorderColor);
        } else {
            RenderUtils.fillRoundedRect(context, headX, headY, headSize, headSize, 6, (alpha << 24) | 0x1E2442);
            RenderUtils.drawClientLogo(context, headX + headSize / 2, headY + 3, 18);
        }

        int textX = headX + headSize + 7;
        int textAlpha = Math.max(15, Math.round(targetAppearAnim * 255));
        int white = (textAlpha << 24) | 0xFFFFFF;
        int subColor = (textAlpha << 24) | 0xA5B0D6;

        String name = cachedTarget.getName().getString();
        if (name.length() > 14) name = name.substring(0, 14) + "..";
        context.drawText(client.textRenderer, name, textX, y + 5, white, false);

        String hpText = absorption > 0
                ? String.format("HP: %.1f (+%.0f)", hp, absorption)
                : String.format("HP: %.1f", hp);
        context.drawText(client.textRenderer, hpText, textX, y + 15, subColor, false);

        int barX = textX;
        int barY = y + 26;
        int barW = boxW - (textX - x) - 6;
        RenderUtils.fillRoundedRect(context, barX, barY, barW, 3, 1, (Math.round(targetAppearAnim * 160) << 24) | 0x1C223D);

        int fillW = Math.max(3, Math.round(barW * targetHpAnim));
        int fillCol = RenderUtils.lerpColor(0x5E5CE6, 0xFF3B30, hurtFactor);
        RenderUtils.fillRoundedRect(context, barX, barY, fillW, 3, 1, (textAlpha << 24) | fillCol);
    }
}
