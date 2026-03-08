/*
 * ViaMCPForForge
 * A mod that it helps you play on any version to 1.21.11.
 * Copyright 2024-2026 by toidicakhia
 */
package me.toidicakhia.viamcpforforge.utils;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.vialoadingbase.ViaLoadingBase;

public class ViaVersionUtils {

    public static boolean isCurrentVersionNewerThanOrEqualTo(ProtocolVersion version) {
        return ViaLoadingBase.getInstance().getTargetVersion().newerThanOrEqualTo(version);
    }

    public static boolean isCurrentVersionOlderThanOrEqualTo(ProtocolVersion version) {
        return ViaLoadingBase.getInstance().getTargetVersion().olderThanOrEqualTo(version);
    }

    public static boolean isCurrentVersionNewerThan(ProtocolVersion version) {
        return ViaLoadingBase.getInstance().getTargetVersion().newerThan(version);
    }

    public static boolean isCurrentVersionOlderThan(ProtocolVersion version) {
        return ViaLoadingBase.getInstance().getTargetVersion().olderThan(version);
    }

    public static boolean isCurrentVersionInRangeFromTo(ProtocolVersion fromVersion, ProtocolVersion toVersion) {
        return isCurrentVersionNewerThanOrEqualTo(fromVersion) &&
                isCurrentVersionOlderThanOrEqualTo(toVersion);
    }
}
