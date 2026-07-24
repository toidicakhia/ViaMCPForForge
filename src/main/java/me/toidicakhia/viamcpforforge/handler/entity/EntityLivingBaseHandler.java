package me.toidicakhia.viamcpforforge.handler.entity;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;

public class EntityLivingBaseHandler {

    public static double handleMovementThreshold() {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9))
            return 0.003D;

        return 0.005D;
    }

}
