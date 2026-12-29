package dev.anvilcraft.rg.buildtweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.anvilcraft.rg.api.client.gui.RGConfigScreen;
import dev.anvilcraft.rg.api.client.keybind.ChordKeybind;
import dev.anvilcraft.rg.api.client.keybind.KeyContext;
import dev.anvilcraft.rg.api.client.keybind.RGKeybindManager;
import dev.anvilcraft.rg.api.client.keybind.TriggerMode;
import dev.anvilcraft.rg.buildtweaks.BuildTweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/**
 * Client-side initializer for BuildTweaks: registers RollingGate config screen,
 * persisted break restriction lists, 3D overlays, and default chord hotkeys.
 */
public final class BuildTweaksClient {
    private BuildTweaksClient() {
    }

    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        RGConfigScreen.registerForMod(modContainer, BuildTweaks.MODID);
        BuildTweaksProfile.load();
        BuildTweaksOverlay.register();
        registerKeybinds();
    }

    private static void registerKeybinds() {
        RGKeybindManager km = RGKeybindManager.getInstance();

        // B + C — Open BuildTweaks config screen
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":open_config")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.open_config"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_C)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(() -> Minecraft.getInstance().gui.setScreen(RGConfigScreen.openNamespace(null, BuildTweaks.MODID)))
            .build());

        // B + V — Open AnvilLib Radial Wheel menu
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":open_wheel")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.open_wheel"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_V)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(BuildTweaksWheel::open)
            .build());

        // B + P — Toggle Flexible Block Placement
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":toggle_flexible")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.toggle_flexible"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_P)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(() -> BuildTweaksWheel.toggleBoolRule("flexible_block_placement"))
            .build());

        // B + K — Toggle Accurate Block Placement
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":toggle_accurate")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.toggle_accurate"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_K)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(() -> BuildTweaksWheel.toggleBoolRule("accurate_block_placement"))
            .build());

        // B + R — Cycle Placement Restriction Mode
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":cycle_restriction")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.cycle_restriction"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_R)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(BuildTweaksWheel::cyclePlacementMode)
            .build());

        // B + G — Toggle Placement Grid
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":toggle_grid")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.toggle_grid"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_G)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(() -> BuildTweaksWheel.toggleBoolRule("placement_grid"))
            .build());

        // B + X — Toggle Breaking Restriction
        km.register(ChordKeybind.builder(BuildTweaks.MODID + ":toggle_breaking_restriction")
            .namespace(BuildTweaks.MODID)
            .category("hotkeys")
            .displayName(Component.translatable("build_tweaks.keybind.toggle_breaking_restriction"))
            .defaultKeys(InputConstants.KEY_B, InputConstants.KEY_X)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .ordered(true)
            .cancelFurther(true)
            .onTrigger(() -> BuildTweaksWheel.toggleBoolRule("breaking_restriction"))
            .build());
    }
}
