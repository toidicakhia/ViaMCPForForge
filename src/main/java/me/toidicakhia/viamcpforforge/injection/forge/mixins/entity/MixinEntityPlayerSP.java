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

import me.toidicakhia.viamcpforforge.handler.entity.EntityPlayerSPHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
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

    @ModifyConstant(method = "onUpdateWalkingPlayer", constant = @Constant(doubleValue = 9.0E-4))
    private double modifyThreshold(double original) {
        return EntityPlayerSPHandler.resolveThreshold();
    }

    @Redirect(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;positionUpdateTicks:I", ordinal = 0))
    private int redirectPositionUpdateTicksForFlag(EntityPlayerSP instance) {
        return EntityPlayerSPHandler.resolvePositionUpdateTicksForFlag(positionUpdateTicks);
    }

    @Inject(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;lastReportedPitch:F", shift = At.Shift.AFTER))
    private void afterLastReportedPitch(CallbackInfo ci) {
        this.positionUpdateTicks = EntityPlayerSPHandler.afterLastReportedPitch(this.positionUpdateTicks);
        this.positionUpdateTicks++;
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void onUpdateReturn(CallbackInfo ci) {
        EntityPlayerSPHandler.handleMovementState();
    }

    /**
     * @author toidicakhia
     * @reason 1.17 drop item fix
     */
    @Overwrite
    public EntityItem dropOneItem(boolean dropAll) {
        return EntityPlayerSPHandler.handleDropItem(dropAll);
    }
}
