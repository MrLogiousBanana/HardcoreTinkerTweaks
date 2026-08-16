package com.tinkerstweaks.mixins;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ToolAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.items.modular.ItemModularHandheld;
import se.mickelus.tetra.items.modular.ModularItem;

@Mixin(value = ItemModularHandheld.class, remap = false)
public abstract class ItemModularHandheldMixin extends ModularItem {

    public ItemModularHandheldMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "getHarvestTier", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_getHarvestTier(ItemStack stack, ToolAction toolAction, CallbackInfoReturnable<Integer> cir) {
        if (!this.isBroken(stack)) {
            int level = this.getToolLevel(stack, toolAction);
            if (level >= 0) {
                cir.setReturnValue(level);
            }
        }
    }
}
