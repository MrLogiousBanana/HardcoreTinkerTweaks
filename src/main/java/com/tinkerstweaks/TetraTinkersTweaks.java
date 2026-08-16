package com.tinkerstweaks;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(TetraTinkersTweaks.MOD_ID)
public class TetraTinkersTweaks {
    public static final String MOD_ID = "tinkerstweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TetraTinkersTweaks() {
        IEventBus modEventBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();

        com.tinkerstweaks.registry.RegistryHandler.registerTiers();
        com.tinkerstweaks.registry.RegistryHandler.init(modEventBus);

        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Tetra & Tinkers Tweaks Setup Started");
        if (net.minecraftforge.fml.ModList.get().isLoaded("tetra")) {
            event.enqueueWork(com.tinkerstweaks.compat.TetraMaterialSyncHandler::init);
        }
    }
}
