/*
 * This file is part of ViaMCPForForge - https://github.com/toidicakhia/ViaMCPForForge
 * Copyright (C) 2024-2026 toidicakhia and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * this file is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.toidicakhia.viamcpforforge.injection.forge.mixins.client;

import com.viaversion.viabackwards.protocol.v1_19to1_18_2.Protocol1_19To1_18_2;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ServerboundPackets1_19;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

/**
 * SequenceId fix for 1.19+ (ported from ViaMCP): since 1.19, block digging/placing packets
 * carry an incrementing sequence id that the server uses to acknowledge predicted block
 * changes. The 1.8 C07/C08 packets have no sequence, so ViaBackwards would fill in a
 * constant {@code 0} for every packet. Sending the equivalent 1.19 packet directly with a
 * proper client-side counter keeps the sequence in sync with a native 1.19+ client.
 */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Unique
    private int viamcp$sequenceId;

    @Unique
    private int viamcp$getSequenceId() {
        return ++this.viamcp$sequenceId;
    }

    @Unique
    private UserConnection viamcp$firstConnection() {
        if (Via.getManager() == null) return null;

        Collection<UserConnection> connections = Via.getManager().getConnectionManager().getConnections();
        return connections == null || connections.isEmpty() ? null : connections.iterator().next();
    }

    @Unique
    private boolean viamcp$sendPlayerAction(C07PacketPlayerDigging packet) {
        UserConnection connection = viamcp$firstConnection();
        if (connection == null) return false;

        BlockPos pos = packet.getPosition();
        PacketWrapper wrapper = PacketWrapper.create(ServerboundPackets1_19.PLAYER_ACTION, connection);
        wrapper.write(Types.VAR_INT, packet.getStatus().ordinal());
        wrapper.write(Types.BLOCK_POSITION1_14, new BlockPosition(pos.getX(), pos.getY(), pos.getZ()));
        wrapper.write(Types.UNSIGNED_BYTE, (short) packet.getFacing().getIndex());
        wrapper.write(Types.VAR_INT, viamcp$getSequenceId());
        wrapper.sendToServer(Protocol1_19To1_18_2.class);
        return true;
    }

    @Unique
    private boolean viamcp$sendUseItemOn(C08PacketPlayerBlockPlacement packet) {
        UserConnection connection = viamcp$firstConnection();
        if (connection == null) return false;

        BlockPos pos = packet.getPosition();
        PacketWrapper wrapper = PacketWrapper.create(ServerboundPackets1_19.USE_ITEM_ON, connection);
        wrapper.write(Types.VAR_INT, 0); // Main hand
        wrapper.write(Types.BLOCK_POSITION1_14, new BlockPosition(pos.getX(), pos.getY(), pos.getZ()));
        wrapper.write(Types.VAR_INT, packet.getPlacedBlockDirection());
        wrapper.write(Types.FLOAT, packet.getPlacedBlockOffsetX());
        wrapper.write(Types.FLOAT, packet.getPlacedBlockOffsetY());
        wrapper.write(Types.FLOAT, packet.getPlacedBlockOffsetZ());
        wrapper.write(Types.BOOLEAN, false); // Inside block
        wrapper.write(Types.VAR_INT, viamcp$getSequenceId());
        wrapper.sendToServer(Protocol1_19To1_18_2.class);
        return true;
    }

    @Unique
    private boolean viamcp$sendUseItem() {
        UserConnection connection = viamcp$firstConnection();
        if (connection == null) return false;

        PacketWrapper wrapper = PacketWrapper.create(ServerboundPackets1_19.USE_ITEM, connection);
        wrapper.write(Types.VAR_INT, 0); // Main hand
        wrapper.write(Types.VAR_INT, viamcp$getSequenceId());
        wrapper.sendToServer(Protocol1_19To1_18_2.class);
        return true;
    }

    @Unique
    private boolean viamcp$isSequenceTarget() {
        return ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_19);
    }

    /**
     * @author FlorianMichael (ViaMCP SequenceId fix)
     * @reason Send START_DESTROY_BLOCK as a raw 1.19 PLAYER_ACTION packet with a sequence id
     */
    @Redirect(method = "clickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V"))
    private void redirectClickBlockPacket(NetHandlerPlayClient handler, Packet packet) {
        if (packet instanceof C07PacketPlayerDigging
                && ((C07PacketPlayerDigging) packet).getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK
                && viamcp$isSequenceTarget()
                && viamcp$sendPlayerAction((C07PacketPlayerDigging) packet)) {
            return;
        }
        handler.addToSendQueue(packet);
    }

    /**
     * @author FlorianMichael (ViaMCP SequenceId fix)
     * @reason Send START/STOP_DESTROY_BLOCK as raw 1.19 PLAYER_ACTION packets with a sequence id
     */
    @Redirect(method = "onPlayerDamageBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V"))
    private void redirectDamageBlockPacket(NetHandlerPlayClient handler, Packet packet) {
        if (packet instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging.Action status = ((C07PacketPlayerDigging) packet).getStatus();
            if ((status == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK
                    || status == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK)
                    && viamcp$isSequenceTarget()
                    && viamcp$sendPlayerAction((C07PacketPlayerDigging) packet)) {
                return;
            }
        }
        handler.addToSendQueue(packet);
    }

    /**
     * @author FlorianMichael (ViaMCP SequenceId fix)
     * @reason Send block placement as a raw 1.19 USE_ITEM_ON packet with a sequence id
     */
    @Redirect(method = "onPlayerRightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V"))
    private void redirectRightClickPacket(NetHandlerPlayClient handler, Packet packet) {
        if (packet instanceof C08PacketPlayerBlockPlacement
                && viamcp$isSequenceTarget()
                && viamcp$sendUseItemOn((C08PacketPlayerBlockPlacement) packet)) {
            return;
        }
        handler.addToSendQueue(packet);
    }

    /**
     * @author FlorianMichael (ViaMCP SequenceId fix)
     * @reason Send item use as a raw 1.19 USE_ITEM packet with a sequence id
     */
    @Redirect(method = "sendUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/NetHandlerPlayClient;addToSendQueue(Lnet/minecraft/network/Packet;)V"))
    private void redirectUseItemPacket(NetHandlerPlayClient handler, Packet packet) {
        if (packet instanceof C08PacketPlayerBlockPlacement
                && viamcp$isSequenceTarget()
                && viamcp$sendUseItem()) {
            return;
        }
        handler.addToSendQueue(packet);
    }
}
