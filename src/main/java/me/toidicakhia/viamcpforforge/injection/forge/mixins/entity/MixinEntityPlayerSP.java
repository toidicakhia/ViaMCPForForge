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
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import me.toidicakhia.viamcpforforge.utils.MovementState;
import me.toidicakhia.viamcpforforge.utils.ViaPacketUtil;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MovementInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP {

    @Shadow
    private int positionUpdateTicks;

    @Shadow
    public MovementInput movementInput;

    @Unique
    private MovementState lastState;

    /**
     * @author toidicakhia
     * @reason use version-dependent movement threshold for 1.18.2+
     */
    @ModifyConstant(method = "onUpdateWalkingPlayer", constant = @Constant(doubleValue = 9.0E-4))
    private double modifyThreshold(double original) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_18_2))
            return 0.0002 * 0.0002;

        return original;
    }

    /**
     * @author toidicakhia
     * @reason cancel forced position update every 20 ticks on 1.9+ servers
     */
    @Redirect(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;positionUpdateTicks:I", ordinal = 0))
    private int redirectPositionUpdateTicksForFlag(EntityPlayerSP instance) {
        if (ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8)) {
            return 0;
        }
        return this.positionUpdateTicks;
    }

    /**
     * @author toidicakhia
     * @reason move positionUpdateTicks++ to end of method for 1.9+
     */
    @Inject(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;lastReportedPitch:F", shift = At.Shift.AFTER))
    private void afterLastReportedPitch(CallbackInfo ci) {
        if (ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8)) {
            ++this.positionUpdateTicks;
        }
    }

    /**
     * @author toidicakhia
     * @reason send movement input state for 1.21.2+
     */
    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void onUpdateReturn(CallbackInfo ci) {
        MovementState newState = new MovementState(
            movementInput.moveForward > 0.0F,
            movementInput.moveForward < 0.0F,
            movementInput.moveStrafe > 0.0F,
            movementInput.moveStrafe < 0.0F,
            movementInput.jump,
            movementInput.sneak,
            Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown()
        );

        if (!newState.equals(lastState) && ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_21_2)) {
            ViaPacketUtil.sendPacketMovementInputv1212(newState);
            lastState = newState;
        }
    }
}
