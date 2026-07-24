package me.toidicakhia.viamcpforforge.handler.client;

import de.florianmichael.viamcp.ViaMCP;

public class MinecraftHandler {

    public static void startVia() {
        ViaMCP.create();
        ViaMCP.INSTANCE.initAsyncSlider(5, 40, 110, 20);
    }

}
