package com.tinkerstweaks.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Mod.EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class TetraMaterialDumper {

    public static class TetraMaterial {
        public String key;
        public String namespace;
        public String category = "unknown";
        public String primary = "";
        public String secondary = "";
        public String requiredTools = "";
        public String durability = "-";
        public String integrity = "-";
        public String damage = "-";
        public String attackSpeed = "-";
        public String magicCapacity = "-";
        public List<String> modules = new ArrayList<>();
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new SimplePreparableReloadListener<Map<String, TetraMaterial>>() {
            @Override
            protected Map<String, TetraMaterial> prepare(ResourceManager manager, ProfilerFiller profiler) {
                Map<String, TetraMaterial> map = new TreeMap<>();
                try {
                    // 1. Scan all tetra/materials/*.json
                    Map<ResourceLocation, Resource> materials = manager.listResources("tetra/materials", loc -> loc.getPath().endsWith(".json"));
                    for (Map.Entry<ResourceLocation, Resource> entry : materials.entrySet()) {
                        ResourceLocation loc = entry.getKey();
                        try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                            JsonElement jsonElem = JsonParser.parseReader(reader);
                            if (jsonElem.isJsonObject()) {
                                parseMaterial(jsonElem.getAsJsonObject(), loc, map);
                            } else if (jsonElem.isJsonArray()) {
                                for (JsonElement elem : jsonElem.getAsJsonArray()) {
                                    if (elem.isJsonObject()) {
                                        parseMaterial(elem.getAsJsonObject(), loc, map);
                                    }
                                }
                            }
                        } catch (Exception e) {
                            TetraTinkersTweaks.LOGGER.warn("Failed to parse Tetra material file: {}", loc, e);
                        }
                    }

                    // 2. Scan all tetra/schematics/*.json to map which schematics/slots use these materials
                    Map<ResourceLocation, Resource> schematics = manager.listResources("tetra/schematics", loc -> loc.getPath().endsWith(".json"));
                    for (Map.Entry<ResourceLocation, Resource> entry : schematics.entrySet()) {
                        ResourceLocation loc = entry.getKey();
                        try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                            JsonElement jsonElem = JsonParser.parseReader(reader);
                            if (jsonElem.isJsonObject()) {
                                JsonObject obj = jsonElem.getAsJsonObject();
                                String schematicName = loc.getPath().replace("tetra/schematics/", "").replace(".json", "");
                                String slots = obj.has("slots") ? obj.get("slots").toString() : "";
                                String applicableMats = obj.has("materialSlot") ? obj.get("materialSlot").getAsString() : "";
                                
                                // Map to materials if category matches
                                for (TetraMaterial mat : map.values()) {
                                    if (slots.contains(mat.category) || applicableMats.contains(mat.category) || slots.contains(mat.key)) {
                                        if (!mat.modules.contains(schematicName)) {
                                            mat.modules.add(schematicName);
                                        }
                                    }
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                } catch (Exception e) {
                    TetraTinkersTweaks.LOGGER.error("Error during Tetra materials dump preparation", e);
                }
                return map;
            }

            @Override
            protected void apply(Map<String, TetraMaterial> map, ResourceManager manager, ProfilerFiller profiler) {
                if (map.isEmpty()) {
                    TetraTinkersTweaks.LOGGER.info("[TetraMaterialDumper] No Tetra materials found in active datapacks (Tetra may not be installed yet).");
                    return;
                }

                TetraTinkersTweaks.LOGGER.info("[TetraMaterialDumper] Intercepted {} Tetra materials across all namespaces!", map.size());

                // Write markdown report
                File dumpFile = new File("tetra_materials_dump.md");
                try (PrintWriter writer = new PrintWriter(new FileWriter(dumpFile, StandardCharsets.UTF_8))) {
                    writer.println("# 📋 Сводный дамп материалов Tetra");
                    writer.println();
                    writer.println("Всего перехвачено материалов: **" + map.size() + "**");
                    writer.println();
                    writer.println("| Ключ | Категория | Primary (Крафт) | Secondary (Починка) | Инструмент / Тир | Прочность | Целостность | Урон | Скорость |");
                    writer.println("| :--- | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :---: |");

                    for (TetraMaterial m : map.values()) {
                        writer.printf("| **%s** (`%s`) | `%s` | `%s` | `%s` | `%s` | %s | %s | %s | %s |%n",
                                m.key, m.namespace, m.category, m.primary, m.secondary, m.requiredTools, m.durability, m.integrity, m.damage, m.attackSpeed);
                    }

                    writer.println();
                    writer.println("## 🔨 Применяемые модули и схемы");
                    writer.println();
                    for (TetraMaterial m : map.values()) {
                        if (!m.modules.isEmpty()) {
                            writer.printf("- **%s**: %s%n", m.key, String.join(", ", m.modules));
                        }
                    }

                    TetraTinkersTweaks.LOGGER.info("[TetraMaterialDumper] Successfully saved dump to {}", dumpFile.getAbsolutePath());
                } catch (Exception e) {
                    TetraTinkersTweaks.LOGGER.error("Failed to write Tetra materials dump file", e);
                }
            }
        });
    }

    private static void parseMaterial(JsonObject obj, ResourceLocation fileLoc, Map<String, TetraMaterial> map) {
        String key = obj.has("key") ? obj.get("key").getAsString() : fileLoc.getPath().replace("tetra/materials/", "").replace(".json", "");
        TetraMaterial mat = map.computeIfAbsent(key, k -> new TetraMaterial());
        mat.key = key;
        mat.namespace = fileLoc.getNamespace();

        if (obj.has("category")) mat.category = obj.get("category").getAsString();
        if (obj.has("primary")) mat.primary = obj.get("primary").toString();
        if (obj.has("secondary")) mat.secondary = obj.get("secondary").toString();
        if (obj.has("requiredTools")) mat.requiredTools = obj.get("requiredTools").toString();

        if (obj.has("durability")) mat.durability = obj.get("durability").getAsString();
        if (obj.has("integrity")) mat.integrity = obj.get("integrity").getAsString();
        if (obj.has("damage")) mat.damage = obj.get("damage").getAsString();
        if (obj.has("attackSpeed")) mat.attackSpeed = obj.get("attackSpeed").getAsString();
        if (obj.has("magicCapacity")) mat.magicCapacity = obj.get("magicCapacity").getAsString();

        if (obj.has("tinkering") && obj.get("tinkering").isJsonObject()) {
            JsonObject tink = obj.getAsJsonObject("tinkering");
            if (tink.has("durability")) mat.durability = tink.get("durability").getAsString();
            if (tink.has("integrity")) mat.integrity = tink.get("integrity").getAsString();
            if (tink.has("damage")) mat.damage = tink.get("damage").getAsString();
            if (tink.has("attackSpeed")) mat.attackSpeed = tink.get("attackSpeed").getAsString();
        }
    }
}
