package me.toidicakhia.viamcpforforge.handler.block;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;

public class BlockLadderHandler {

    public static float handleLadderBB() {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9))
            return 0.1875F;

        return 0.125F;
    }

}
