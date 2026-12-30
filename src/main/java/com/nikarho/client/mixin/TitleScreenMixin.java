package com.nikarho.client.mixin;

import com.nikarho.client.gui.AccountScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void nikarho$addAccountButton(CallbackInfo ci) {
        int btnW = 200;
        int btnH = 20;
        int x = this.width / 2 - btnW / 2;
        int y = this.height / 4 + 48 + 48; // Right below Multiplayer button

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Akkaunt"),
                button -> {
                    if (this.client != null) {
                        this.client.setScreen(new AccountScreen(this));
                    }
                }
        ).dimensions(x, y, btnW, btnH).build());
    }
}
