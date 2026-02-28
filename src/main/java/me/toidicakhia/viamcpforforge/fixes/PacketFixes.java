package me.toidicakhia.viamcpforforge.fixes;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

public class PacketFixes {

	public static boolean handlePacket(Packet<?> packet) {
//		if (packet instanceof C08PacketPlayerBlockPlacement) {
//			if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_11)) {
//				C08PacketPlayerBlockPlacement placement = (C08PacketPlayerBlockPlacement) packet;
//				placement.facingX /= 16f;
//				placement.facingY /= 16f;
//				placement.facingZ /= 16f;
//			}
//		}
//
//		if (packet instanceof C03PacketPlayer) {
//			C03PacketPlayer playerPacket = (C03PacketPlayer) packet;
//			if (!playerPacket.moving && !playerPacket.rotating) {
//				return !ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9);
//			}
//		}

		return true;
	}
}
