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

package me.toidicakhia.viamcpforforge.utils.attributes;

/**
 * Values of the attributes introduced in Minecraft 26.2
 * ({@code minecraft:air_drag_modifier}, {@code minecraft:friction_modifier} and
 * {@code minecraft:bounciness}) for the local player, captured from
 * {@code UPDATE_ATTRIBUTES} packets by {@code ViaMCP#fix26_2Attributes()}.
 * <p>
 * A value of {@link Double#NaN} means the attribute has not been sent by the
 * server yet, in which case callers must keep the vanilla 1.8 constant.
 */
public class NewAttributes {

    private static volatile NewAttributes localPlayer;

    public static NewAttributes localPlayer() {
        NewAttributes attributes = localPlayer;
        if (attributes == null) {
            synchronized (NewAttributes.class) {
                attributes = localPlayer;
                if (attributes == null) {
                    attributes = new NewAttributes();
                    localPlayer = attributes;
                }
            }
        }
        return attributes;
    }

    public static void reset() {
        localPlayer = null;
    }

    private double airDrag = Double.NaN;
    private double friction = Double.NaN;
    private double bounciness = Double.NaN;

    public void setAirDrag(double value) {
        this.airDrag = clamp(value, 0.0D, 2048.0D);
    }

    public void setFriction(double value) {
        this.friction = clamp(value, 0.0D, 2048.0D);
    }

    public void setBounciness(double value) {
        this.bounciness = clamp(value, 0.0D, 1.0D);
    }

    public double getAirDrag() {
        return airDrag;
    }

    public double getFriction() {
        return friction;
    }

    public double getBounciness() {
        return bounciness;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
