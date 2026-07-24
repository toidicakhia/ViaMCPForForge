package me.toidicakhia.viamcpforforge.handler.entity;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class EntityHandler {

    public static void handleCollisionBorderSize(final CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9)) {
            callbackInfoReturnable.setReturnValue(0.0F);
        }
    }

}
