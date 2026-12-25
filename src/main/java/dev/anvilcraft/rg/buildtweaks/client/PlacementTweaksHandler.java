package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.rg.buildtweaks.BuildTweaks;
import dev.anvilcraft.rg.buildtweaks.BuildTweaksRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pure-NeoForge handler for all Tweakeroo-equivalent block placement tweaks:
 * Flexible, Accurate, Fast, Restriction, Grid, Limit, Angel, Scaffold,
 * After-Clicker, Fake-Sneak, Pick-Before-Place, Y-Mirror, and Hangable-Entity Bypass.
 */
@EventBusSubscriber(modid = BuildTweaks.MODID, value = Dist.CLIENT)
public final class PlacementTweaksHandler {
    private static @Nullable BlockPos placementAnchor;
    private static @Nullable Direction placementAnchorFace;
    private static @Nullable BlockPos lastPlacedPos;
    private static int placedCountInHold = 0;
    private static boolean wasUseDown = false;
    private static boolean handlingInternal = false;

    private static final Deque<AfterClickTask> afterClickQueue = new ArrayDeque<>();

    private record AfterClickTask(BlockPos pos, Direction face, Vec3 hitVec, InteractionHand hand, int remaining) {
    }

    private PlacementTweaksHandler() {
    }

    public static @Nullable BlockPos getPlacementAnchor() {
        return placementAnchor;
    }

    public static @Nullable Direction getPlacementAnchorFace() {
        return placementAnchorFace;
    }

