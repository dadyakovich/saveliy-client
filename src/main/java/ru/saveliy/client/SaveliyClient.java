package ru.saveliy.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import ru.saveliy.client.ui.SubScreenStyler;
import ru.saveliy.client.visuals.ClickGuiScreen;
import ru.saveliy.client.visuals.DiscordRpc;
import ru.saveliy.client.visuals.ExtraWorldVisuals;
import ru.saveliy.client.visuals.HudVisuals;
import ru.saveliy.client.visuals.VisualConfig;

public class SaveliyClient implements ModInitializer, ClientModInitializer {

    private static boolean initialized = false;
    private static KeyBinding openGuiKey;

    @Override
    public void onInitialize() { initAll(); }

    @Override
    public void onInitializeClient() { initAll(); }

    private void initAll() {
        if (initialized) return;
        initialized = true;

        VisualConfig.load();
        DiscordRpc.start();
        SubScreenStyler.register();
        HudVisuals.register();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                double dist = player.distanceTo(living);
                VisualConfig.registerHit(living, dist);
                ExtraWorldVisuals.spawnHitParticles(living);
                if (VisualConfig.hitSoundEnabled) {
                    player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.55f, 1.45f);
                }
            }
            return ActionResult.PASS;
        });

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.saveliyclient.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                // AutoSprint
                if (VisualConfig.autoSprintEnabled
                        && client.options.forwardKey.isPressed()
                        && !client.player.isSneaking()
                        && !client.player.isUsingItem()
                        && client.player.getHungerManager().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
                // Fullbright
                if (VisualConfig.fullbrightEnabled) {
                    client.player.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                } else if (client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                    var eff = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
                    if (eff != null && !eff.shouldShowIcon()) {
                        client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                    }
                }
                // KillEffect при добивании цели
                if (VisualConfig.currentTarget != null && !VisualConfig.currentTarget.isAlive()) {
                    ExtraWorldVisuals.spawnKillEffect(VisualConfig.currentTarget);
                    VisualConfig.currentTarget = null;
                }
                // Сброс комбо при получении урона
                if (client.player.hurtTime > 8) {
                    VisualConfig.comboCount = 0;
                }
            }
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> VisualConfig.save());
    }
}
