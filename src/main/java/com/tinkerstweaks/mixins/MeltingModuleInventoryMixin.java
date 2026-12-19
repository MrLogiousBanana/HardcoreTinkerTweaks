package com.tinkerstweaks.mixins;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.recipe.melting.IMeltingRecipe;
import slimeknights.tconstruct.smeltery.block.entity.controller.FoundryBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.MelterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModule;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;

@Mixin(value = MeltingModuleInventory.class, remap = false)
public abstract class MeltingModuleInventoryMixin {

    @Shadow
    private MantleBlockEntity parent;

    @Shadow
    private IFluidHandler fluidHandler;

    @Shadow
    public abstract MeltingModule getModule(int slot);

    @Inject(method = "tryFillTank", at = @At("HEAD"), cancellable = true)
    private void onTryFillTank(int slot, IMeltingRecipe recipe, CallbackInfoReturnable<Boolean> cir) {
        try {
            FluidStack fluid = recipe.getOutput(this.getModule(slot));
            if (fluid != null && !fluid.isEmpty()) {
                if (isMoltenObsidian(fluid) && !(parent instanceof FoundryBlockEntity)) {
                    // Only allow melting into molten obsidian inside a Scorched Foundry
                    cir.setReturnValue(false);
                    return;
                }
                if (isMoltenSteel(fluid)) {
                    int temp = getCurrentTemperature();
                    // If temperature is below 1400C (e.g. Lava is 1000C), downgrade to Molten Iron
                    if (temp < 1400) {
                        FluidStack ironFluid = new FluidStack(TinkerFluids.moltenIron.get(), fluid.getAmount());
                        if (this.fluidHandler.fill(ironFluid.copy(), FluidAction.SIMULATE) == ironFluid.getAmount()) {
                            this.fluidHandler.fill(ironFluid, FluidAction.EXECUTE);
                            cir.setReturnValue(true);
                        } else {
                            cir.setReturnValue(false);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private boolean isMoltenObsidian(FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) return false;
        if (TinkerFluids.moltenObsidian != null && fluid.getFluid() == TinkerFluids.moltenObsidian.get()) {
            return true;
        }
        TagKey<Fluid> obsidianTag = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("tconstruct", "molten_obsidian"));
        return fluid.getFluid().builtInRegistryHolder().is(obsidianTag);
    }

    private boolean isMoltenSteel(FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) return false;
        if (TinkerFluids.moltenSteel != null && fluid.getFluid() == TinkerFluids.moltenSteel.get()) {
            return true;
        }
        TagKey<Fluid> steelTag = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "molten_steel"));
        return fluid.getFluid().builtInRegistryHolder().is(steelTag);
    }

    private int getCurrentTemperature() {
        if (parent instanceof HeatingStructureBlockEntity structure) {
            return structure.getFuelModule().getTemperature();
        } else if (parent instanceof MelterBlockEntity melter) {
            return melter.getFuelModule().getTemperature();
        }
        return 0;
    }
}