    @SubscribeEvent
    public static void onInteractionTriggered(@NotNull InputEvent.InteractionKeyMappingTriggered event) {
        if (handlingInternal || !event.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        MultiPlayerGameMode gameMode = mc.gameMode;
        if (player == null || level == null || gameMode == null) return;

        InteractionHand hand = event.getHand();
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = mc.hitResult;

        // 1. Hangable Entity Bypass (click through ItemFrame / Painting to block behind)
        if (BuildTweaksRules.hangableEntityBypass
            && hit instanceof EntityHitResult entityHit
            && entityHit.getEntity() instanceof HangingEntity) {
            BlockHitResult behind = raycastBlock(player, level, 5.0);
            if (behind.getType() == HitResult.Type.BLOCK) {
                event.setCanceled(true);
                event.setSwingHand(false);
                executeCustomPlace(mc, player, level, gameMode, hand, behind, false);
                return;
            }
        }

        // 2. Angel Block (place mid-air when looking at air)
        if (BuildTweaksRules.angelBlock
            && (hit == null || hit.getType() == HitResult.Type.MISS)
            && stack.getItem() instanceof BlockItem) {
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            Vec3 targetVec = eye.add(look.scale(BuildTweaksRules.angelBlockDistance));
            BlockPos airPos = BlockPos.containing(targetVec);
            if (level.getBlockState(airPos).canBeReplaced()) {
                Direction face = Direction.getApproximateNearest(-look.x, -look.y, -look.z);
                BlockHitResult synthetic = new BlockHitResult(targetVec, face, airPos, false);
                event.setCanceled(true);
                event.setSwingHand(false);
                executeCustomPlace(mc, player, level, gameMode, hand, synthetic, true);
                return;
            }
        }

        // 3. Scaffold Place (place below/in front of feet when bridging)
        if (BuildTweaksRules.scaffoldPlace
            && (hit == null || hit.getType() == HitResult.Type.MISS)
            && stack.getItem() instanceof BlockItem) {
            BlockPos below = player.blockPosition().below();
            Direction horiz = player.getDirection();
            BlockPos target = level.getBlockState(below).canBeReplaced() ? below : below.relative(horiz);
            if (level.getBlockState(target).canBeReplaced()) {
                BlockPos support = target.relative(horiz.getOpposite());
                if (!level.getBlockState(support).canBeReplaced()) {
                    BlockHitResult synthetic = new BlockHitResult(Vec3.atCenterOf(support), horiz, support, false);
                    event.setCanceled(true);
                    event.setSwingHand(false);
                    executeCustomPlace(mc, player, level, gameMode, hand, synthetic, false);
                    return;
                }
            }
        }

        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        // 4. Pick Before Place (select looked-at block from hotbar before placing)
        if (BuildTweaksRules.pickBeforePlace && hand == InteractionHand.MAIN_HAND) {
            pickBlockFromHotbar(player, level.getBlockState(blockHit.getBlockPos()));
            stack = player.getItemInHand(hand);
        }

        boolean needsCustomHandling = BuildTweaksRules.flexibleBlockPlacement
            || BuildTweaksRules.accurateBlockPlacement
            || BuildTweaksRules.placementRestriction
            || BuildTweaksRules.placementGrid
            || BuildTweaksRules.placementLimit
            || BuildTweaksRules.afterClicker
            || BuildTweaksRules.fakeSneakPlacement
            || BuildTweaksRules.yMirror;

        if (!needsCustomHandling) {
            return;
        }

        event.setCanceled(true);
        event.setSwingHand(false);
        executeCustomPlace(mc, player, level, gameMode, hand, blockHit, false);
    }

    private static void executeCustomPlace(
        Minecraft mc,
        LocalPlayer player,
        ClientLevel level,
        MultiPlayerGameMode gameMode,
        InteractionHand hand,
        BlockHitResult originalHit,
        boolean directTargetPos
    ) {
        BlockPos clickedPos = originalHit.getBlockPos();
        Direction face = originalHit.getDirection();
        Vec3 hitVec = originalHit.getLocation();

        BlockPos targetPos = directTargetPos
            ? clickedPos
            : (level.getBlockState(clickedPos).canBeReplaced() ? clickedPos : clickedPos.relative(face));

        // Flexible placement offset & rotation
        Direction desiredFacing = face;
        if (BuildTweaksRules.flexibleBlockPlacement) {
            PlacementGeometry.HitPart part = PlacementGeometry.getHitPart(face, clickedPos, hitVec);
            Direction partDir = PlacementGeometry.getPartDirection(face, part);
            String mode = BuildTweaksRules.flexiblePlacementMode;
            if ("OFFSET".equalsIgnoreCase(mode) || "BOTH".equalsIgnoreCase(mode)) {
                if (part != PlacementGeometry.HitPart.CENTER) {
                    BlockPos offsetPos = clickedPos.relative(partDir);
                    if (level.getBlockState(offsetPos).canBeReplaced()) {
                        targetPos = offsetPos;
                        face = partDir;
                    }
                }
            }
            if ("ROTATION".equalsIgnoreCase(mode) || "BOTH".equalsIgnoreCase(mode)) {
                desiredFacing = partDir;
            }
        }

        // Initialize anchor on first click of a hold
        if (placementAnchor == null) {
            placementAnchor = targetPos;
            placementAnchorFace = face;
            placedCountInHold = 0;
        }

        // Enforce placement limit
        if (BuildTweaksRules.placementLimit && placedCountInHold >= BuildTweaksRules.placementLimitCount) {
            return;
        }

        // Enforce placement restriction
        if (BuildTweaksRules.placementRestriction && placementAnchor != null && placementAnchorFace != null) {
            if (!PlacementGeometry.matchesRestriction(placementAnchor, placementAnchorFace, targetPos, BuildTweaksRules.placementRestrictionMode)) {
                return;
            }
        }

        // Enforce placement grid
        if (BuildTweaksRules.placementGrid && placementAnchor != null) {
            if (!PlacementGeometry.matchesGrid(placementAnchor, targetPos, BuildTweaksRules.placementGridSize)) {
                return;
            }
        }

        // Accurate placement protocol encoding
        Vec3 finalHitVec = hitVec;
        if (BuildTweaksRules.accurateBlockPlacement) {
            finalHitVec = PlacementGeometry.encodeAccurateHitVec(
                clickedPos,
                hitVec,
                desiredFacing,
                BuildTweaksRules.accuratePlacementReverse,
                BuildTweaksRules.accuratePlacementInto
            );
        }

        BlockHitResult finalHit = new BlockHitResult(finalHitVec, face, clickedPos, originalHit.isInside());

        handlingInternal = true;
        try {
            boolean sentFakeSneak = false;
            if (BuildTweaksRules.fakeSneakPlacement && !player.isShiftKeyDown()) {
                sendSneakInput(player, true);
                sentFakeSneak = true;
            }
            try {
                InteractionResult result = gameMode.useItemOn(player, hand, finalHit);
                if (result.consumesAction()) {
                    player.swing(hand, SwingAnimation.DEFAULT, false);
                    placedCountInHold++;
                    lastPlacedPos = targetPos;

                    // After-Clicker queue
                    if (BuildTweaksRules.afterClicker && BuildTweaksRules.afterClickerCount > 0) {
                        afterClickQueue.addLast(new AfterClickTask(
                            targetPos,
                            face,
                            Vec3.atCenterOf(targetPos),
                            hand,
                            BuildTweaksRules.afterClickerCount
                        ));
                    }

                    // Y-Mirror placement
                    if (BuildTweaksRules.yMirror) {
                        int mirroredY = 2 * BuildTweaksRules.yMirrorLevel - targetPos.getY();
                        if (mirroredY != targetPos.getY()) {
                            BlockPos mirrorPos = new BlockPos(targetPos.getX(), mirroredY, targetPos.getZ());
                            if (mirrorPos.distSqr(player.blockPosition()) <= 36.0
                                && level.getBlockState(mirrorPos).canBeReplaced()) {
                                BlockHitResult mirrorHit = new BlockHitResult(
                                    Vec3.atCenterOf(mirrorPos),
                                    face.getAxis() == Direction.Axis.Y ? face.getOpposite() : face,
                                    mirrorPos,
                                    false
                                );
                                gameMode.useItemOn(player, hand, mirrorHit);
                            }
                        }
                    }
                }
            } finally {
                if (sentFakeSneak) {
                    sendSneakInput(player, false);
                }
            }
        } finally {
            handlingInternal = false;
        }
    }

    @SubscribeEvent
    public static void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        MultiPlayerGameMode gameMode = mc.gameMode;
        if (player == null || level == null || gameMode == null) {
            resetHoldState();
            afterClickQueue.clear();
            return;
        }

        // Process queued After-Clicker actions (1 click per tick per queued block)
        if (!afterClickQueue.isEmpty()) {
            AfterClickTask task = afterClickQueue.pollFirst();
            if (task != null && task.remaining() > 0) {
                handlingInternal = true;
                try {
                    BlockHitResult hit = new BlockHitResult(task.hitVec(), task.face(), task.pos(), false);
                    gameMode.useItemOn(player, task.hand(), hit);
                    player.swing(task.hand(), SwingAnimation.DEFAULT, false);
                } finally {
                    handlingInternal = false;
                }
                if (task.remaining() > 1) {
                    afterClickQueue.addLast(new AfterClickTask(
                        task.pos(), task.face(), task.hitVec(), task.hand(), task.remaining() - 1
                    ));
                }
            }
        }

        boolean useDown = mc.options.keyUse.isDown();
        if (!useDown && wasUseDown) {
            resetHoldState();
        }
        wasUseDown = useDown;

        // Fast Block Placement while holding right-click
        if (useDown && BuildTweaksRules.fastBlockPlacement && mc.gui.screen() == null) {
            HitResult hit = mc.hitResult;
            if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos target = blockHit.getBlockPos().relative(blockHit.getDirection());
                if (!target.equals(lastPlacedPos) && level.getBlockState(target).canBeReplaced()) {
                    if (player.getMainHandItem().getItem() instanceof BlockItem) {
                        executeCustomPlace(mc, player, level, gameMode, InteractionHand.MAIN_HAND, blockHit, false);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(@NotNull ClientPlayerNetworkEvent.LoggingOut event) {
        resetHoldState();
        afterClickQueue.clear();
    }

    private static void resetHoldState() {
        placementAnchor = null;
        placementAnchorFace = null;
        lastPlacedPos = null;
        placedCountInHold = 0;
    }

    private static void sendSneakInput(LocalPlayer player, boolean sneaking) {
        Input cur = player.input.keyPresses;
        Input modified = new Input(
            cur.forward(),
            cur.backward(),
            cur.left(),
            cur.right(),
            cur.jump(),
            sneaking,
            cur.sprint()
        );
        player.connection.send(new ServerboundPlayerInputPacket(modified));
    }

    private static void pickBlockFromHotbar(LocalPlayer player, BlockState state) {
        ItemStack targetItem = new ItemStack(state.getBlock().asItem());
        if (targetItem.isEmpty()) return;
        for (int i = 0; i < 9; i++) {
            if (ItemStack.isSameItem(player.getInventory().getItem(i), targetItem)) {
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }

    private static BlockHitResult raycastBlock(LocalPlayer player, ClientLevel level, double reach) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(reach));
        return level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
    }
}
