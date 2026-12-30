package ru.saveliy.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.saveliy.client.ui.SaveliyMainMenu;
import ru.saveliy.client.ui.SubScreenStyler;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @Unique
    private static boolean stylerRegistered = false;

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void onInit(CallbackInfo ci) {
        if (!stylerRegistered) {
            SubScreenStyler.register();
            stylerRegistered = true;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(new SaveliyMainMenu());
            ci.cancel();
        }
    }
}
