package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.rg.api.client.RGColorUtil;
import dev.anvilcraft.rg.api.client.render.RGWorldRenderHelper;
import dev.anvilcraft.rg.buildtweaks.BuildTweaks;
import dev.anvilcraft.rg.buildtweaks.BuildTweaksRules;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * 3D world overlays for BuildTweaks rendered through RollingGate's {@link RGWorldRenderHelper}:
 * 5-way flexible placement face grid and active placement/breaking restriction anchor boxes.
 */
public final class BuildTweaksOverlay {
    private static final double EPS = 0.004;

    private BuildTweaksOverlay() {
    }

    public static void register() {
        RGWorldRenderHelper.register(BuildTweaks.id("overlays"), BuildTweaksOverlay::collect);
    }

    private static void collect(@NotNull RGWorldRenderHelper.RenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        int primaryColor = RGColorUtil.parseArgb(BuildTweaksRules.overlayColor, 0xCC4FA8FF);
        int highlightColor = RGColorUtil.parseArgb(BuildTweaksRules.highlightColor, 0xCC4ADE80);

        // 1. 5-Way Flexible Placement Face Overlay
        if (BuildTweaksRules.flexibleBlockPlacement && BuildTweaksRules.showFlexibleOverlay) {
            HitResult hit = mc.hitResult;
            if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
                drawFiveWayOverlay(ctx, blockHit.getBlockPos(), blockHit.getDirection(), blockHit.getLocation(), primaryColor, highlightColor);
            }
        }

        // 2. Placement / Breaking Restriction Anchor Highlight
        if (BuildTweaksRules.showRestrictionOverlay) {
            BlockPos placeAnchor = PlacementTweaksHandler.getPlacementAnchor();
            if (placeAnchor != null && (BuildTweaksRules.placementRestriction || BuildTweaksRules.placementGrid)) {
                ctx.drawBoxOutline(new AABB(placeAnchor).inflate(0.01), highlightColor, 2.5f);
            }
            BlockPos breakAnchor = BreakingTweaksHandler.getBreakingAnchor();
            if (breakAnchor != null && (BuildTweaksRules.breakingRestriction || BuildTweaksRules.breakingGrid)) {
                ctx.drawBoxOutline(new AABB(breakAnchor).inflate(0.01), 0xCCFF5555, 2.5f);
            }
        }
    }

    private static void drawFiveWayOverlay(
        RGWorldRenderHelper.RenderContext ctx,
        BlockPos pos,
        Direction face,
        Vec3 hitVec,
        int lineColor,
        int activeColor
    ) {
        // Outer square + inner center square (0.25..0.75) + 4 diagonal corner dividers
        Vec3 c00 = facePoint(pos, face, 0.0, 0.0);
        Vec3 c10 = facePoint(pos, face, 1.0, 0.0);
        Vec3 c11 = facePoint(pos, face, 1.0, 1.0);
        Vec3 c01 = facePoint(pos, face, 0.0, 1.0);

        Vec3 i00 = facePoint(pos, face, 0.25, 0.25);
        Vec3 i10 = facePoint(pos, face, 0.75, 0.25);
        Vec3 i11 = facePoint(pos, face, 0.75, 0.75);
        Vec3 i01 = facePoint(pos, face, 0.25, 0.75);

        // Outer border
        ctx.drawLine(c00, c10, lineColor, 2.0f);
        ctx.drawLine(c10, c11, lineColor, 2.0f);
        ctx.drawLine(c11, c01, lineColor, 2.0f);
        ctx.drawLine(c01, c00, lineColor, 2.0f);

        // Inner box
        ctx.drawLine(i00, i10, lineColor, 2.0f);
        ctx.drawLine(i10, i11, lineColor, 2.0f);
        ctx.drawLine(i11, i01, lineColor, 2.0f);
        ctx.drawLine(i01, i00, lineColor, 2.0f);

        // Diagonals
        ctx.drawLine(c00, i00, lineColor, 1.8f);
        ctx.drawLine(c10, i10, lineColor, 1.8f);
        ctx.drawLine(c11, i11, lineColor, 1.8f);
        ctx.drawLine(c01, i01, lineColor, 1.8f);

        // Highlight active quadrant
        PlacementGeometry.HitPart part = PlacementGeometry.getHitPart(face, pos, hitVec);
        int fill = RGColorUtil.withAlpha(activeColor, 0.35f);
        switch (part) {
            case CENTER -> ctx.drawFilledQuad(i00, i10, i11, i01, fill);
            case LEFT -> ctx.drawFilledQuad(c00, i00, i01, c01, fill);
            case RIGHT -> ctx.drawFilledQuad(i10, c10, c11, i11, fill);
            case BOTTOM -> ctx.drawFilledQuad(c00, c10, i10, i00, fill);
            case TOP -> ctx.drawFilledQuad(i01, i11, c11, c01, fill);
        }
    }

    private static Vec3 facePoint(BlockPos pos, Direction face, double u, double v) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        return switch (face) {
            case DOWN -> new Vec3(x + u, y - EPS, z + v);
            case UP -> new Vec3(x + u, y + 1.0 + EPS, z + v);
            case NORTH -> new Vec3(x + u, y + v, z - EPS);
            case SOUTH -> new Vec3(x + u, y + v, z + 1.0 + EPS);
            case WEST -> new Vec3(x - EPS, y + v, z + u);
            case EAST -> new Vec3(x + 1.0 + EPS, y + v, z + u);
        };
    }
}
