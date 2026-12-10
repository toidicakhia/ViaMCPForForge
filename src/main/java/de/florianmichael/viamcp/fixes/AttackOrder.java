/*
 * This file is part of ViaMCP - https://github.com/FlorianMichael/ViaMCP
 * Copyright (C) 2020-2024 FlorianMichael/EnZaXD <florian.michael07@gmail.com> and contributors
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

package de.florianmichael.viamcp.fixes;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_9;
import com.viaversion.viarewind.protocol.v1_9to1_8.Protocol1_9To1_8;
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;

import java.util.Collection;

public class AttackOrder {
    private final static Minecraft mc = Minecraft.getMinecraft();

    public static void sendConditionalSwing(MovingObjectPosition mop) {
        if (mop != null && mop.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) mc.thePlayer.swingItem();
    }

    public static void sendFixedAttack(EntityPlayer entityIn, Entity target) {
        if (ViaLoadingBase.getInstance().getTargetVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            mc.thePlayer.swingItem();
            mc.playerController.attackEntity(entityIn, target);
        } else {
            mc.playerController.attackEntity(entityIn, target);
            mc.thePlayer.swingItem();
        }
    }

    /**
     * Sends a raw 1.9 {@code SWING} packet instead of the 1.8 {@code C0A} animation packet.
     * ViaRewind queues 1.8 swing packets until the next movement packet, which reorders the
     * swing after the attack packet on 1.9+ servers and trips GrimAC's PacketOrderB check.
     * Bypassing that queue keeps swing/attack ordering identical to a native 1.9+ client.
     *
     * @return {@code true} if the packet was sent, {@code false} if there is no Via connection
     * (e.g. singleplayer) and the caller should fall back to the vanilla packet
     */
    public static boolean send1_9Animation() {
        if (Via.getManager() == null) return false;

        Collection<UserConnection> connections = Via.getManager().getConnectionManager().getConnections();
        if (connections == null || connections.isEmpty()) return false;

        UserConnection connection = connections.iterator().next();
        PacketWrapper swing = PacketWrapper.create(ServerboundPackets1_9.SWING, connection);
        swing.write(Types.VAR_INT, 0); // Main hand
        swing.sendToServer(Protocol1_9To1_8.class);
        return true;
    }
}
