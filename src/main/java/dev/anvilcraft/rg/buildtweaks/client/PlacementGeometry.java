package dev.anvilcraft.rg.buildtweaks.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * Pure geometry and protocol utilities for 5-way flexible placement, Carpet/Servux
 * accurate placement hit-vector encoding, restriction modes, and grid stepping.
 */
public final class PlacementGeometry {
    private static final double CENTER_MIN = 0.25;
    private static final double CENTER_MAX = 0.75;

    private PlacementGeometry() {
    }

    public enum HitPart {
        CENTER,
        LEFT,
        RIGHT,
        TOP,
        BOTTOM
    }

    /**
     * Classifies a hit point on a block face into the classic 5-way Tweakeroo partition.
     */
    public static @NotNull HitPart getHitPart(@NotNull Direction face, @NotNull BlockPos pos, @NotNull Vec3 hitVec) {
        double rx = hitVec.x - pos.getX();
        double ry = hitVec.y - pos.getY();
        double rz = hitVec.z - pos.getZ();

        double u;
        double v;
        switch (face.getAxis()) {
            case Y -> {
                u = rx;
                v = rz;
            }
            case X -> {
                u = rz;
                v = ry;
            }
            case Z -> {
                u = rx;
                v = ry;
            }
            default -> {
                u = 0.5;
                v = 0.5;
            }
        }

        if (u >= CENTER_MIN && u <= CENTER_MAX && v >= CENTER_MIN && v <= CENTER_MAX) {
            return HitPart.CENTER;
        }

        double du = u - 0.5;
        double dv = v - 0.5;
        if (Math.abs(du) >= Math.abs(dv)) {
            return du > 0 ? HitPart.RIGHT : HitPart.LEFT;
        }
        return dv > 0 ? HitPart.TOP : HitPart.BOTTOM;
    }

    /**
     * Resolves the 3D {@link Direction} corresponding to a 5-way {@link HitPart} on a given face.
     */
    public static @NotNull Direction getPartDirection(@NotNull Direction face, @NotNull HitPart part) {
        if (part == HitPart.CENTER) {
            return face;
        }
        return switch (face.getAxis()) {
            case Y -> switch (part) {
                case LEFT -> Direction.WEST;
                case RIGHT -> Direction.EAST;
                case TOP -> Direction.SOUTH;
                case BOTTOM -> Direction.NORTH;
                default -> face;
            };
            case X -> switch (part) {
                case LEFT -> Direction.NORTH;
                case RIGHT -> Direction.SOUTH;
                case TOP -> Direction.UP;
                case BOTTOM -> Direction.DOWN;
                default -> face;
            };
            case Z -> switch (part) {
                case LEFT -> Direction.WEST;
                case RIGHT -> Direction.EAST;
                case TOP -> Direction.UP;
                case BOTTOM -> Direction.DOWN;
                default -> face;
            };
        };
    }

    /**
     * Encodes the Carpet / Servux accurate-placement protocol into the hit vector X coordinate.
     * Servers supporting Carpet/Servux decode {@code protocolValue = ((int)(hitX - posX) - 2) / 2}.
     */
    public static @NotNull Vec3 encodeAccurateHitVec(
        @NotNull BlockPos pos,
        @NotNull Vec3 originalHit,
        @NotNull Direction desiredFacing,
        boolean reverse,
        boolean into
    ) {
        Direction finalFacing = reverse ? desiredFacing.getOpposite() : desiredFacing;
        int protocolValue = finalFacing.get3DDataValue();
        if (into) {
            protocolValue += 16;
        }
        double fracX = originalHit.x - Math.floor(originalHit.x);
        double encodedX = pos.getX() + fracX + 2.0 + (protocolValue * 2.0);
        return new Vec3(encodedX, originalHit.y, originalHit.z);
    }

    /**
     * Checks whether {@code target} satisfies the active restriction mode relative to {@code anchor}.
     */
    public static boolean matchesRestriction(
        @NotNull BlockPos anchor,
        @NotNull Direction anchorFace,
        @NotNull BlockPos target,
        @NotNull String mode
    ) {
        int dx = target.getX() - anchor.getX();
        int dy = target.getY() - anchor.getY();
        int dz = target.getZ() - anchor.getZ();

        return switch (mode.toUpperCase()) {
            case "FACE" -> switch (anchorFace.getAxis()) {
                case X -> dx == 0;
                case Y -> dy == 0;
                case Z -> dz == 0;
            };
            case "COLUMN" -> dx == 0 && dz == 0;
            case "LINE" -> (dx == 0 && dy == 0) || (dx == 0 && dz == 0) || (dy == 0 && dz == 0);
            case "PLANE" -> dx == 0 || dy == 0 || dz == 0;
            case "LAYER" -> dy == 0;
            case "DIAG" -> (Math.abs(dx) == Math.abs(dz) && dy == 0)
                || (Math.abs(dx) == Math.abs(dy) && dz == 0)
                || (Math.abs(dy) == Math.abs(dz) && dx == 0);
            default -> true;
        };
    }

    /**
     * Checks whether {@code target} lies on the integer grid step relative to {@code anchor}.
     */
    public static boolean matchesGrid(@NotNull BlockPos anchor, @NotNull BlockPos target, int step) {
        int s = Math.max(1, step);
        return Math.floorMod(target.getX() - anchor.getX(), s) == 0
            && Math.floorMod(target.getY() - anchor.getY(), s) == 0
            && Math.floorMod(target.getZ() - anchor.getZ(), s) == 0;
    }
}
