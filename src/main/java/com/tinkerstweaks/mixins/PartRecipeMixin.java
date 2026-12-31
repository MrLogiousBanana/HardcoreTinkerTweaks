package com.tinkerstweaks.mixins;

import com.tinkerstweaks.MaterialConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.recipe.material.IMaterialValue;
import slimeknights.tconstruct.library.recipe.partbuilder.IPartBuilderContainer;
import slimeknights.tconstruct.library.recipe.partbuilder.PartRecipe;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import java.util.Set;

@Mixin(value = PartRecipe.class, remap = false)
public class PartRecipeMixin {

    @Shadow
    protected Pattern pattern;

    @Shadow
    protected IMaterialItem output;

    private static final Set<String> DISALLOWED_FLINT_PARTS = Set.of(
        "adze_head",
        "small_blade",
        "broad_blade",
        "broad_axe_head",
        "hammer_head",
        "large_plate",
        "tool_handle",
        "tough_handle",
        "tool_binding",
        "tough_binding"
    );

    private boolean isDisallowedRecipe(IPartBuilderContainer inv) {
        if (this.output != null) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(this.output.asItem());
            if (itemId != null) {
                String partName = itemId.getPath();
                IMaterialValue matValue = inv.getMaterial();
                if (matValue != null) {
                    MaterialVariant mat = matValue.getMaterial();
                    if (mat != null && mat.getId() != null) {
                        String matIdStr = mat.getId().toString().toLowerCase();
                        String matPath = mat.getId().getPath().toLowerCase();

                        // 0. Banned materials cannot be crafted into any part
                        if (MaterialConstants.BANNED_MATERIALS.contains(matPath)) {
                            return true;
                        }

                        // 1. Rock restrictions: No stone parts in Part Builder at all (except flint)
                        if (matIdStr.contains("rock") || matPath.contains("rock") || matPath.contains("stone")) {
                            if (!matPath.contains("flint") && !matIdStr.contains("flint")) {
                                return true;
                            }
                        }

                        // 2. Flint restrictions
                        if (matIdStr.contains("flint") || matPath.contains("flint")) {
                            if (DISALLOWED_FLINT_PARTS.contains(partName)) {
                                return true;
                            }
                        }

                        // 3. Handles in Part Builder: strictly organic only (metal tough_handle is Smeltery-cast only)
                        if (partName.equals("tool_handle") || partName.equals("tough_handle")) {
                            if (!MaterialConstants.isAllowedOrganicHandle(matPath)) {
                                return true;
                            }
                        }

                        // 4. Bindings in Part Builder: strictly soft/flexible materials only
                        if (partName.equals("tool_binding") || partName.equals("tough_binding")) {
                            if (!MaterialConstants.isAllowedBinding(matPath)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    @Inject(method = "partialMatch", at = @At("HEAD"), cancellable = true)
    private void onPartialMatch(IPartBuilderContainer inv, CallbackInfoReturnable<Boolean> cir) {
        if (isDisallowedRecipe(inv)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "matches(Lslimeknights/tconstruct/library/recipe/partbuilder/IPartBuilderContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
    private void onMatches(IPartBuilderContainer inv, Level level, CallbackInfoReturnable<Boolean> cir) {
        if (isDisallowedRecipe(inv)) {
            cir.setReturnValue(false);
        }
    }
}
