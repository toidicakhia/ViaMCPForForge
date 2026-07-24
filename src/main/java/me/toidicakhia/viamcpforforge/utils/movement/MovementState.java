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

package me.toidicakhia.viamcpforforge.utils.movement;

import java.util.Objects;

public class MovementState {

    private final boolean forwardPositive;
    private final boolean forwardNegative;
    private final boolean strafePositive;
    private final boolean strafeNegative;
    private final boolean jump;
    private final boolean sneak;
    private final boolean sprint;

    public MovementState(boolean forwardPositive, boolean forwardNegative, boolean strafePositive, boolean strafeNegative, boolean jump, boolean sneak, boolean sprint) {
        this.forwardPositive = forwardPositive;
        this.forwardNegative = forwardNegative;
        this.strafePositive = strafePositive;
        this.strafeNegative = strafeNegative;
        this.jump = jump;
        this.sneak = sneak;
        this.sprint = sprint;
    }

    public boolean isForwardPositive() {
        return forwardPositive;
    }

    public boolean isForwardNegative() {
        return forwardNegative;
    }

    public boolean isStrafePositive() {
        return strafePositive;
    }

    public boolean isStrafeNegative() {
        return strafeNegative;
    }

    public boolean isJump() {
        return jump;
    }

    public boolean isSneak() {
        return sneak;
    }

    public boolean isSprint() {
        return sprint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MovementState that = (MovementState) o;
        return forwardPositive == that.forwardPositive && forwardNegative == that.forwardNegative && strafePositive == that.strafePositive && strafeNegative == that.strafeNegative && jump == that.jump && sneak == that.sneak && sprint == that.sprint;
    }

    @Override
    public int hashCode() {
        return Objects.hash(forwardPositive, forwardNegative, strafePositive, strafeNegative, jump, sneak, sprint);
    }
}
