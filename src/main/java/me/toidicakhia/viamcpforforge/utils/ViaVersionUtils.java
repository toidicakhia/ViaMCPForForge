/*
 * This file is part of ViaMCPForForge - https://github.com/toidicakhia/ViaMCPForForge
 * Copyright (C) 2024-2026 toidicakhia and contributors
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
        return isCurrentVersionNewerThanOrEqualTo(fromVersion) && isCurrentVersionOlderThanOrEqualTo(toVersion);
    }
}
