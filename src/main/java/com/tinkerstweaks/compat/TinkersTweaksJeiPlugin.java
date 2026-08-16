package com.tinkerstweaks.compat;

import com.tinkerstweaks.TetraTinkersTweaks;
import com.tinkerstweaks.registry.RegistryHandler;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

@JeiPlugin
public class TinkersTweaksJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(TetraTinkersTweaks.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, RegistryHandler.ASSEMBLY_PART.get(), (stack, context) -> {
            if (stack.getItem() instanceof IMaterialItem matItem) {
                MaterialVariantId mat = matItem.getMaterial(stack);
                if (mat == null || mat.getId().equals(IMaterial.UNKNOWN_ID)) {
                    return "";
                }
                return mat.getId().toString();
            }
            return "";
        });
    }
}
