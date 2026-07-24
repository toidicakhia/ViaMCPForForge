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

package me.toidicakhia.viamcpforforge.handler.entity;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import me.toidicakhia.viamcpforforge.utils.MinecraftInstance;
import me.toidicakhia.viamcpforforge.utils.ViaPacketUtil;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import me.toidicakhia.viamcpforforge.utils.movement.MovementState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public final class EntityPlayerSPHandler extends MinecraftInstance {

    private static MovementState lastState;

    public static double resolveThreshold() {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_18_2))
            return 0.0002 * 0.0002;

        return 0.03 * 0.03;
    }

    public static int resolvePositionUpdateTicksForFlag(int positionUpdateTicks) {
        if (ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8))
            return positionUpdateTicks - 1;

        return positionUpdateTicks;
    }

    public static int afterLastReportedPitch(int positionUpdateTicks) {
        if (ViaLoadingBase.getInstance().getTargetVersion().newerThan(ProtocolVersion.v1_8))
            return positionUpdateTicks;

        return positionUpdateTicks - 1;
    }

    public static boolean shouldSendMovementState(MovementState newState, MovementState lastState) {
        return !newState.equals(lastState) && ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_21_2);
    }

    public static EntityItem handleDropItem(boolean dropAll) {
        InventoryPlayer inventoryPlayer = mc.thePlayer.inventory;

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
            mc.thePlayer.swingItem();

        return null;
    }

    public static void handleMovementState() {
        MovementState newState = new MovementState(
        mc.thePlayer.movementInput.moveForward > 0.0F,
        mc.thePlayer.movementInput.moveForward < 0.0F,
        mc.thePlayer.movementInput.moveStrafe > 0.0F,
        mc.thePlayer.movementInput.moveStrafe < 0.0F,
            mc.thePlayer.movementInput.jump,
            mc.thePlayer.movementInput.sneak,
            mc.gameSettings.keyBindSprint.isKeyDown()
        );

        if (EntityPlayerSPHandler.shouldSendMovementState(newState, lastState)) {
            ViaPacketUtil.sendPacketMovementInputv1212(newState);
            lastState = newState;
        }
    }
}
