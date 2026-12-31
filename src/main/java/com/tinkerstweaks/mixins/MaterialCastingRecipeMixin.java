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
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.recipe.casting.material.AbstractMaterialCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialFluidRecipe;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

@Mixin(value = MaterialCastingRecipe.class, remap = false)
public abstract class MaterialCastingRecipeMixin extends AbstractMaterialCastingRecipe {

    @Shadow
    protected IMaterialItem result;

    public MaterialCastingRecipeMixin() {
        super(null, null, null, null, 0, false, false, null);
    }

    @Inject(method = "matches(Lslimeknights/tconstruct/library/recipe/casting/ICastingContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
    private void onCastingMatches(ICastingContainer inv, Level level, CallbackInfoReturnable<Boolean> cir) {
        if (this.result != null) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(this.result.asItem());
            if (itemId != null) {
                String partName = itemId.getPath();
                MaterialFluidRecipe fluidRecipe = this.getFluidRecipe(inv);
                if (fluidRecipe != null) {
                    MaterialVariant outputMat = fluidRecipe.getOutput();
                    if (outputMat != null && outputMat.getId() != null) {
                        String matPath = outputMat.getId().getPath().toLowerCase();

                        // 0. Banned materials cannot be cast into any part
                        if (MaterialConstants.BANNED_MATERIALS.contains(matPath)) {
                            cir.setReturnValue(false);
                            return;
                        }

                        // 1. Basic tool_handle (1-ingot handle) is restricted to organics (disallowed for metals)
                        //    tough_handle (3-ingot handle) IS PERMITTED for metals!
                        if (partName.equals("tool_handle")) {
                            if (!MaterialConstants.isAllowedOrganicHandle(matPath)) {
                                cir.setReturnValue(false);
                                return;
                            }
                        }

                        // 2. tool_binding and tough_binding are strictly flexible-only (disallowed for metals)
                        if (partName.equals("tool_binding") || partName.equals("tough_binding")) {
                            if (!MaterialConstants.isAllowedBinding(matPath)) {
                                cir.setReturnValue(false);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}
