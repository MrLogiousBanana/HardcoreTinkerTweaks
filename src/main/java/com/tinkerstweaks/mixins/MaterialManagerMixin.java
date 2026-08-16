package com.tinkerstweaks.mixins;

import com.google.gson.JsonElement;
import com.tinkerstweaks.MaterialConstants;
import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.materials.definition.MaterialManager;

import java.util.Map;

@Mixin(value = MaterialManager.class, remap = false)
public class MaterialManagerMixin {

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void onApply(Map<ResourceLocation, JsonElement> splashList, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        if (splashList == null) return;
        splashList.keySet().removeIf(id -> {
            String path = id.getPath().toLowerCase();
            if (MaterialConstants.BANNED_MATERIALS.contains(path)) {
                TetraTinkersTweaks.LOGGER.info("Purged banned Tinkers material definition: {}", id);
                return true;
            }
            return false;
        });
    }
}
