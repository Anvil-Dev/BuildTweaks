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
                label("build_tweaks.wheel.flexible", BuildTweaksRules.flexibleBlockPlacement),
                toggleRenderer(Items.PISTON, BuildTweaksRules.flexibleBlockPlacement),
                ctx -> toggleBoolRule("flexible_block_placement")
            )
            .action(
                "accurate",
                label("build_tweaks.wheel.accurate", BuildTweaksRules.accurateBlockPlacement),
                toggleRenderer(Items.COMPASS, BuildTweaksRules.accurateBlockPlacement),
                ctx -> toggleBoolRule("accurate_block_placement")
            )
            .action(
                "fast",
                label("build_tweaks.wheel.fast", BuildTweaksRules.fastBlockPlacement),
                toggleRenderer(Items.SUGAR, BuildTweaksRules.fastBlockPlacement),
                ctx -> toggleBoolRule("fast_block_placement")
            )
            .action(
                "restriction",
                label("build_tweaks.wheel.restriction", BuildTweaksRules.placementRestriction),
                toggleRenderer(Items.BARRIER, BuildTweaksRules.placementRestriction),
                ctx -> toggleBoolRule("placement_restriction")
            )
            .action(
                "grid",
                label("build_tweaks.wheel.grid", BuildTweaksRules.placementGrid),
                toggleRenderer(Items.IRON_BARS, BuildTweaksRules.placementGrid),
                ctx -> toggleBoolRule("placement_grid")
            )
            .action(
                "angel",
                label("build_tweaks.wheel.angel", BuildTweaksRules.angelBlock),
                toggleRenderer(Items.FEATHER, BuildTweaksRules.angelBlock),
                ctx -> toggleBoolRule("angel_block")
            )
            .action(
                "scaffold",
                label("build_tweaks.wheel.scaffold", BuildTweaksRules.scaffoldPlace),
                toggleRenderer(Items.SCAFFOLDING, BuildTweaksRules.scaffoldPlace),
                ctx -> toggleBoolRule("scaffold_place")
            )
            .action(
                "cycle_mode",
                Component.translatable("build_tweaks.wheel.cycle_mode", BuildTweaksRules.placementRestrictionMode),
                modeRenderer(Items.REPEATER, BuildTweaksRules.placementRestrictionMode),
                ctx -> cyclePlacementMode()
            )
            .build();
        CONTROLLER.openTap(menu);
    }

    private static WheelEntryRenderer toggleRenderer(ItemLike item, boolean enabled) {
        ItemStack stack = new ItemStack(item);
        String badge = enabled ? "ON" : "OFF";
        int color = enabled ? 0xFF4ADE80 : 0xFFF87171;
        return (graphics, pose, width, height) -> {
            graphics.item(stack, -8, -10);
            Font font = Minecraft.getInstance().font;
            graphics.text(font, badge, -font.width(badge) / 2, 7, color, true);
        };
    }

    private static WheelEntryRenderer modeRenderer(ItemLike item, String mode) {
        ItemStack stack = new ItemStack(item);
        return (graphics, pose, width, height) -> {
            graphics.item(stack, -8, -10);
            Font font = Minecraft.getInstance().font;
            graphics.text(font, mode, -font.width(mode) / 2, 7, 0xFF38BDF8, true);
        };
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
