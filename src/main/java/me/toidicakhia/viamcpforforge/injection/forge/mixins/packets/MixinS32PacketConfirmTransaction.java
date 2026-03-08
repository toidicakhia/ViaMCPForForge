/*
 * ViaMCPForForge
 * A mod that it helps you play on any version to 1.21.11.
 * Copyright 2024-2026 by toidicakhia
 */
package me.toidicakhia.viamcpforforge.injection.forge.mixins.packets;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(S32PacketConfirmTransaction.class)
public class MixinS32PacketConfirmTransaction {

    @Shadow
    private short actionNumber;

    @Shadow
    private boolean field_148893_c;

    @Shadow
    private int windowId;

    /**
     * @author FlorianMichael
     * @reason 1.17+ transaction fix
     */

    @Overwrite
    public void readPacketData(PacketBuffer buf) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_17)) {
            this.windowId = buf.readInt();
        } else {
            this.windowId = buf.readUnsignedByte();
            this.actionNumber = buf.readShort();
            this.field_148893_c = buf.readBoolean();
        }
    }
}