package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.lib.v2.wheel.api.WheelEntryRenderer;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuBuilder;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuModel;
import dev.anvilcraft.lib.v2.wheel.api.WheelSelectionEffect;
import dev.anvilcraft.lib.v2.wheel.client.input.WheelScreenController;
import dev.anvilcraft.rg.api.RGRule;
import dev.anvilcraft.rg.api.client.hud.RGClientNotifier;
import dev.anvilcraft.rg.buildtweaks.BuildTweaksRules;
import dev.anvilcraft.rg.client.RollingGateClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * Radial wheel menu powered by AnvilLib's {@link WheelMenuBuilder} for rapid
 * toggling of placement tweaks and switching restriction modes.
 */
public final class BuildTweaksWheel {
    private static final WheelScreenController CONTROLLER = new WheelScreenController();

    private BuildTweaksWheel() {
    }

    public static void open() {
        WheelMenuModel menu = WheelMenuBuilder.create()
            .slotsPerPage(8)
            .selectionEffect(WheelSelectionEffect.ANNULAR_SECTOR)
            .withoutFocus()
            .action(
                "flexible",
                Component.translatable("build_tweaks.wheel.flexible"),
                toggleRenderer(Items.PISTON, BuildTweaksRules.flexibleBlockPlacement),
                ctx -> toggleBoolRule("flexible_block_placement")
            )
            .action(
                "accurate",
                Component.translatable("build_tweaks.wheel.accurate"),
                toggleRenderer(Items.COMPASS, BuildTweaksRules.accurateBlockPlacement),
                ctx -> toggleBoolRule("accurate_block_placement")
            )
            .action(
                "fast",
                Component.translatable("build_tweaks.wheel.fast"),
                toggleRenderer(Items.SUGAR, BuildTweaksRules.fastBlockPlacement),
                ctx -> toggleBoolRule("fast_block_placement")
            )
            .action(
                "restriction",
                Component.translatable("build_tweaks.wheel.restriction"),
                toggleRenderer(Items.BARRIER, BuildTweaksRules.placementRestriction),
                ctx -> toggleBoolRule("placement_restriction")
            )
            .action(
                "grid",
                Component.translatable("build_tweaks.wheel.grid"),
                toggleRenderer(Items.IRON_BARS, BuildTweaksRules.placementGrid),
                ctx -> toggleBoolRule("placement_grid")
            )
            .action(
                "angel",
                Component.translatable("build_tweaks.wheel.angel"),
                toggleRenderer(Items.FEATHER, BuildTweaksRules.angelBlock),
                ctx -> toggleBoolRule("angel_block")
            )
            .action(
                "scaffold",
                Component.translatable("build_tweaks.wheel.scaffold"),
                toggleRenderer(Items.SCAFFOLDING, BuildTweaksRules.scaffoldPlace),
                ctx -> toggleBoolRule("scaffold_place")
            )
            .action(
                "cycle_mode",
                Component.translatable("build_tweaks.wheel.cycle_mode", localizedMode(BuildTweaksRules.placementRestrictionMode)),
                modeRenderer(Items.REPEATER, BuildTweaksRules.placementRestrictionMode),
                ctx -> cyclePlacementMode()
            )
            .build();
        CONTROLLER.openTap(menu);
    }

    private static Component localizedMode(String mode) {
        String key = "build_tweaks.enum.placement_restriction_mode." + mode.toLowerCase(java.util.Locale.ROOT);
        return Component.translatableWithFallback(key, mode);
    }

    private static WheelEntryRenderer toggleRenderer(ItemLike item, boolean enabled) {
        ItemStack stack = new ItemStack(item);
        String badge = Component.translatableWithFallback(
            enabled ? "rolling_gate.gui.state.on" : "rolling_gate.gui.state.off",
            enabled ? "ON" : "OFF"
        ).getString();
        int color = enabled ? 0xFF4ADE80 : 0xFFFF6B6B;
        return (graphics, pose, width, height) -> {
            graphics.item(stack, -8, -10);
            Font font = Minecraft.getInstance().font;
            graphics.text(font, badge, -font.width(badge) / 2, 7, color, true);
        };
    }

    private static WheelEntryRenderer modeRenderer(ItemLike item, String mode) {
        ItemStack stack = new ItemStack(item);
        String badge = localizedMode(mode).getString();
        return (graphics, pose, width, height) -> {
            graphics.item(stack, -8, -10);
            Font font = Minecraft.getInstance().font;
            graphics.text(font, badge, -font.width(badge) / 2, 7, 0xFF38BDF8, true);
        };
    }

    @SuppressWarnings("unchecked")
    static void toggleBoolRule(String ruleName) {
        RGRule<?> rule = RollingGateClient.CLIENT_RULE_MANAGER.getRule(ruleName);
        if (rule != null && rule.type() == Boolean.class) {
            boolean next = !Boolean.TRUE.equals(rule.getValue());
            RollingGateClient.CLIENT_RULE_MANAGER.setRuleValue((RGRule<Boolean>) rule, next);
            RGClientNotifier.notifyRule(rule, next);
        }
    }

    @SuppressWarnings("unchecked")
    static void cyclePlacementMode() {
        String[] modes = {"FACE", "COLUMN", "LINE", "PLANE", "LAYER", "DIAG"};
        String current = BuildTweaksRules.placementRestrictionMode;
        int idx = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(current)) {
                idx = (i + 1) % modes.length;
                break;
            }
        }
        String next = modes[idx];
        RGRule<?> rule = RollingGateClient.CLIENT_RULE_MANAGER.getRule("placement_restriction_mode");
        if (rule != null && rule.type() == String.class) {
            RollingGateClient.CLIENT_RULE_MANAGER.setRuleValue((RGRule<String>) rule, next);
            RGClientNotifier.notifyRule(rule, next);
        } else {
            BuildTweaksRules.placementRestrictionMode = next;
            RGClientNotifier.actionBar(Component.translatable("build_tweaks.wheel.cycle_mode", next));
        }
    }
}
