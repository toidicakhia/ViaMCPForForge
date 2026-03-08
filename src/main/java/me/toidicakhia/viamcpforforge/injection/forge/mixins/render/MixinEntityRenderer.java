/*
 * ViaMCPForForge
 * A mod that it helps you play on any version to 1.21.6.
 * Copyright 2024-2025 by toidicakhia
 */
package me.toidicakhia.viamcpforforge.injection.forge.mixins.render;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

    @Unique
    private float height;
    @Unique
    private float previousHeight;
}