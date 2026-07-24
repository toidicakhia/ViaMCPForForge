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

package me.toidicakhia.viamcpforforge.utils;

import me.toidicakhia.viamcpforforge.utils.movement.MovementState;
import net.minecraft.network.play.client.C0CPacketInput;

public class ViaPacketUtil extends MinecraftInstance {

    public static void sendPacketMovementInputv1212(MovementState state) {
        float forward = 0.0F;
        float strafe = 0.0F;

        if (state.isForwardPositive()) forward += 1.0F;
        if (state.isForwardNegative()) forward -= 1.0F;
        if (state.isStrafePositive()) strafe += 1.0F;
        if (state.isStrafeNegative()) strafe -= 1.0F;

        mc.getNetHandler().addToSendQueue(new C0CPacketInput(strafe, forward, state.isJump(), state.isSneak()));
    }
}
