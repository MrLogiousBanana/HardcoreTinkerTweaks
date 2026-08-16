package com.tinkerstweaks.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.TierSortingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.HarvestTiers;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = HarvestTiers.class, remap = false)
public class HarvestTiersMixin {

    private static final Map<String, Integer> TIER_COLORS = new HashMap<>();
    private static final Map<String, String> TIER_NAMES = new HashMap<>();

    static {
        // Tier 0: Базовый (Wood) / Кремень
        TIER_NAMES.put("minecraft:wood", "Базовый");
        TIER_COLORS.put("minecraft:wood", 0x8A7356); // Бежево-древесный

        TIER_NAMES.put("tinkerstweaks:flint", "Кремень");
        TIER_COLORS.put("tinkerstweaks:flint", 0x6E6E6E); // Серый кремневый

        // Tier 1: Медь (minecraft:stone)
        TIER_NAMES.put("minecraft:stone", "Медь");
        TIER_COLORS.put("minecraft:stone", 0xE77C56); // Медно-оранжевый

        // Tier 2: Железо (minecraft:iron)
        TIER_NAMES.put("minecraft:iron", "Железо");
        TIER_COLORS.put("minecraft:iron", 0xD8D8D8); // Серебристый металлик

        // Tier 3: Бронза (tinkerstweaks:tin / minecraft:gold)
        TIER_NAMES.put("tinkerstweaks:tin", "Бронза");
        TIER_COLORS.put("tinkerstweaks:tin", 0xD48C46); // Золотисто-бронзовый

        TIER_NAMES.put("minecraft:gold", "Бронза");
        TIER_COLORS.put("minecraft:gold", 0xD48C46);

        // Tier 4: Алюмит (minecraft:diamond)
        TIER_NAMES.put("minecraft:diamond", "Алюмит");
        TIER_COLORS.put("minecraft:diamond", 0xE88BE3); // Розово-сиреневый металлик

        // Tier 5: Кобальт (tinkerstweaks:cobalt)
        TIER_NAMES.put("tinkerstweaks:cobalt", "Кобальт");
        TIER_COLORS.put("tinkerstweaks:cobalt", 0x2376DD); // Ярко-синий кобальт

        // Tier 6: Незерит (minecraft:netherite)
        TIER_NAMES.put("minecraft:netherite", "Незерит");
        TIER_COLORS.put("minecraft:netherite", 0x9B429B); // Фиолетово-мануллиновый
    }

    @Inject(method = "makeLevelKey", at = @At("HEAD"), cancellable = true)
    private static void onMakeLevelKey(Tier tier, CallbackInfoReturnable<MutableComponent> cir) {
        ResourceLocation name = TierSortingRegistry.getName(tier);
        if (name != null) {
            String key = name.toString();
            if (TIER_NAMES.containsKey(key)) {
                String displayName = TIER_NAMES.get(key);
                int color = TIER_COLORS.getOrDefault(key, 0xFFFFFF);
                cir.setReturnValue(Component.literal(displayName).withStyle(s -> s.withColor(TextColor.fromRgb(color))));
            }
        }
    }
}
