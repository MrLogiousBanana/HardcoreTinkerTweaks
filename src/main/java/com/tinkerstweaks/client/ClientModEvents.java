package com.tinkerstweaks.client;

import com.tinkerstweaks.TetraTinkersTweaks;
import com.tinkerstweaks.compat.TetraMaterialSyncHandler;
import com.tinkerstweaks.registry.RegistryHandler;
import net.minecraft.network.chat.TextColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.client.materials.MaterialTooltipCache;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

@Mod.EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0 && stack.getItem() instanceof IMaterialItem matItem) {
                MaterialVariantId matId = matItem.getMaterial(stack);
                if (matId != null && matId.getId() != null) {
                    // 1. First priority: check if Tinkers' Construct has a color for this material
                    try {
                        TextColor textColor = MaterialTooltipCache.getColor(matId);
                        if (textColor != null && textColor.getValue() != 0 && textColor.getValue() != 0xFFFFFF) {
                            return 0xFF000000 | (textColor.getValue() & 0x00FFFFFF);
                        }
                    } catch (Exception ignored) {}

                    // 2. Second priority: check Tetra's MaterialData tint
                    int tetraColor = TetraMaterialSyncHandler.getMaterialColor(matId.getId().getPath());
                    if (tetraColor != 0 && tetraColor != 0xFFFFFFFF) {
                        return 0xFF000000 | (tetraColor & 0x00FFFFFF);
                    }
                }
            }
            return 0xFFFFFFFF;
        }, RegistryHandler.ASSEMBLY_PART.get());
    }
}
