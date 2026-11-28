package com.cleanconnect.mod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.DownloadTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DownloadTerrainScreen.class)
public abstract class DownloadTerrainMixin extends Screen {

    @Unique
    private int cleanconnect$ticksStuck = 0;

    protected DownloadTerrainMixin(ITextComponent title) {
        super(title);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void autoDismissStuckTerrainScreen(CallbackInfo ci) {
        this.cleanconnect$ticksStuck++;
        if (this.cleanconnect$ticksStuck >= 20) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
