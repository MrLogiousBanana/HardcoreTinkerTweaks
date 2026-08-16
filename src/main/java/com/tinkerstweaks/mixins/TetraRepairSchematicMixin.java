package com.tinkerstweaks.mixins;

import com.tinkerstweaks.registry.RegistryHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.schematic.RepairDefinition;
import se.mickelus.tetra.module.schematic.RepairSchematic;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.MaterialItem;

import java.util.Collection;

@Mixin(value = RepairSchematic.class, remap = false)
public class TetraRepairSchematicMixin {

    @Inject(method = "acceptsMaterial", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_acceptAssemblyPartRepair(ItemStack target, String slot, int index, ItemStack materialStack, CallbackInfoReturnable<Boolean> cir) {
        if (materialStack.isEmpty() || target.isEmpty()) {
            return;
        }

        // If the repair item is an Assembly Part or Repair Kit
        if (materialStack.getItem() instanceof IMaterialItem matItem) {
            MaterialId matId = matItem.getMaterial(materialStack).getId();
            if (matId != null && !matId.equals(slimeknights.tconstruct.library.materials.definition.IMaterial.UNKNOWN_ID)) {
                String path = matId.getPath().toLowerCase();

                boolean accepts = CastOptional.cast(target.getItem(), IModularItem.class)
                        .map(item -> item.getRepairDefinitions(target))
                        .map(defs -> defs.stream().anyMatch(def -> {
                            if (def.moduleVariant != null &&
                                    (def.moduleVariant.endsWith("/" + path) ||
                                     def.moduleVariant.contains("/" + path + "/") ||
                                     def.moduleVariant.equalsIgnoreCase(path))) {
                                return true;
                            }
                            return false;
                        }))
                        .orElse(false);

                if (accepts) {
                    cir.setReturnValue(true);
                }
            }
        }
    }
}
