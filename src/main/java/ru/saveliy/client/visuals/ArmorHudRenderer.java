package ru.saveliy.client.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import ru.saveliy.client.ui.RenderUtils;

public class ArmorHudRenderer {

    public static void render(DrawContext context, MinecraftClient client) {
        if (client.player == null) return;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        int totems = 0;
        var inv = client.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                totems += stack.getCount();
            }
        }

        int curX = screenW / 2 + 98;
        int startY = screenH - 24;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        for (var slot : slots) {
            var armor = client.player.getEquippedStack(slot);
            if (!armor.isEmpty() && armor.isDamageable()) {
                int max = armor.getMaxDamage();
                int pct = Math.max(0, Math.round(((max - armor.getDamage()) * 100f) / max));
                int col = pct > 50 ? 0xFF32D74B : (pct > 25 ? 0xFFFFD60A : 0xFFFF453A);

                RenderUtils.drawIosCard(context, curX, startY, 24, 20, 6, 0xCC0A0E1C, 0x555E5CE6);
                context.drawItem(armor, curX + 4, startY - 2);
                String pctStr = pct + "%";
                context.drawText(client.textRenderer, pctStr, curX + (24 - client.textRenderer.getWidth(pctStr)) / 2, startY + 12, col, false);
                curX += 27;
            }
        }

        if (totems > 0) {
            RenderUtils.drawIosCard(context, curX, startY, 26, 20, 6, 0xCC0A0E1C, 0x88FFD60A);
            context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), curX + 2, startY + 2);
            context.drawText(client.textRenderer, String.valueOf(totems), curX + 16, startY + 7, 0xFFFFFFFF, false);
        }
    }
}
