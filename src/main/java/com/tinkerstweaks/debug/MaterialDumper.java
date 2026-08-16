package com.tinkerstweaks.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.stats.IMaterialStats;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.tools.stats.HandleMaterialStats;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class MaterialDumper {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
            Commands.literal("tinkerstweaks")
                .then(Commands.literal("dump")
                    .executes(ctx -> {
                        dumpMaterials(ctx.getSource());
                        return 1;
                    })
                )
        );
        dispatcher.register(
            Commands.literal("tt")
                .then(Commands.literal("dump")
                    .executes(ctx -> {
                        dumpMaterials(ctx.getSource());
                        return 1;
                    })
                )
        );
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        // Auto-dump on server start so the report is always automatically generated and fresh
        try {
            dumpMaterials(null);
        } catch (Exception e) {
            TetraTinkersTweaks.LOGGER.error("Failed to auto-dump Tinkers materials on server start", e);
        }
    }

    public static File dumpMaterials(CommandSourceStack source) {
        File dumpFile = FMLPaths.GAMEDIR.get().resolve("tinkers_materials_dump.md").toFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dumpFile, StandardCharsets.UTF_8))) {
            writer.write("# 🛠️ Tinkers' Construct Registered Materials & Parts Report\n\n");
            writer.write("Dump generated at: " + new Date() + "\n\n");

            Collection<IMaterial> materials = MaterialRegistry.getInstance().getAllMaterials();
            List<IMaterial> sortedMaterials = new ArrayList<>(materials);
            sortedMaterials.sort(Comparator.comparing(m -> m.getIdentifier().toString()));

            // 1. Materials Overview Table
            writer.write("## 1. Overview of Registered Materials (" + sortedMaterials.size() + " total)\n\n");
            writer.write("| Material ID | Tier | Craftable (Part Builder) | Hidden | Registered Stats | Default Traits |\n");
            writer.write("| :--- | :--- | :--- | :--- | :--- | :--- |\n");

            for (IMaterial mat : sortedMaterials) {
                MaterialId matId = mat.getIdentifier();
                Collection<IMaterialStats> stats = MaterialRegistry.getInstance().getAllStats(matId);
                List<ModifierEntry> traits = MaterialRegistry.getInstance().getDefaultTraits(matId);

                String statsList = stats.stream()
                    .map(s -> s.getIdentifier().getPath())
                    .collect(Collectors.joining(", "));
                if (statsList.isEmpty()) statsList = "*(none)*";

                String traitsList = traits.stream()
                    .map(t -> t.getModifier().getId().getPath() + " (" + t.getLevel() + ")")
                    .collect(Collectors.joining(", "));
                if (traitsList.isEmpty()) traitsList = "*(none)*";

                writer.write(String.format("| `%s` | %d | %s | %s | %s | %s |\n",
                    matId.toString(),
                    mat.getTier(),
                    mat.isCraftable() ? "✅ Yes" : "❌ No",
                    mat.isHidden() ? "⚠️ Yes" : "No",
                    statsList,
                    traitsList
                ));
            }
            writer.write("\n---\n\n");

            // 2. Head / Mining Stats Details
            writer.write("## 2. Head / Mining Stats (`tconstruct:head`)\n\n");
            writer.write("| Material ID | Mining Tier (Assigned) | Durability | Mining Speed | Attack Damage |\n");
            writer.write("| :--- | :--- | :--- | :--- | :--- |\n");

            for (IMaterial mat : sortedMaterials) {
                MaterialId matId = mat.getIdentifier();
                Optional<HeadMaterialStats> headOpt = MaterialRegistry.getInstance().getMaterialStats(matId, HeadMaterialStats.ID);
                if (headOpt.isPresent()) {
                    HeadMaterialStats head = headOpt.get();
                    ResourceLocation tierName = TierSortingRegistry.getName(head.tier());
                    String tierStr = tierName != null ? tierName.toString() : head.tier().toString();
                    writer.write(String.format("| `%s` | **`%s`** | %d | %.2f | %.2f |\n",
                        matId.toString(),
                        tierStr,
                        head.durability(),
                        head.miningSpeed(),
                        head.attack()
                    ));
                }
            }
            writer.write("\n---\n\n");

            // 3. Handle Stats Details
            writer.write("## 3. Handle Stats (`tconstruct:handle`)\n\n");
            writer.write("| Material ID | Durability Mult | Mining Speed Mult | Attack Speed Mult | Attack Damage Mult |\n");
            writer.write("| :--- | :--- | :--- | :--- | :--- |\n");

            for (IMaterial mat : sortedMaterials) {
                MaterialId matId = mat.getIdentifier();
                Optional<HandleMaterialStats> handleOpt = MaterialRegistry.getInstance().getMaterialStats(matId, HandleMaterialStats.ID);
                if (handleOpt.isPresent()) {
                    HandleMaterialStats handle = handleOpt.get();
                    writer.write(String.format("| `%s` | x%.2f | x%.2f | x%.2f | x%.2f |\n",
                        matId.toString(),
                        handle.durability(),
                        handle.miningSpeed(),
                        handle.meleeSpeed(),
                        handle.attackDamage()
                    ));
                }
            }
            writer.write("\n---\n\n");

            // 4. Tool Parts Analysis
            writer.write("## 4. Tool Parts & Available Materials\n\n");
            Map<ResourceLocation, IToolPart> toolParts = new TreeMap<>(Comparator.comparing(ResourceLocation::toString));
            for (Item item : ForgeRegistries.ITEMS) {
                if (item instanceof IToolPart part) {
                    ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                    if (id != null) {
                        toolParts.put(id, part);
                    }
                }
            }

            for (Map.Entry<ResourceLocation, IToolPart> entry : toolParts.entrySet()) {
                ResourceLocation partId = entry.getKey();
                IToolPart part = entry.getValue();
                MaterialStatsId statType = part.getStatType();

                List<String> validMaterials = new ArrayList<>();
                for (IMaterial mat : sortedMaterials) {
                    if (part.canUseMaterial(mat)) {
                        validMaterials.add(mat.getIdentifier().toString());
                    }
                }

                writer.write(String.format("### Part: `%s` (Required Stat: `%s`)\n", partId.toString(), statType.toString()));
                writer.write("Total supported materials: " + validMaterials.size() + "\n\n");
                writer.write("Supported materials: " + (validMaterials.isEmpty() ? "*(none)*" : validMaterials.stream().map(m -> "`" + m + "`").collect(Collectors.joining(", "))) + "\n\n");
            }

            TetraTinkersTweaks.LOGGER.info("Dumped Tinkers materials report to {}", dumpFile.getAbsolutePath());
            if (source != null) {
                source.sendSuccess(() -> Component.literal("§a[Tinkers Tweaks] Materials dump saved to " + dumpFile.getName()), false);
            }
        } catch (IOException e) {
            TetraTinkersTweaks.LOGGER.error("Failed to write materials dump", e);
            if (source != null) {
                source.sendFailure(Component.literal("§c[Tinkers Tweaks] Failed to write dump: " + e.getMessage()));
            }
        }
        return dumpFile;
    }
}
