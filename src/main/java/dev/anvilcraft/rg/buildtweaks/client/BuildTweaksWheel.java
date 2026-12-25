package dev.anvilcraft.rg.buildtweaks.client;

import dev.anvilcraft.lib.v2.wheel.api.WheelMenuBuilder;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuModel;
import dev.anvilcraft.lib.v2.wheel.api.WheelSelectionEffect;
import dev.anvilcraft.lib.v2.wheel.client.input.WheelScreenController;
import dev.anvilcraft.rg.api.RGRule;
import dev.anvilcraft.rg.api.client.hud.RGClientNotifier;
import dev.anvilcraft.rg.buildtweaks.BuildTweaksRules;
import dev.anvilcraft.rg.client.RollingGateClient;
import net.minecraft.network.chat.Component;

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
            .action("flexible", label("build_tweaks.wheel.flexible", BuildTweaksRules.flexibleBlockPlacement),
                ctx -> toggleBoolRule("flexibleBlockPlacement"))
            .action("accurate", label("build_tweaks.wheel.accurate", BuildTweaksRules.accurateBlockPlacement),
                ctx -> toggleBoolRule("accurateBlockPlacement"))
            .action("fast", label("build_tweaks.wheel.fast", BuildTweaksRules.fastBlockPlacement),
                ctx -> toggleBoolRule("fastBlockPlacement"))
            .action("restriction", label("build_tweaks.wheel.restriction", BuildTweaksRules.placementRestriction),
                ctx -> toggleBoolRule("placementRestriction"))
            .action("grid", label("build_tweaks.wheel.grid", BuildTweaksRules.placementGrid),
                ctx -> toggleBoolRule("placementGrid"))
            .action("angel", label("build_tweaks.wheel.angel", BuildTweaksRules.angelBlock),
                ctx -> toggleBoolRule("angelBlock"))
            .action("scaffold", label("build_tweaks.wheel.scaffold", BuildTweaksRules.scaffoldPlace),
                ctx -> toggleBoolRule("scaffoldPlace"))
            .action("cycle_mode", Component.translatable("build_tweaks.wheel.cycle_mode", BuildTweaksRules.placementRestrictionMode),
                ctx -> cyclePlacementMode())
            .build();
        CONTROLLER.openTap(menu);
    }

    private static Component label(String key, boolean enabled) {
        return Component.translatable(key).append(Component.literal(enabled ? " [ON]" : " [OFF]"));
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
        RGRule<?> rule = RollingGateClient.CLIENT_RULE_MANAGER.getRule("placementRestrictionMode");
        if (rule != null && rule.type() == String.class) {
            RollingGateClient.CLIENT_RULE_MANAGER.setRuleValue((RGRule<String>) rule, next);
            RGClientNotifier.notifyRule(rule, next);
        } else {
            BuildTweaksRules.placementRestrictionMode = next;
            RGClientNotifier.actionBar(Component.translatable("build_tweaks.wheel.cycle_mode", next));
        }
    }
}
