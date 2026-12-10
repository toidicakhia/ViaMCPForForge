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
import de.florianmichael.viamcp.fixes.AttackOrder;
import me.toidicakhia.viamcpforforge.utils.ViaPacketUtil;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import me.toidicakhia.viamcpforforge.utils.movement.MovementState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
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

    @Unique
    private static MovementState lastState;

    @ModifyConstant(method = "onUpdateWalkingPlayer", constant = @Constant(doubleValue = 9.0E-4))
    private double modifyThreshold(double original) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_18_2))
            return 0.0002 * 0.0002;

        return 0.03 * 0.03;
    }

    @Redirect(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;positionUpdateTicks:I", ordinal = 0))
    private int redirectPositionUpdateTicksForFlag(EntityPlayerSP instance) {
        if (ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8))
            return positionUpdateTicks - 1;

        return positionUpdateTicks;
    }

    @Inject(method = "onUpdateWalkingPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;lastReportedPitch:F", shift = At.Shift.AFTER))
    private void afterLastReportedPitch(CallbackInfo ci) {
        if (!ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8))
            this.positionUpdateTicks--;
        this.positionUpdateTicks++;
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void onUpdateReturn(CallbackInfo ci) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        MovementState newState = new MovementState(
            self.movementInput.moveForward > 0.0F,
            self.movementInput.moveForward < 0.0F,
            self.movementInput.moveStrafe > 0.0F,
            self.movementInput.moveStrafe < 0.0F,
            self.movementInput.jump,
            self.movementInput.sneak,
            Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown()
        );

        if (!newState.equals(lastState) && ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_21_2)) {
            ViaPacketUtil.sendPacketMovementInputv1212(newState);
            lastState = newState;
        }
    }

    /**
     * @author FlorianMichael (ViaMCP GrimAC PacketOrderB fix)
     * @reason On 1.9+ send the swing as a raw 1.9 packet instead of the queued 1.8 C0A packet,
     * so it is not reordered after the attack/interact packet by ViaRewind
     */
    @Redirect(method = "swingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V"))
    private void redirectSwingAnimationPacket(NetHandlerPlayClient handler, Packet packet) {
        if (packet instanceof C0APacketAnimation
                && ViaLoadingBase.getInstance() != null
                && ViaLoadingBase.getInstance().getTargetVersion() != null
                && ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8)
                && AttackOrder.send1_9Animation()) {
            return;
        }
        handler.addToSendQueue(packet);
    }

    /**
     * @author toidicakhia
     * @reason 1.17 drop item fix
     */
    @Overwrite
    public EntityItem dropOneItem(boolean dropAll) {
        EntityPlayerSP self = (EntityPlayerSP) (Object) this;
        Minecraft mc = Minecraft.getMinecraft();
        InventoryPlayer inventoryPlayer = self.inventory;

        if (inventoryPlayer.mainInventory[inventoryPlayer.currentItem] != null) {
            if (inventoryPlayer.mainInventory[inventoryPlayer.currentItem].stackSize == 0) {
                inventoryPlayer.mainInventory[inventoryPlayer.currentItem] = null;
            } else {
                int stackSize = dropAll ? inventoryPlayer.mainInventory[inventoryPlayer.currentItem].stackSize : 1;
                inventoryPlayer.mainInventory[inventoryPlayer.currentItem].stackSize -= stackSize;
            }
        }

        C07PacketPlayerDigging.Action action = dropAll ? C07PacketPlayerDigging.Action.DROP_ALL_ITEMS : C07PacketPlayerDigging.Action.DROP_ITEM;
        mc.getNetHandler().addToSendQueue(new C07PacketPlayerDigging(action, BlockPos.ORIGIN, EnumFacing.DOWN));

        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_17))
            self.swingItem();

        return null;
    }
}
