package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import ru.saveliy.client.ui.RenderUtils;
import java.util.ArrayList;
import java.util.List;

public class ExtraHudWidgets {

    private static final Item[] TRACKED_ITEMS = {
            Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.CHORUS_FRUIT, Items.SHIELD
    };

    public static void render(DrawContext context, MinecraftClient client) {
        if (client.player == null) return;
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        boolean isEditing = client.currentScreen instanceof HudEditorScreen;

        if (VisualConfig.cooldownsEnabled) {
            if (VisualConfig.cooldownsX == -1 || VisualConfig.cooldownsY == -1) {
                VisualConfig.cooldownsX = 8;
                VisualConfig.cooldownsY = 54;
            }
            renderCooldowns(context, client, VisualConfig.cooldownsX, VisualConfig.cooldownsY, isEditing);
        }

        if (VisualConfig.potionsEnabled) {
            if (VisualConfig.potionsX == -1 || VisualConfig.potionsY == -1) {
                VisualConfig.potionsX = screenW - 126;
                VisualConfig.potionsY = screenH / 2 - 15;
            }
            renderPotions(context, client, VisualConfig.potionsX, VisualConfig.potionsY, isEditing);
        }
    }

    private static void renderCooldowns(DrawContext context, MinecraftClient client, int x, int y, boolean isEditing) {
        List<ItemStack> active = new ArrayList<>();
        for (Item item : TRACKED_ITEMS) {
            ItemStack st = new ItemStack(item);
            if (client.player.getItemCooldownManager().isCoolingDown(st)) active.add(st);
        }

        if (active.isEmpty() && !isEditing) return;

        int rows = active.isEmpty() ? 1 : active.size();
        int w = 114, h = 20 + rows * 17;
        RenderUtils.drawIosCard(context, x, y, w, h, 7, 0xE20C0E17, isEditing ? 0xAA0A84FF : 0x555E5CE6);
        RenderUtils.fillRoundedRect(context, x + 6, y + 6, 4, 4, 2, RenderUtils.ACCENT_PRIMARY);
        context.drawText(client.textRenderer, "Cooldowns", x + 14, y + 5, 0xFFF2F2F7, false);

        int rowY = y + 19;
        if (active.isEmpty()) {
            context.drawItem(new ItemStack(Items.ENDER_PEARL), x + 5, rowY - 3);
            context.drawText(client.textRenderer, "Ender Pearl", x + 23, rowY + 1, 0xFFD0D6F0, false);
            context.drawText(client.textRenderer, "15s", x + w - 24, rowY + 1, 0xFF8E9BFF, false);
        } else {
            for (ItemStack st : active) {
                float prog = client.player.getItemCooldownManager().getCooldownProgress(st, 0f);
                context.drawItem(st, x + 5, rowY - 3);
                String name = st.getName().getString();
                if (name.length() > 11) name = name.substring(0, 11) + ".";
                context.drawText(client.textRenderer, name, x + 23, rowY + 1, 0xFFD0D6F0, false);
                String pct = Math.round(prog * 100) + "%";
                context.drawText(client.textRenderer, pct, x + w - client.textRenderer.getWidth(pct) - 6, rowY + 1, 0xFF8E9BFF, false);
                rowY += 17;
            }
        }
    }

    private static void renderPotions(DrawContext context, MinecraftClient client, int x, int y, boolean isEditing) {
        var effects = client.player.getStatusEffects();
        if (effects.isEmpty() && !isEditing) return;

        int rows = effects.isEmpty() ? 2 : effects.size();
        int w = 118, h = 20 + rows * 13;
        RenderUtils.drawIosCard(context, x, y, w, h, 7, 0xE20C0E17, isEditing ? 0xAA0A84FF : 0x555E5CE6);
        RenderUtils.fillRoundedRect(context, x + 6, y + 6, 4, 4, 2, RenderUtils.ACCENT_PRIMARY);
        context.drawText(client.textRenderer, "Active Potions", x + 14, y + 5, 0xFFF2F2F7, false);

        int rowY = y + 19;
        if (effects.isEmpty()) {
            context.drawText(client.textRenderer, "Speed II", x + 7, rowY, 0xFFD0D6F0, false);
            context.drawText(client.textRenderer, "1:30", x + w - 28, rowY, 0xFF8E9BFF, false);
            rowY += 13;
            context.drawText(client.textRenderer, "Strength II", x + 7, rowY, 0xFFD0D6F0, false);
            context.drawText(client.textRenderer, "1:30", x + w - 28, rowY, 0xFF8E9BFF, false);
        } else {
            for (StatusEffectInstance eff : effects) {
                String name = eff.getEffectType().value().getName().getString();
                if (name.length() > 11) name = name.substring(0, 11) + ".";
                int sec = Math.max(0, eff.getDuration() / 20);
                String time = eff.isInfinite() ? "**:**" : String.format("%d:%02d", sec / 60, sec % 60);
                context.drawText(client.textRenderer, name, x + 7, rowY, 0xFFD0D6F0, false);
                context.drawText(client.textRenderer, time, x + w - client.textRenderer.getWidth(time) - 6, rowY, 0xFF8E9BFF, false);
                rowY += 13;
            }
        }
    }
}
