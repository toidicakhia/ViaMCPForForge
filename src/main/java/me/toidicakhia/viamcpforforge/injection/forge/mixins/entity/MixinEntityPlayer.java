/*
 * ViaMCPForForge
 * A mod that it helps you play on any version to 1.21.11.
 * Copyright 2024-2026 by toidicakhia
 */
package me.toidicakhia.viamcpforforge.injection.forge.mixins.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends MixinEntityLivingBase {

    public MixinEntityPlayer(World p_i1582_1_) {
        super(p_i1582_1_);
    }

    @Shadow
    public abstract boolean isPlayerSleeping();
}