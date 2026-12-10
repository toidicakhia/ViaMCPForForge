/*
 * This file is part of ViaMCPForForge - https://github.com/toidicakhia/ViaMCPForForge
 * Copyright (C) 2024-2026 toidicakhia and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.toidicakhia.viamcpforforge.injection.forge.mixins.entity;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import me.toidicakhia.viamcpforforge.utils.attributes.NewAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends MixinEntity {

    @Shadow
    public double motionX;

    @Shadow
    public double motionZ;

    @Shadow
    public boolean isCollidedHorizontally;

    @Unique
    private boolean viamcp$isLocalPlayer26_2() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.thePlayer == (Object) this
                && ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v26_2);
    }
    /**
     * @author FlorianMichael
     * @reason 1.9+ movement threshold fix
     */
    @ModifyConstant(method = "onLivingUpdate", constant = @Constant(doubleValue = 0.005D))
    private double ViaVersion_MovementThreshold(double constant) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9))
            return 0.003D;

        return 0.005D;
    }

    /**
     * @author FlorianMichael (ViaMCP 26.2 attributes fix)
     * @reason Replace the hard-coded air friction multiplier with the
     * {@code minecraft:friction_modifier} attribute sent by the server on 26.2+
     */
    @ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(floatValue = 0.91F))
    private float modifyFrictionModifier(float constant) {
        if (viamcp$isLocalPlayer26_2()) {
            double friction = NewAttributes.localPlayer().getFriction();
            if (!Double.isNaN(friction)) return (float) friction;
        }
        return constant;
    }

    /**
     * @author FlorianMichael (ViaMCP 26.2 attributes fix)
     * @reason Replace the hard-coded 0.98 vertical drag with the
     * {@code minecraft:air_drag_modifier} attribute sent by the server on 26.2+
     */
    @ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(doubleValue = 0.9800000190734863D))
    private double modifyAirDragModifier(double constant) {
        if (viamcp$isLocalPlayer26_2()) {
            double airDrag = NewAttributes.localPlayer().getAirDrag();
            if (!Double.isNaN(airDrag)) return airDrag;
        }
        return constant;
    }

    /**
     * @author FlorianMichael (ViaMCP 26.2 attributes fix)
     * @reason Keep the {@code minecraft:bounciness} share of horizontal motion after a
     * horizontal collision instead of the 1.8 behaviour of only applying friction
     */
    @Inject(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;moveEntity(DDD)V", shift = At.Shift.AFTER))
    private void applyBouncinessModifier(float strafe, float forward, CallbackInfo ci) {
        if (!this.isCollidedHorizontally || !viamcp$isLocalPlayer26_2()) return;

        double bounciness = NewAttributes.localPlayer().getBounciness();
        if (!Double.isNaN(bounciness)) {
            this.motionX *= bounciness;
            this.motionZ *= bounciness;
        }
    }
}
