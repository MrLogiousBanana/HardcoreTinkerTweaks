package com.tinkerstweaks.events;

import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.library.tools.stat.IToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.HarvestTiers;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

@EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class TinkersXpEventHandler {
    public static final String NBT_XP_KEY = "tinkers_xp";
    public static final String NBT_FULL_TIER_KEY = "tinkers_full_tier_applied";
    public static final String NBT_LAST_MATERIALS_KEY = "tinkers_last_materials";
    private static final ModifierId OLD_FRIEND_ID = new ModifierId(TetraTinkersTweaks.MOD_ID, "old_friend");

    private static final Set<String> CLASSIC_BLOCK_PATHS = Set.of(
        "stone", "cobblestone", "mossy_cobblestone", "smooth_stone",
        "granite", "diorite", "andesite", "deepslate", "cobbled_deepslate",
        "sandstone", "red_sandstone", "netherrack", "end_stone", "obsidian", "crying_obsidian",
        "glowstone", "blackstone", "basalt", "bricks", "stone_bricks", "mossy_stone_bricks",
        "cracked_stone_bricks", "chiseled_stone_bricks", "nether_bricks",
        "dirt", "coarse_dirt", "rooted_dirt", "podzol", "mycelium", "grass_block",
        "sand", "red_sand", "gravel", "clay", "soul_sand", "soul_soil",
        "coal_ore", "iron_ore", "gold_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore", "nether_quartz_ore", "copper_ore",
        "deepslate_coal_ore", "deepslate_iron_ore", "deepslate_gold_ore", "deepslate_redstone_ore", "deepslate_lapis_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_copper_ore",
        "tin_ore", "lead_ore", "silver_ore", "aluminum_ore", "nickel_ore", "zinc_ore", "osmium_ore", "uranium_ore",
        "deepslate_tin_ore", "deepslate_lead_ore", "deepslate_silver_ore", "deepslate_aluminum_ore", "deepslate_nickel_ore", "deepslate_zinc_ore", "deepslate_osmium_ore", "deepslate_uranium_ore",
        "oak_log", "birch_log", "spruce_log", "jungle_log", "acacia_log", "dark_oak_log", "mangrove_log", "cherry_log",
        "oak_planks", "birch_planks", "spruce_planks", "jungle_planks", "acacia_planks", "dark_oak_planks", "mangrove_planks", "cherry_planks"
    );

    public static boolean isTinkersTool(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof IModifiable || stack.is(TinkerTags.Items.MODIFIABLE));
    }

    private static CompoundTag readCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> updater) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
    }

    private static boolean hasHeadPart(ToolStack toolStack) {
        List<IToolPart> parts = ToolPartsHook.parts(toolStack.getDefinition());
        for (IToolPart part : parts) {
            if (HeadMaterialStats.ID.equals(part.getStatType())) {
                return true;
            }
        }
        return false;
    }

    private static String getHeadMaterialsSignature(ToolStack toolStack) {
        List<IToolPart> parts = ToolPartsHook.parts(toolStack.getDefinition());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size() && i < toolStack.getMaterials().size(); i++) {
            if (HeadMaterialStats.ID.equals(parts.get(i).getStatType())) {
                sb.append(i).append(':').append(toolStack.getMaterials().get(i).getVariant()).append(';');
            }
        }
        return sb.toString();
    }

    private static boolean isHonedModifier(ModifierId id) {
        return TetraTinkersTweaks.MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith("honed_");
    }

    private static boolean hasHonedModifier(ToolStack toolStack) {
        for (ModifierEntry entry : toolStack.getUpgrades().getModifiers()) {
            if (isHonedModifier(entry.getId())) {
                return true;
            }
        }
        return false;
    }

    private static int tierIndexFromPath(String path) {
        return switch (path) {
            case "wood" -> 0;
            case "flint" -> 1;
            case "stone" -> 2; // Copper tier in ITT (HarvestLevels._2_copper)
            case "iron" -> 3;
            case "tin", "gold" -> 4;
            case "diamond" -> 5;
            case "cobalt" -> 6;
            case "netherite" -> 7;
            default -> 2;
        };
    }

    public static boolean isBroadMiningTool(ItemStack stack) {
        return !stack.isEmpty() && stack.is(TinkerTags.Items.BROAD_TOOLS);
    }

    /**
     * Classic Iguana's Tinker Tweaks 1.7.10 mining boost XP formula (LevelingLogic#getRequiredXp with miningBoost=true).
     * Computed from base HeadMaterialStats so post-boost harvest tier never shifts the threshold.
     */
    public static int getRequiredBoostXp(ItemStack stack, ToolStack toolStack) {
        List<IToolPart> parts = ToolPartsHook.parts(toolStack.getDefinition());
        int headCount = 0;
        float headMiningSpeedSum = 0.0f;
        int maxBaseHarvestLevel = -1;

        boolean registryLoaded = MaterialRegistry.isFullyLoaded();
        for (int i = 0; i < parts.size() && i < toolStack.getMaterials().size(); i++) {
            if (HeadMaterialStats.ID.equals(parts.get(i).getStatType())) {
                headCount++;
                if (registryLoaded) {
                    MaterialVariant mat = toolStack.getMaterials().get(i);
                    Optional<HeadMaterialStats> statsOpt = MaterialRegistry.getInstance().getMaterialStats(mat.getId(), HeadMaterialStats.ID);
                    if (statsOpt.isPresent()) {
                        HeadMaterialStats headStats = statsOpt.get();
                        headMiningSpeedSum += headStats.miningSpeed() * 100.0f;
                        ResourceLocation tierId = HarvestTiers.getId(headStats.tier());
                        if (tierId != null) {
                            maxBaseHarvestLevel = Math.max(maxBaseHarvestLevel, tierIndexFromPath(tierId.getPath()));
                        }
                    }
                }
            }
        }

        headCount = Math.max(1, headCount);
        Float toolSpeedObj = toolStack.getStats().get(ToolStats.MINING_SPEED);
        float perHeadEffectiveSpeed100 = (toolSpeedObj != null ? toolSpeedObj : 4.0f) * 100.0f;
        if (headMiningSpeedSum <= 0.0f) {
            headMiningSpeedSum = perHeadEffectiveSpeed100 * headCount;
        }
        if (maxBaseHarvestLevel < 0) {
            @SuppressWarnings("unchecked")
            Object currentTierObj = toolStack.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
            if (currentTierObj instanceof Tier currentTier) {
                ResourceLocation tierId = HarvestTiers.getId(currentTier);
                if (tierId != null) {
                    int idx = tierIndexFromPath(tierId.getPath());
                    if (hasHonedModifier(toolStack)) {
                        idx = Math.max(0, idx - 1);
                    }
                    maxBaseHarvestLevel = idx;
                }
            }
            if (maxBaseHarvestLevel < 0) {
                maxBaseHarvestLevel = 2;
            }
        }

        float base = 100.0f;
        if (maxBaseHarvestLevel < 1) base -= 20.0f;
        if (maxBaseHarvestLevel < 2) base -= 15.0f;

        float effectiveTotalSpeed100 = perHeadEffectiveSpeed100 * headCount;
        float divider = 1.4f + 1.0f * headCount; // 2.4f for 1 head (pickaxe), 4.4f for 3 heads (sledge_hammer)
        base += (headMiningSpeedSum + (effectiveTotalSpeed100 - headMiningSpeedSum) / 5.0f) / divider;

        if (isBroadMiningTool(stack)) {
            base *= 5.1f; // AOE 3x3 hammers fire BreakEvent per block, matching ITT Hammer *= 5.1f
        }

        final double boostMult = 1.12;
        if (maxBaseHarvestLevel >= 2) {
            base *= (float) Math.pow(boostMult, maxBaseHarvestLevel - 2);
        } else if (maxBaseHarvestLevel == 0) {
            base /= (float) (boostMult * boostMult);
        }

        return Math.max(1, Math.round(base));
    }

    private static String nextTierName(String path) {
        return switch (path) {
            case "wood" -> "flint";
            case "flint" -> "stone";
            case "stone" -> "iron";
            case "iron" -> "tin";
            case "tin" -> "diamond";
            case "diamond" -> "cobalt";
            case "cobalt" -> "netherite";
            default -> null;
        };
    }

    public static boolean isClassicBlock(BlockState state) {
        if (state.is(Tags.Blocks.ORES) || state.is(Tags.Blocks.COBBLESTONES) || state.is(Tags.Blocks.STONES)
                || state.is(Tags.Blocks.SANDSTONE_BLOCKS) || state.is(Tags.Blocks.GRAVELS) || state.is(Tags.Blocks.NETHERRACKS)
                || state.is(Tags.Blocks.END_STONES) || state.is(Tags.Blocks.OBSIDIANS)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id.getPath();
        return CLASSIC_BLOCK_PATHS.contains(path) || path.contains("ore") || path.contains("stone") || path.contains("cobble") || path.contains("log") || path.contains("plank");
    }

    public static boolean isPickadze(ItemStack tool) {
        if (tool.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(tool.getItem());
        return id.toString().equals("tconstruct:pickadze");
    }

    public static boolean isOreBlock(BlockState state) {
        if (state.is(Tags.Blocks.ORES)) return true;
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = blockId.getPath();
        return path.contains("ore") || path.contains("ancient_debris");
    }

    public static boolean isPickaxeTool(ItemStack tool) {
        if (tool.isEmpty()) return false;
        if (isPickadze(tool)) return false;
        if (tool.canPerformAction(ItemAbilities.PICKAXE_DIG)) {
            return true;
        }
        return tool.is(ItemTags.PICKAXES);
    }

    private static boolean stripHonedModifiers(ToolStack toolStack) {
        ModifierNBT.Builder builder = ModifierNBT.builder();
        boolean dropped = false;
        for (ModifierEntry entry : toolStack.getUpgrades().getModifiers()) {
            if (!isHonedModifier(entry.getId())) {
                builder.add(entry);
            } else {
                dropped = true;
            }
        }
        if (dropped) {
            toolStack.setUpgrades(builder.build());
            toolStack.rebuildStats();
        }
        return dropped;
    }

    /**
     * Synchronizes a Tinkers' tool's Honed tier state with its current head material(s).
     *
     * @return true if a stale Honed modifier was stripped from a pickaxe during this call
     */
    public static boolean syncToolTierState(ItemStack tool, @Nullable Player player) {
        if (!isTinkersTool(tool)) return false;
        try {
            ToolStack toolStack = ToolStack.from(tool);
            if (!hasHeadPart(toolStack)) {
                return false;
            }
            if (hasRockMaterial(toolStack)) {
                return false;
            }

            String headSig = getHeadMaterialsSignature(toolStack);
            CompoundTag tag = readCustomTag(tool);
            String lastHeadSig = tag.getString(NBT_LAST_MATERIALS_KEY);

            if (isPickaxeTool(tool)) {
                boolean stripped = false;
                if (!lastHeadSig.isEmpty() && !lastHeadSig.equals(headSig)) {
                    stripped = stripHonedModifiers(toolStack);
                    updateCustomTag(tool, t -> {
                        t.putInt(NBT_XP_KEY, 0);
                        t.putString(NBT_LAST_MATERIALS_KEY, headSig);
                    });
                    if (stripped && player != null) {
                        player.displayClientMessage(Component.translatable("message.tinkerstweaks.modifier_lost").withStyle(ChatFormatting.RED), true);
                    }
                    return stripped;
                }

                if (lastHeadSig.isEmpty()) {
                    updateCustomTag(tool, t -> t.putString(NBT_LAST_MATERIALS_KEY, headSig));
                }

                int currentXp = tag.getInt(NBT_XP_KEY);
                int requiredXp = getRequiredBoostXp(tool, toolStack);
                if (currentXp >= requiredXp && !hasHonedModifier(toolStack)) {
                    updateCustomTag(tool, t -> t.putInt(NBT_XP_KEY, 0));
                    if (player != null) {
                        player.displayClientMessage(Component.translatable("message.tinkerstweaks.modifier_lost").withStyle(ChatFormatting.RED), true);
                    }
                }
                return false;
            }

            // Non-pickaxe harvest tools get their full nominal tier immediately (and recalculate on head swap)
            boolean fullTierApplied = tag.getBoolean(NBT_FULL_TIER_KEY);
            boolean headChanged = !lastHeadSig.equals(headSig);
            if (!fullTierApplied || headChanged) {
                stripHonedModifiers(toolStack);

                @SuppressWarnings("unchecked")
                Object currentTierObj = toolStack.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
                if (currentTierObj instanceof Tier currentTier) {
                    ResourceLocation tierId = HarvestTiers.getId(currentTier);
                    if (tierId != null) {
                        String nextTierStr = nextTierName(tierId.getPath());
                        if (nextTierStr != null) {
                            ModifierId honedId = new ModifierId(TetraTinkersTweaks.MOD_ID, "honed_" + nextTierStr);
                            ModifierNBT.Builder builder = ModifierNBT.builder();
                            builder.add(toolStack.getUpgrades());
                            builder.add(honedId, 1);
                            toolStack.setUpgrades(builder.build());
                            toolStack.rebuildStats();
                        }
                    }
                }
                updateCustomTag(tool, t -> {
                    t.putBoolean(NBT_FULL_TIER_KEY, true);
                    t.putString(NBT_LAST_MATERIALS_KEY, headSig);
                });
            }
        } catch (Exception e) {
            TetraTinkersTweaks.LOGGER.error("Failed to sync tool tier state", e);
        }
        return false;
    }

    private static boolean hasRockMaterial(ToolStack toolStack) {
        for (MaterialVariant mat : toolStack.getMaterials().getList()) {
            if (mat.getVariant().toString().contains("rock") || String.valueOf(mat.getId()).contains("rock")) {
                return true;
            }
        }
        return false;
    }

    private static boolean shatterStoneTool(Player player, ItemStack tool) {
        if (!isTinkersTool(tool)) return false;
        try {
            ToolStack toolStack = ToolStack.from(tool);
            if (hasRockMaterial(toolStack)) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.2f, 0.8f);
                if (!player.level().isClientSide()) {
                    try {
                        List<IToolPart> parts = ToolPartsHook.parts(toolStack.getDefinition());
                        for (int i = 0; i < parts.size() && i < toolStack.getMaterials().size(); i++) {
                            MaterialVariant mat = toolStack.getMaterials().get(i);
                            ItemStack partStack = parts.get(i).withMaterial(mat.getVariant());
                            ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getY() + 1.0, player.getZ(), partStack);
                            drop.setDeltaMovement(
                                player.level().random.nextFloat() * 0.4f - 0.2f,
                                player.level().random.nextFloat() * 0.2f + 0.1f,
                                player.level().random.nextFloat() * 0.4f - 0.2f
                            );
                            drop.setDefaultPickUpDelay();
                            player.level().addFreshEntity(drop);
                        }
                    } catch (Exception e) {
                        TetraTinkersTweaks.LOGGER.error("Failed to drop tool parts", e);
                    }
                }
                tool.setCount(0);
                player.displayClientMessage(Component.translatable("message.tinkerstweaks.stone_shatter").withStyle(ChatFormatting.RED), true);
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.MAINHAND && event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            ItemStack to = event.getTo();
            if (isTinkersTool(to)) {
                syncToolTierState(to, player);
            }
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player != null && !player.level().isClientSide()) {
            ItemStack crafted = event.getCrafting();
            if (isTinkersTool(crafted)) {
                syncToolTierState(crafted, player);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack tool = player.getMainHandItem();
            if (isTinkersTool(tool)) {
                try {
                    ToolStack toolStack = ToolStack.copyFrom(tool);
                    if (hasRockMaterial(toolStack)) {
                        event.setAmount(1.0F);
                        shatterStoneTool(player, tool);
                    }
                } catch (Exception ignored) {}
            }
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player == null) return;
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) return;

        if (!player.isCreative()) {
            if (isPickadze(tool) && isOreBlock(event.getState())) {
                event.setNewSpeed(0.1f);
                return;
            }
        }

        // Old Friend trait (+20% speed per level on classic blocks)
        if (isTinkersTool(tool)) {
            try {
                ToolStack toolStack = ToolStack.copyFrom(tool);
                int oldFriendLevel = toolStack.getModifierLevel(OLD_FRIEND_ID);
                if (oldFriendLevel > 0 && isClassicBlock(event.getState())) {
                    event.setNewSpeed(event.getNewSpeed() * (1.0f + 0.20f * oldFriendLevel));
                }
            } catch (Exception ignored) {}
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;
        ItemStack tool = player.getMainHandItem();

        if (!isTinkersTool(tool)) return;

        // Fragile stone tools (casting molds only) shatter on any mining attempt with zero drops
        try {
            ToolStack rockCheck = ToolStack.copyFrom(tool);
            if (hasRockMaterial(rockCheck)) {
                if (event.getLevel() instanceof Level level) {
                    level.destroyBlock(event.getPos(), false, player);
                }
                shatterStoneTool(player, tool);
                event.setCanceled(true);
                return;
            }
        } catch (Exception ignored) {}

        // Check Pickadze mining ore -> destroy with zero drops
        if (isPickadze(tool) && isOreBlock(event.getState())) {
            if (event.getLevel() instanceof Level level) {
                level.destroyBlock(event.getPos(), false, player);
            }
            event.setCanceled(true);
            return;
        }

        // Sync tier state (auto-upgrade non-pickaxes, strip stale Honed on head-swapped pickaxes)
        boolean stripped = syncToolTierState(tool, player);
        if (stripped) {
            if (!tool.isCorrectToolForDrops(event.getState())) {
                if (event.getLevel() instanceof Level level) {
                    level.destroyBlock(event.getPos(), false, player);
                }
                event.setCanceled(true);
            }
            return;
        }

        // Leveling progression is exclusive to pickaxes/hammers with a head part
        if (!isPickaxeTool(tool)) return;

        try {
            if (event.getLevel().isClientSide()) return;
            ToolStack toolStack = ToolStack.from(tool);
            if (!hasHeadPart(toolStack) || hasHonedModifier(toolStack)) return;
            if (event.getState().getDestroySpeed(event.getLevel(), event.getPos()) <= 0.0f) return;

            if (tool.isCorrectToolForDrops(event.getState())) {
                @SuppressWarnings("unchecked")
                Object currentTierObj = toolStack.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
                String nextTierStr = null;
                if (currentTierObj instanceof Tier currentTier) {
                    ResourceLocation tierId = HarvestTiers.getId(currentTier);
                    if (tierId != null) {
                        nextTierStr = nextTierName(tierId.getPath());
                    }
                }
                if (nextTierStr == null) return;

                int requiredXp = getRequiredBoostXp(tool, toolStack);
                int currentXp = readCustomTag(tool).getInt(NBT_XP_KEY);

                if (currentXp < requiredXp) {
                    int nextXp = currentXp + 1;
                    updateCustomTag(tool, t -> t.putInt(NBT_XP_KEY, nextXp));
                    player.displayClientMessage(
                        Component.translatable("tooltip.tinkerstweaks.xp_progress", nextXp, requiredXp).withStyle(ChatFormatting.GRAY),
                        true
                    );

                    if (nextXp >= requiredXp) {
                        player.displayClientMessage(Component.translatable("message.tinkerstweaks.level_up", tool.getHoverName()), false);
                        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1.2f);
                        try {
                            ModifierId honedId = new ModifierId(TetraTinkersTweaks.MOD_ID, "honed_" + nextTierStr);
                            ModifierNBT.Builder builder = ModifierNBT.builder();
                            builder.add(toolStack.getUpgrades());
                            builder.add(honedId, 1);
                            toolStack.setUpgrades(builder.build());
                            toolStack.rebuildStats();
                        } catch (Exception e) {
                            TetraTinkersTweaks.LOGGER.error("Failed to apply Honed modifier to Tinkers tool", e);
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack tool = event.getItemStack();
        if (tool.isEmpty()) return;

        if (tool.getItem() instanceof IToolPart part) {
            if (String.valueOf(part.getMaterial(tool)).contains("rock")) {
                event.getToolTip().add(Component.translatable("tooltip.tinkerstweaks.stone_mold_part").withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        if (!isTinkersTool(tool)) return;

        try {
            ToolStack dbgTool = ToolStack.copyFrom(tool);
            if (hasRockMaterial(dbgTool)) {
                event.getToolTip().add(Component.translatable("tooltip.tinkerstweaks.fragile_stone").withStyle(ChatFormatting.RED));
            }

            if (isPickaxeTool(tool) && hasHeadPart(dbgTool)) {
                boolean maxed = hasHonedModifier(dbgTool);
                if (!maxed) {
                    @SuppressWarnings("unchecked")
                    Object currentTierObj = dbgTool.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
                    if (currentTierObj instanceof Tier currentTier) {
                        ResourceLocation tierId = HarvestTiers.getId(currentTier);
                        if (tierId != null && "netherite".equals(tierId.getPath())) {
                            maxed = true;
                        }
                    }
                }
                if (maxed) {
                    event.getToolTip().add(Component.translatable("tooltip.tinkerstweaks.xp_max").withStyle(ChatFormatting.GOLD));
                } else {
                    int requiredXp = getRequiredBoostXp(tool, dbgTool);
                    int currentXp = readCustomTag(tool).getInt(NBT_XP_KEY);
                    event.getToolTip().add(Component.translatable("tooltip.tinkerstweaks.xp_progress", Math.min(currentXp, requiredXp), requiredXp).withStyle(ChatFormatting.GRAY));
                }
            }
        } catch (Exception ignored) {}
    }
}
