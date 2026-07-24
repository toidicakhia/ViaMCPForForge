package me.toidicakhia.viamcpforforge.handler.block;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import me.toidicakhia.viamcpforforge.utils.ViaVersionUtils;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class BlockLilyPadHandler {

    public static AxisAlignedBB handleCollisionBoundingBox(BlockPos pos) {
        if (ViaVersionUtils.isCurrentVersionNewerThanOrEqualTo(ProtocolVersion.v1_9))
            return new AxisAlignedBB(pos.getX() + 0.0625D, pos.getY() + 0.0D, pos.getZ() + 0.0625D, pos.getX() + 0.9375D, pos.getY() + 0.09375D, pos.getZ() + 0.9375D);
        return new AxisAlignedBB(pos.getX() + 0.0D, pos.getY() + 0.0D, pos.getZ() + 0.0D, pos.getX() + 1.0D, pos.getY() + 0.015625D, pos.getZ() + 1.0D);
    }

}
