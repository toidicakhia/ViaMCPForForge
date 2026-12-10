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

package de.florianmichael.viamcp;

import com.mojang.authlib.GameProfile;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viabackwards.protocol.v1_20_3to1_20_2.Protocol1_20_3To1_20_2;
import com.viaversion.viabackwards.protocol.v26_2to26_1.Protocol26_2To26_1;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viaversion.api.protocol.Protocol;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandler;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.base.ServerboundLoginPackets;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ServerboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ServerboundPackets1_19_4;
import com.viaversion.viaversion.protocols.v1_20to1_20_2.Protocol1_20To1_20_2;
import com.viaversion.viaversion.protocols.v1_20to1_20_2.packet.ServerboundConfigurationPackets1_20_2;
import com.viaversion.viaversion.protocols.v1_20to1_20_2.storage.ConfigurationState;
import com.viaversion.viaversion.protocols.v1_21_11to26_1.packet.ClientboundPackets26_1;
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import de.florianmichael.viamcp.gui.AsyncVersionSlider;
import me.toidicakhia.viamcpforforge.utils.attributes.NewAttributes;
import net.minecraft.client.Minecraft;

import java.io.File;

public class ViaMCP {
    public final static int NATIVE_VERSION = 47;
    public static ViaMCP INSTANCE;

    /**
     * The connection of the current login, captured by {@link #fixHypixelLogin()} when the
     * server acknowledges the login. Used by the configuration-phase packets sent from
     * {@code Minecraft#runTick()} (see MixinMinecraft).
     */
    public UserConnection user;

    public static void create() {
        INSTANCE = new ViaMCP();
    }

    private AsyncVersionSlider asyncVersionSlider;

    public ViaMCP() {
        ViaLoadingBase.ViaLoadingBaseBuilder.create().runDirectory(new File("ViaMCP")).nativeVersion(NATIVE_VERSION).onProtocolReload(protocolVersion -> {
            if (getAsyncVersionSlider() != null) {
                getAsyncVersionSlider().setVersion(protocolVersion);
            }
        }).build();

        applyFix();
    }

    public void applyFix() {
        // We handle the transaction differences in the net code (see the packet mixins),
        // so the Via handlers can pass those packets through unchanged
        fixTransactions();
        fixPacketInOnePointTwenty();
        fixHypixelLogin();
        fix26_2Attributes();
    }

    private void fixTransactions() {
        // We handle the differences between those versions in the net code, so we can make the Via handlers pass through
        final Protocol1_17To1_16_4 protocol = Via.getManager().getProtocolManager().getProtocol(Protocol1_17To1_16_4.class);
        protocol.registerClientbound(ClientboundPackets1_17.PING, ClientboundPackets1_16_2.CONTAINER_ACK, wrapper -> {
        }, true);
        protocol.registerServerbound(ServerboundPackets1_16_2.CONTAINER_ACK, ServerboundPackets1_17.PONG, wrapper -> {
        }, true);
    }

    private void fixPacketInOnePointTwenty() {
        final Protocol1_20To1_20_2 protocol = Via.getManager().getProtocolManager().getProtocol(Protocol1_20To1_20_2.class);
        protocol.registerServerbound(State.CONFIGURATION, ServerboundConfigurationPackets1_20_2.CUSTOM_PAYLOAD.getId(), -1, queueServerboundPacket(ServerboundPackets1_19_4.CUSTOM_PAYLOAD), true);
        protocol.registerServerbound(State.CONFIGURATION, ServerboundConfigurationPackets1_20_2.KEEP_ALIVE.getId(), -1, queueServerboundPacket(ServerboundPackets1_19_4.KEEP_ALIVE), true);
        protocol.registerServerbound(State.CONFIGURATION, ServerboundConfigurationPackets1_20_2.PONG.getId(), -1, queueServerboundPacket(ServerboundPackets1_19_4.PONG), true);
    }

    private PacketHandler queueServerboundPacket(final ServerboundPackets1_19_4 packetType) {
        return wrapper -> {
            wrapper.setPacketType(packetType);
            wrapper.user().get(ConfigurationState.class).addServerboundPacketToQueue(wrapper);
            wrapper.cancel();
        };
    }

    /**
     * Hypixel join fix (ported from ViaMCP): capture the {@link UserConnection} on login
     * acknowledge and rewrite the login {@code HELLO} packet with the session profile, so
     * 1.21.4+ logins carry the correct name/UUID. The brand and client-information packets
     * Hypixel expects during the configuration phase are sent from MixinMinecraft#runTick().
     */
    private void fixHypixelLogin() {
        final Protocol1_20_3To1_20_2 protocol = Via.getManager().getProtocolManager().getProtocol(Protocol1_20_3To1_20_2.class);
        if (protocol == null) return;

        protocol.registerServerbound(State.LOGIN, ServerboundLoginPackets.LOGIN_ACKNOWLEDGED, packetWrapper -> {
            this.user = packetWrapper.user();
            NewAttributes.reset();
        });
        protocol.registerServerbound(State.LOGIN, ServerboundLoginPackets.HELLO, packetWrapper -> {
            final Minecraft mc = Minecraft.getMinecraft();
            final GameProfile profile = mc != null && mc.getSession() != null ? mc.getSession().getProfile() : null;
            if (profile == null || profile.getName() == null || profile.getId() == null) {
                return; // Keep the packet as transformed by the lower protocols
            }

            packetWrapper.cancel();
            final PacketWrapper packet = PacketWrapper.create(ServerboundLoginPackets.HELLO, packetWrapper.user());
            packet.write(Types.STRING, profile.getName());
            packet.write(Types.UUID, profile.getId());
            packet.sendToServer(Protocol1_20_3To1_20_2.class);
        });
    }

