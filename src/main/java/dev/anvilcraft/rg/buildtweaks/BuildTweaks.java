package dev.anvilcraft.rg.buildtweaks;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.lang.reflect.Method;

@Mod(BuildTweaks.MODID)
public class BuildTweaks {
    public static final String MODID = "build_tweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BuildTweaks(IEventBus modEventBus, ModContainer modContainer) throws Exception {
        if (!FMLEnvironment.getDist().isClient()) return;
        Class<?> client = BuildTweaks.class.getClassLoader().loadClass("dev.anvilcraft.rg.buildtweaks.client.BuildTweaksClient");
        Method init = client.getMethod("init", IEventBus.class, ModContainer.class);
        init.invoke(null, modEventBus, modContainer);
    }

    public static @NotNull Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
