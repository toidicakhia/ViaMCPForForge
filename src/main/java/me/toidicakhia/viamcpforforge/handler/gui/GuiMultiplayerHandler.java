package me.toidicakhia.viamcpforforge.handler.gui;

import de.florianmichael.viamcp.ViaMCP;
import de.florianmichael.viamcp.gui.AsyncVersionSlider;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.util.List;

public class GuiMultiplayerHandler {

    public static void createButton(GuiScreen instance, List<GuiButton> buttonList) {
        AsyncVersionSlider slider = ViaMCP.INSTANCE.getAsyncVersionSlider();
        slider.yPosition = instance.height - 28;
        buttonList.add(slider);
    }

}
