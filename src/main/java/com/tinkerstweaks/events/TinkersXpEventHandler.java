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
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.library.tools.stat.IToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.HarvestTiers;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

@EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class TinkersXpEventHandler {
    public static final String NBT_XP_KEY = "tinkers_xp";
    public static final String NBT_FULL_TIER_KEY = "tinkers_full_tier_applied";
    public static final String NBT_LAST_MATERIALS_KEY = "tinkers_last_materials";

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

    private static CompoundTag readCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> updater) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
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

    public static void ensureNonPickaxeHasFullTier(ItemStack tool) {
        if (tool.isEmpty() || !tool.getItem().getClass().getName().contains("tconstruct")) return;
        if (isPickaxeTool(tool)) return;

        CompoundTag tag = readCustomTag(tool);
        if (tag.getBoolean(NBT_FULL_TIER_KEY)) return;

        try {
            ToolStack toolStack = ToolStack.from(tool);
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
            updateCustomTag(tool, t -> t.putBoolean(NBT_FULL_TIER_KEY, true));
        } catch (Exception ignored) {}
    }

    private static boolean shatterStoneTool(Player player, ItemStack tool) {
        if (tool.isEmpty() || !tool.getItem().getClass().getName().contains("tconstruct")) return false;
        try {
            ToolStack toolStack = ToolStack.from(tool);
            boolean hasRock = false;
            for (MaterialVariant mat : toolStack.getMaterials().getList()) {
                if (mat.getVariant().toString().contains("rock") || String.valueOf(mat.getId()).contains("rock")) {
                    hasRock = true;
                    break;
                }
            }
            if (hasRock) {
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
                player.displayClientMessage(Component.literal("§cКрак! Каменное оружие разлетелось на куски при ударе, нанеся лишь легкий ушиб!").withStyle(ChatFormatting.RED), true);
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack tool = player.getMainHandItem();
            if (!tool.isEmpty() && tool.getItem().getClass().getName().contains("tconstruct")) {
                try {
                    ToolStack toolStack = ToolStack.from(tool);
                    boolean hasRock = false;
                    for (MaterialVariant mat : toolStack.getMaterials().getList()) {
                        if (mat.getVariant().toString().contains("rock") || String.valueOf(mat.getId()).contains("rock")) {
                            hasRock = true;
                            break;
                        }
                    }
                    if (hasRock) {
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

        // Old Friend Trait for Alumite (+20% speed on classic blocks)
        if (tool.getItem().getClass().getName().contains("tconstruct")) {
            try {
                ToolStack toolStack = ToolStack.from(tool);
                boolean hasAlumite = false;
                for (MaterialVariant mat : toolStack.getMaterials().getList()) {
                    if (mat.getVariant().toString().contains("alumite") || String.valueOf(mat.getId()).contains("alumite")) {
                        hasAlumite = true;
                        break;
                    }
                }
                if (hasAlumite && isClassicBlock(event.getState())) {
                    event.setNewSpeed(event.getNewSpeed() * 1.20f);
                }
            } catch (Exception ignored) {}
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;
        ItemStack tool = player.getMainHandItem();

        boolean isTinkersTool = tool.getItem().getClass().getName().contains("tconstruct");
        if (!isTinkersTool) return;

        // Check Pickadze mining ore -> destroy with zero drops
        if (isPickadze(tool) && isOreBlock(event.getState())) {
            if (event.getLevel() instanceof Level level) {
                level.destroyBlock(event.getPos(), false, player);
            }
            event.setCanceled(true);
            return;
        }

        // Auto-upgrade non-pickaxe tools immediately on server
        ensureNonPickaxeHasFullTier(tool);

        // Leveling progression is exclusive to pickaxes
        if (!isPickaxeTool(tool)) return;

        try {
            ToolStack toolStackForCheck = ToolStack.from(tool);
            String currentMaterials = toolStackForCheck.getMaterials().toString();
            CompoundTag tag = readCustomTag(tool);
            String lastMaterials = tag.getString(NBT_LAST_MATERIALS_KEY);
            if (!lastMaterials.isEmpty() && !lastMaterials.equals(currentMaterials)) {
                updateCustomTag(tool, t -> {
                    t.putInt(NBT_XP_KEY, 0);
                    t.putString(NBT_LAST_MATERIALS_KEY, currentMaterials);
                });
                ModifierNBT.Builder builder = ModifierNBT.builder();
                boolean dropped = false;
                for (ModifierEntry entry : toolStackForCheck.getUpgrades().getModifiers()) {
                    if (!entry.getId().toString().contains("honed_")) {
                        builder.add(entry);
                    } else {
                        dropped = true;
                    }
                }
                if (dropped) {
                    toolStackForCheck.setUpgrades(builder.build());
                    toolStackForCheck.rebuildStats();
                    player.displayClientMessage(Component.translatable("message.tinkerstweaks.modifier_lost").withStyle(ChatFormatting.RED), true);
                }
                return;
            }
            updateCustomTag(tool, t -> t.putString(NBT_LAST_MATERIALS_KEY, currentMaterials));
        } catch (Exception e) {
            TetraTinkersTweaks.LOGGER.error("Failed to check materials", e);
        }

        try {
            ToolStack dbgTool = ToolStack.from(tool);
            int currentXpCheck = readCustomTag(tool).getInt(NBT_XP_KEY);
            if (currentXpCheck >= 3) {
                boolean hasHoned = false;
                for (ModifierEntry entry : dbgTool.getUpgrades().getModifiers()) {
                    if (entry.getId().toString().contains("honed_")) {
                        hasHoned = true;
                        break;
                    }
                }
                if (!hasHoned) {
                    updateCustomTag(tool, t -> t.putInt(NBT_XP_KEY, 0));
                    player.displayClientMessage(Component.translatable("message.tinkerstweaks.modifier_lost").withStyle(ChatFormatting.RED), true);
                }
            }
        } catch (Exception ignored) {}

        if (tool.isCorrectToolForDrops(event.getState())) {
            try {
                ToolStack toolStack = ToolStack.from(tool);
                int xpRequired = 3;
                int currentXp = readCustomTag(tool).getInt(NBT_XP_KEY);

                if (currentXp < xpRequired) {
                    int nextXp = currentXp + 1;
                    updateCustomTag(tool, t -> t.putInt(NBT_XP_KEY, nextXp));
                    player.displayClientMessage(Component.literal("XP: " + nextXp + "/" + xpRequired).withStyle(ChatFormatting.GRAY), true);

                    if (nextXp >= xpRequired) {
                        player.displayClientMessage(Component.translatable("message.tinkerstweaks.level_up", tool.getHoverName()), false);
                        try {
                            @SuppressWarnings("unchecked")
                            Object currentTierObj = toolStack.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
                            String nextTierStr = "stone";

                            if (currentTierObj instanceof Tier currentTier) {
                                ResourceLocation tierId = HarvestTiers.getId(currentTier);
                                if (tierId != null) {
                                    String mapped = nextTierName(tierId.getPath());
                                    nextTierStr = mapped != null ? mapped : tierId.getPath();
                                }
                            }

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
            } catch (Exception ignored) {}
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack tool = event.getItemStack();
        if (tool.isEmpty()) return;
        boolean isTinkersTool = tool.getItem().getClass().getName().contains("tconstruct");
        if (!isTinkersTool) return;

        try {
            ToolStack dbgTool = ToolStack.from(tool);
            boolean hasRock = false;
            for (MaterialVariant mat : dbgTool.getMaterials().getList()) {
                if (mat.getVariant().toString().contains("rock") || String.valueOf(mat.getId()).contains("rock")) {
                    hasRock = true;
                    break;
                }
            }
            if (hasRock) {
                event.getToolTip().add(Component.literal("§cХрупкое: расколется при атаке").withStyle(ChatFormatting.RED));
            }

            if (isPickaxeTool(tool)) {
                int xpRequired = 3;
                int currentXp = readCustomTag(tool).getInt(NBT_XP_KEY);
                if (currentXp < xpRequired) {
                    event.getToolTip().add(Component.literal("XP: " + currentXp + "/" + xpRequired).withStyle(ChatFormatting.GRAY));
                } else {
                    event.getToolTip().add(Component.literal("XP: MAX").withStyle(ChatFormatting.GOLD));
                }

                List<Component> tooltip = event.getToolTip();
                for (int i = 0; i < tooltip.size(); i++) {
                    String text = tooltip.get(i).getString();
                    if (text.contains("Уровень добычи:") || text.contains("Harvest Tier:")) {
                        try {
                            @SuppressWarnings("unchecked")
                            Object currentTierObj = dbgTool.getStats().get((IToolStat<Object>) (IToolStat<?>) ToolStats.HARVEST_TIER);
                            if (currentTierObj instanceof Tier currentTier) {
                                ResourceLocation tierId = HarvestTiers.getId(currentTier);
                                if (tierId != null) {
                                    String customTierName = switch (tierId.getPath()) {
                                        case "wood" -> "Базовый";
                                        case "flint" -> "Кремневый";
                                        case "stone" -> "Медный";
                                        case "iron" -> "Железный";
                                        case "tin" -> "Бронзовый";
                                        case "diamond" -> "Алюмитовый";
                                        case "cobalt" -> "Кобальтовый";
                                        case "netherite" -> "Незеритовый";
                                        default -> tierId.getPath();
                                    };
                                    tooltip.set(i, Component.literal("§7Уровень добычи: §f" + customTierName));
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
