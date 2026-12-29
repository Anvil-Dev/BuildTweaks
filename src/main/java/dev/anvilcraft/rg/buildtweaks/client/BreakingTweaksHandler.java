package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.rg.buildtweaks.BuildTweaks;
import dev.anvilcraft.rg.buildtweaks.BuildTweaksRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Pure-NeoForge handler for all Tweakeroo-equivalent block breaking tweaks:
 * Breaking Restriction, Breaking Grid, Block Type Break Restriction,
 * Break Replace, and SP/Creative Block & Entity Reach Overrides.
 */
@EventBusSubscriber(modid = BuildTweaks.MODID, value = Dist.CLIENT)
public final class BreakingTweaksHandler {
    private static @Nullable BlockPos breakingAnchor;
    private static @Nullable Direction breakingAnchorFace;
    private static boolean wasAttackDown = false;
    private static boolean blockReachModified = false;
    private static boolean entityReachModified = false;

    private static final Queue<BlockPos> pendingBreakReplace = new ConcurrentLinkedQueue<>();

    private BreakingTweaksHandler() {
    }

    public static @Nullable BlockPos getBreakingAnchor() {
        return breakingAnchor;
    }

    public static @Nullable Direction getBreakingAnchorFace() {
        return breakingAnchorFace;
    }

    @SubscribeEvent
    public static void onAttackTriggered(@NotNull InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos pos = blockHit.getBlockPos();
        Direction face = blockHit.getDirection();

        // 1. Block Type Break Restriction (blacklist/whitelist)
        if (BuildTweaksRules.blockTypeBreakRestriction) {
            BlockState state = level.getBlockState(pos);
            String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            if (!BuildTweaksProfile.isBlockAllowedToBreak(blockId, BuildTweaksRules.blockTypeBreakListMode)) {
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
        }

        if (breakingAnchor == null) {
            breakingAnchor = pos;
            breakingAnchorFace = face;
        }

        // 2. Breaking Restriction (FACE, COLUMN, LINE, PLANE, LAYER)
        if (BuildTweaksRules.breakingRestriction && breakingAnchor != null && breakingAnchorFace != null) {
            if (!PlacementGeometry.matchesRestriction(breakingAnchor, breakingAnchorFace, pos, BuildTweaksRules.breakingRestrictionMode)) {
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
        }

        // 3. Breaking Grid
        if (BuildTweaksRules.breakingGrid && breakingAnchor != null) {
            if (!PlacementGeometry.matchesGrid(breakingAnchor, pos, BuildTweaksRules.breakingGridSize)) {
                event.setCanceled(true);
                event.setSwingHand(false);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBroken(@NotNull BreakBlockEvent event) {
        if (!BuildTweaksRules.breakReplace) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && event.getPlayer() != null
            && event.getPlayer().getUUID().equals(mc.player.getUUID())) {
            pendingBreakReplace.add(event.getPos().immutable());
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
            pendingBreakReplace.clear();
            return;
        }

        boolean attackDown = mc.options.keyAttack.isDown();
        if (!attackDown && wasAttackDown) {
            resetHoldState();
        }
        wasAttackDown = attackDown;

        // Break Replace: place offhand or first hotbar block into the vacated position
        BlockPos pos;
        while ((pos = pendingBreakReplace.poll()) != null) {
            if (level.getBlockState(pos).canBeReplaced()) {
                InteractionHand hand = resolveReplacementHand(player);
                if (hand != null) {
                    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                    gameMode.useItemOn(player, hand, hit);
                    player.swing(hand, SwingAnimation.DEFAULT, false);
                }
            }
        }

        // Singleplayer / Creative Reach Overrides via vanilla Attributes
        syncReachAttributes(mc, player);
    }

    private static @Nullable InteractionHand resolveReplacementHand(LocalPlayer player) {
        if (player.getOffhandItem().getItem() instanceof BlockItem) {
            return InteractionHand.OFF_HAND;
        }
        if (player.getMainHandItem().getItem() instanceof BlockItem) {
            return InteractionHand.MAIN_HAND;
        }
        return null;
    }

    private static void syncReachAttributes(Minecraft mc, LocalPlayer player) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) return;

        boolean blockOverride = BuildTweaksRules.blockReachOverride;
        double blockDist = BuildTweaksRules.blockReachDistance;
        boolean entityOverride = BuildTweaksRules.entityReachOverride;
        double entityDist = BuildTweaksRules.entityReachDistance;

        if (!blockOverride && !blockReachModified && !entityOverride && !entityReachModified) {
            return;
        }

        boolean restoreBlock = !blockOverride && blockReachModified;
        boolean restoreEntity = !entityOverride && entityReachModified;
        blockReachModified = blockOverride;
        entityReachModified = entityOverride;
        UUID playerId = player.getUUID();

        server.execute(() -> {
            ServerPlayer serverPlayer = server.getPlayerList().getPlayer(playerId);
            if (serverPlayer == null) return;

            AttributeInstance blockReach = serverPlayer.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
            if (blockReach != null) {
                if (blockOverride) {
                    if (blockReach.getBaseValue() != blockDist) {
                        blockReach.setBaseValue(blockDist);
                    }
                } else if (restoreBlock) {
                    blockReach.setBaseValue(Attributes.BLOCK_INTERACTION_RANGE.value().getDefaultValue());
                }
            }

            AttributeInstance entityReach = serverPlayer.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
            if (entityReach != null) {
                if (entityOverride) {
                    if (entityReach.getBaseValue() != entityDist) {
                        entityReach.setBaseValue(entityDist);
                    }
                } else if (restoreEntity) {
                    entityReach.setBaseValue(Attributes.ENTITY_INTERACTION_RANGE.value().getDefaultValue());
                }
            }
        });
    }

    @SubscribeEvent
    public static void onLogout(@NotNull ClientPlayerNetworkEvent.LoggingOut event) {
        resetHoldState();
        pendingBreakReplace.clear();
        blockReachModified = false;
        entityReachModified = false;
    }

    private static void resetHoldState() {
        breakingAnchor = null;
        breakingAnchorFace = null;
    }
}
