package dev.anvilcraft.rg.buildtweaks;

import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.client.RGClientRules;

@RGClientRules(BuildTweaks.MODID)
public class BuildTweaksRules {
    public static final String CAT_PLACEMENT = "placement";
    public static final String CAT_BREAKING = "breaking";
    public static final String CAT_OVERLAY = "overlay";

    // ==================== Block Placement Tweaks ====================

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean flexibleBlockPlacement = false;

    @Rule(
        categories = {BuildTweaks.MODID, CAT_PLACEMENT},
        allowed = {"OFFSET", "ROTATION", "BOTH"}
    )
    public static String flexiblePlacementMode = "BOTH";

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean accurateBlockPlacement = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean accuratePlacementReverse = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean accuratePlacementInto = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean fastBlockPlacement = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean placementRestriction = false;

    @Rule(
        categories = {BuildTweaks.MODID, CAT_PLACEMENT},
        allowed = {"FACE", "COLUMN", "LINE", "PLANE", "LAYER", "DIAG"}
    )
    public static String placementRestrictionMode = "FACE";

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean placementGrid = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT}, min = "2", max = "64")
    public static int placementGridSize = 2;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean placementLimit = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT}, min = "1", max = "64")
    public static int placementLimitCount = 1;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean angelBlock = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT}, min = "2", max = "8")
    public static int angelBlockDistance = 4;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean scaffoldPlace = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean afterClicker = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT}, min = "1", max = "16")
    public static int afterClickerCount = 1;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean fakeSneakPlacement = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean pickBeforePlace = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT})
    public static boolean yMirror = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_PLACEMENT}, min = "-64", max = "320")
    public static int yMirrorLevel = 64;

    // ==================== Block Breaking Tweaks ====================

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean breakingRestriction = false;

    @Rule(
        categories = {BuildTweaks.MODID, CAT_BREAKING},
        allowed = {"FACE", "COLUMN", "LINE", "PLANE", "LAYER"}
    )
    public static String breakingRestrictionMode = "FACE";

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean breakingGrid = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING}, min = "2", max = "64")
    public static int breakingGridSize = 2;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean blockTypeBreakRestriction = false;

    @Rule(
        categories = {BuildTweaks.MODID, CAT_BREAKING},
        allowed = {"BLACKLIST", "WHITELIST"}
    )
    public static String blockTypeBreakListMode = "BLACKLIST";

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean breakReplace = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean hangableEntityBypass = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean blockReachOverride = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING}, min = "1.0", max = "64.0")
    public static double blockReachDistance = 5.0;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING})
    public static boolean entityReachOverride = false;

    @Rule(categories = {BuildTweaks.MODID, CAT_BREAKING}, min = "1.0", max = "64.0")
    public static double entityReachDistance = 3.0;

    // ==================== Overlays ====================

    @Rule(categories = {BuildTweaks.MODID, CAT_OVERLAY})
    public static boolean showFlexibleOverlay = true;

    @Rule(categories = {BuildTweaks.MODID, CAT_OVERLAY})
    public static boolean showRestrictionOverlay = true;

    @Rule(categories = {BuildTweaks.MODID, CAT_OVERLAY})
    public static String overlayColor = "#CC4FA8FF";

    @Rule(categories = {BuildTweaks.MODID, CAT_OVERLAY})
    public static String highlightColor = "#CC4ADE80";
}
