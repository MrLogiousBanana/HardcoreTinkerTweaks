package com.tinkerstweaks.mixins;

import com.tinkerstweaks.compat.TetraMaterialAdapter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.data.MaterialStore;
import se.mickelus.tetra.module.data.MaterialData;

@Mixin(value = MaterialStore.class, remap = false)
public class MaterialStoreMixin {

    @Inject(method = "mergeData([Lse/mickelus/tetra/module/data/MaterialData;)Lse/mickelus/tetra/module/data/MaterialData;", at = @At("RETURN"), cancellable = true)
    private void tinkerstweaks_onMergeData(MaterialData[] data, CallbackInfoReturnable<MaterialData> cir) {
        MaterialData merged = cir.getReturnValue();
        if (merged != null) {
            TetraMaterialAdapter.adapt(merged);
        }
    }
}
