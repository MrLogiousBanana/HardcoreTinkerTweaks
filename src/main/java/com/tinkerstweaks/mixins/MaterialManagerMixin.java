package com.tinkerstweaks.mixins;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
        for (Map.Entry<ResourceLocation, JsonElement> entry : splashList.entrySet()) {
            ResourceLocation id = entry.getKey();
            String path = id.getPath().toLowerCase();
            if (MaterialConstants.BANNED_MATERIALS.contains(path) && entry.getValue() != null && entry.getValue().isJsonObject()) {
                // Keep ID registered so TC3 tags/redirects do not break, while hiding & disabling crafting
                JsonObject disabled = new JsonObject();
                disabled.addProperty("craftable", false);
                disabled.addProperty("tier", 0);
                disabled.addProperty("sortOrder", 999);
                disabled.addProperty("hidden", true);
                entry.setValue(disabled);
                TetraTinkersTweaks.LOGGER.info("Hid and disabled banned Tinkers material definition: {}", id);
            }
        }
    }
}
