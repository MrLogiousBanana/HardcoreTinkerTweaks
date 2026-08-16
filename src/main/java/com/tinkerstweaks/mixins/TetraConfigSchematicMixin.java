package com.tinkerstweaks.mixins;

import com.tinkerstweaks.compat.TetraMaterialSyncHandler;
import com.tinkerstweaks.registry.RegistryHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.module.schematic.ConfigSchematic;
import se.mickelus.tetra.module.schematic.OutcomeDefinition;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.SchematicDefinition;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Mixin(value = ConfigSchematic.class, remap = false)
public abstract class TetraConfigSchematicMixin {

    @Shadow
    private SchematicDefinition definition;

    private boolean isHammerSchematic() {
        if (this.definition == null) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        String locKey = this.definition.localizationKey != null ? this.definition.localizationKey.toLowerCase() : "";
        return key.contains("hammer") || locKey.contains("hammer");
    }

    private boolean isHandleSchematic() {
        if (this.definition == null) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (key.contains("handle") || key.contains("hilt")) return true;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && (s.contains("handle") || s.contains("hilt"))) return true;
            }
        }
        return false;
    }

    private boolean isHeadSchematic() {
        return !isHandleSchematic() && !isHammerSchematic();
    }

    @Inject(method = "getOutcomeFromMaterial", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_matchAssemblyPart(ItemStack stack, int slotIndex, CallbackInfoReturnable<Optional<OutcomeDefinition>> cir) {
        if (stack.isEmpty() || this.definition == null || this.definition.outcomes == null) {
            return;
        }

        // 1. Restriction: No metals for basic handles
        if (isHandleSchematic()) {
            if (stack.getItem() instanceof IMaterialItem) {
                cir.setReturnValue(Optional.empty());
                return;
            }
            String itemName = stack.getItem().getDescriptionId().toLowerCase();
            if (itemName.contains("ingot") || itemName.contains("nugget") || itemName.contains("metal")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 2. Restriction: No ordinary stones for tool heads (except flint and except hammer)
        if (isHeadSchematic()) {
            String itemName = stack.getItem().getDescriptionId().toLowerCase();
            if (itemName.contains("cobblestone") || itemName.contains("granite") || itemName.contains("diorite") ||
                itemName.contains("andesite") || itemName.contains("blackstone") || itemName.contains("stone_bricks")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 3. Match Assembly Part (MaterialItem) for supported metals
        if (stack.getItem() instanceof IMaterialItem matItem) {
            MaterialId matId = matItem.getMaterial(stack).getId();
            if (matId != null && !matId.equals(IMaterial.UNKNOWN_ID)) {
                String path = matId.getPath().toLowerCase();

                Optional<OutcomeDefinition> match = Arrays.stream(this.definition.outcomes)
                        .filter(outcome -> outcome.materialSlot == slotIndex)
                        .filter(outcome -> outcome.moduleVariant != null &&
                                (outcome.moduleVariant.endsWith("/" + path) ||
                                 outcome.moduleVariant.contains("/" + path + "/") ||
                                 outcome.moduleVariant.equalsIgnoreCase(path)))
                        .findFirst();

                if (match.isPresent()) {
                    cir.setReturnValue(match);
                }
            }
        }
    }

    @Inject(method = "getPreviews", at = @At("RETURN"), cancellable = true)
    private void tinkerstweaks_filterPreviews(ItemStack target, String slot, CallbackInfoReturnable<OutcomePreview[]> cir) {
        OutcomePreview[] previews = cir.getReturnValue();
        if (previews == null || previews.length == 0) return;

        boolean handle = isHandleSchematic();
        boolean head = isHeadSchematic();

        List<OutcomePreview> filtered = new ArrayList<>();
        for (OutcomePreview preview : previews) {
            if (preview == null) continue;

            String cat = preview.category != null ? preview.category.toLowerCase() : "";
            String matKey = preview.variantKey != null ? preview.variantKey : "";
            if (matKey.contains("/")) {
                matKey = matKey.substring(matKey.lastIndexOf('/') + 1);
            }
            matKey = matKey.toLowerCase();

            // 1. Restriction: Disallow metals for basic handles
            if (handle && "metal".equals(cat)) {
                continue;
            }

            // 2. Restriction: Disallow non-flint stones for tool heads (hammers are exempted)
            if (head && "stone".equals(cat)) {
                if (!matKey.contains("flint")) {
                    continue;
                }
            }

            // 3. For supported metals -> ensure preview displays Assembly Part!
            if ("metal".equals(cat)) {
                if (!TetraMaterialSyncHandler.isMetalSupported(matKey)) {
                    continue;
                }

                if (preview.materials != null && preview.materials.length > 0 && RegistryHandler.ASSEMBLY_PART.get() instanceof IMaterialItem partItem) {
                    MaterialVariantId varId = MaterialVariantId.tryParse("tconstruct:" + matKey);
                    ItemStack assemblyPart = partItem.withMaterial(varId);
                    if (assemblyPart.isEmpty() || partItem.getMaterial(assemblyPart).getId().equals(IMaterial.UNKNOWN_ID)) {
                        varId = MaterialVariantId.tryParse("tinkerstweaks:" + matKey);
                        assemblyPart = partItem.withMaterial(varId);
                    }
                    if (assemblyPart.isEmpty() || partItem.getMaterial(assemblyPart).getId().equals(IMaterial.UNKNOWN_ID)) {
                        varId = MaterialVariantId.tryParse("tinkers_reforged:" + matKey);
                        assemblyPart = partItem.withMaterial(varId);
                    }
                    if (!assemblyPart.isEmpty() && !partItem.getMaterial(assemblyPart).getId().equals(IMaterial.UNKNOWN_ID)) {
                        ItemStack[] newMats = Arrays.copyOf(preview.materials, preview.materials.length);
                        newMats[0] = assemblyPart;
                        preview.materials = newMats;
                    }
                }
            }
            filtered.add(preview);
        }
        cir.setReturnValue(filtered.toArray(new OutcomePreview[0]));
    }
}
