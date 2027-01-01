package com.tinkerstweaks;

import com.mojang.logging.LogUtils;
import com.tinkerstweaks.registry.RegistryHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(TetraTinkersTweaks.MOD_ID)
public class TetraTinkersTweaks {
    public static final String MOD_ID = "tinkerstweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TetraTinkersTweaks(IEventBus modEventBus) {
        RegistryHandler.registerTiers();
        RegistryHandler.init(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Hardcore Tinker Tweaks (1.21.1 NeoForge) Setup Started");
    }
}
