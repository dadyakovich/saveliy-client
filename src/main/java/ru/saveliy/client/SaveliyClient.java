package ru.saveliy.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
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
    public void onInitialize() {
        initAll();
    }

    @Override
    public void onInitializeClient() {
        initAll();
    }

    private void initAll() {
        if (initialized) return;
        initialized = true;

        VisualConfig.load();
        DiscordRpc.start();
        SubScreenStyler.register();
        HudVisuals.register();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                VisualConfig.updateTarget(living);
                ExtraWorldVisuals.spawnHitParticles(living);
            }
            return ActionResult.PASS;
        });

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.saveliyclient.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

               ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            VisualConfig.save();
        });
    }
}
