package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.rg.api.client.RGClientProfileStore;
import dev.anvilcraft.rg.buildtweaks.BuildTweaks;

import java.util.ArrayList;
import java.util.List;

/**
 * Persisted block-type lists for {@code blockTypeBreakRestriction} stored under
 * {@code config/rolling_gate/build_tweaks/lists.json}.
 */
public final class BuildTweaksProfile {
    private static final String PROFILE_NAME = "lists";
    private static Data data = new Data();

    public static class Data {
        public List<String> breakRestrictionBlocks = new ArrayList<>(List.of("minecraft:spawner", "minecraft:budding_amethyst"));
    }

    private BuildTweaksProfile() {
    }

    public static void load() {
        data = RGClientProfileStore.load(BuildTweaks.MODID, PROFILE_NAME, Data.class, Data::new);
        if (data.breakRestrictionBlocks == null) {
            data.breakRestrictionBlocks = new ArrayList<>();
        }
        save();
    }

    public static void save() {
        RGClientProfileStore.save(BuildTweaks.MODID, PROFILE_NAME, data);
    }

    public static List<String> getBreakRestrictionBlocks() {
        return data.breakRestrictionBlocks;
    }

    public static boolean isBlockAllowedToBreak(String blockId, String listMode) {
        boolean listed = data.breakRestrictionBlocks.contains(blockId);
        if ("WHITELIST".equalsIgnoreCase(listMode)) {
            return listed;
        }
        return !listed;
    }
}