    /**
     * 26.2 attributes fix (ported from ViaMCP): same attribute-id remapping as ViaBackwards'
     * own handler, but additionally records the computed final values of the attributes that
     * were introduced in 26.2 ({@code air_drag_modifier}, {@code friction_modifier},
     * {@code bounciness}) for the local player. MixinEntityLivingBase then uses those values
     * in place of the hard-coded 1.8 constants (0.98 vertical drag, 0.91 friction).
     */
    private void fix26_2Attributes() {
        final Protocol26_2To26_1 protocol = Via.getManager().getProtocolManager().getProtocol(Protocol26_2To26_1.class);
        if (protocol == null) return;

        protocol.registerClientbound(ClientboundPackets26_1.UPDATE_ATTRIBUTES, ClientboundPackets26_1.UPDATE_ATTRIBUTES, handler -> {
            if (protocol.getMappingData() == null) return;

            final int entityId = handler.passthrough(Types.VAR_INT);
            final int size = handler.passthrough(Types.VAR_INT);
            int newSize = size;
            final boolean localPlayer = isLocalPlayer(handler.user(), protocol, entityId);

            for (int i = 0; i < size; i++) {
                final int attributeId = handler.read(Types.VAR_INT);
                final int mappedId = protocol.getMappingData().getNewAttributeId(attributeId);
                String attributeKey = null;
                try {
                    attributeKey = protocol.getMappingData().getAttributeMappings().identifier(attributeId);
                } catch (Throwable ignored) {
                }

                final double base = handler.read(Types.DOUBLE);
                final int modifierSize = handler.read(Types.VAR_INT);

                double addValue = 0.0D;
                double addMultipliedBase = 0.0D;
                double multipliedTotal = 1.0D;

                if (mappedId == -1) {
                    newSize--;
                } else {
                    handler.write(Types.VAR_INT, mappedId);
                    handler.write(Types.DOUBLE, base);
                    handler.write(Types.VAR_INT, modifierSize);
                }

                for (int j = 0; j < modifierSize; j++) {
                    final String modifierId = handler.read(Types.STRING);
                    final double amount = handler.read(Types.DOUBLE);
                    final byte operation = handler.read(Types.BYTE);

                    if (operation == 0) {
                        addValue += amount;
                    } else if (operation == 1) {
                        addMultipliedBase += amount;
                    } else if (operation == 2) {
                        multipliedTotal *= 1.0D + amount;
                    }

                    if (mappedId != -1) {
                        handler.write(Types.STRING, modifierId);
                        handler.write(Types.DOUBLE, amount);
                        handler.write(Types.BYTE, operation);
                    }
                }

                if (localPlayer) {
                    final double finalValue = (base + addValue + base * addMultipliedBase) * multipliedTotal;
                    final NewAttributes attributes = NewAttributes.localPlayer();
                    if ("minecraft:air_drag_modifier".equals(attributeKey)) {
                        attributes.setAirDrag(finalValue);
                    } else if ("minecraft:bounciness".equals(attributeKey)) {
                        attributes.setBounciness(finalValue);
                    } else if ("minecraft:friction_modifier".equals(attributeKey)) {
                        attributes.setFriction(finalValue);
                    }
                }
            }

            if (size != newSize) {
                handler.set(Types.VAR_INT, 1, newSize);
            }
        }, true);
    }

    private boolean isLocalPlayer(final UserConnection connection, final Protocol<?, ?, ?, ?> protocol, final int entityId) {
        try {
            final EntityTracker tracker = connection.getEntityTracker(protocol);
            if (tracker != null && tracker.hasClientEntityId() && tracker.clientEntityId() == entityId) {
                return true;
            }
        } catch (Throwable ignored) {
        }

        final Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.thePlayer != null && mc.thePlayer.getEntityId() == entityId;
    }

    public void initAsyncSlider() {
        this.initAsyncSlider(5, 5, 110, 20);
    }

    public void initAsyncSlider(int x, int y, int width, int height) {
        asyncVersionSlider = new AsyncVersionSlider(-1, x, y, Math.max(width, 110), height);
    }

    public AsyncVersionSlider getAsyncVersionSlider() {
        return asyncVersionSlider;
    }
}
