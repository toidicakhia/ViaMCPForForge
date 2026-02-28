/*
 * This file is part of ViaMCP - https://github.com/FlorianMichael/ViaMCP
 * Copyright (C) 2021-2023 FlorianMichael/EnZaXD and contributors

 */
package me.toidicakhia.viamcpforforge.injection.forge.mixins.gui;

import de.florianmichael.viamcp.ViaMCP;
import de.florianmichael.viamcp.gui.AsyncVersionSlider;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMultiplayer.class)
public class MixinGuiMultiplayer extends GuiScreen {
    @Inject(method = "createButtons", at = @At("HEAD"))
    public void createButtons(CallbackInfo ci) {

        // It must update the yPosition if it renders on left-bottom edge
        AsyncVersionSlider slider = ViaMCP.INSTANCE.getAsyncVersionSlider();
        slider.yPosition = this.height - 28;
        buttonList.add(slider);
    }
}
