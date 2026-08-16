package com.tinkerstweaks;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class MaterialTableGenerator {

    public static class MatData {
        String id;
        String nameRu;
        int tierLevel;
        String targetTierName;
        int durability;
        double speed;
        double attack;
        List<String> traits = new ArrayList<>();
    }

    public static void main(String[] args) throws Exception {
        Map<String, MatData> materials = new HashMap<>();

        // 1. Read all stats from TC jar
        String tcJar = "C:/TetraTinkersTweaks/libs/TConstruct-1.20.1-3.11.2.166.jar";
        try (ZipFile zip = new ZipFile(tcJar)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();

                if (name.startsWith("data/tconstruct/tinkering/materials/stats/") && name.endsWith(".json")) {
                    String mat = name.substring("data/tconstruct/tinkering/materials/stats/".length(), name.length() - 5);
                    String content = readZip(zip, entry);
                    if (content.contains("\"tconstruct:head\"")) {
                        MatData data = materials.computeIfAbsent(mat, k -> new MatData());
                        data.id = mat;
                        // parse head stats block
                        int headIdx = content.indexOf("\"tconstruct:head\"");
                        int nextObj = content.indexOf("}", headIdx);
                        String headBlock = content.substring(headIdx, nextObj + 1);

                        data.durability = parseInt(headBlock, "durability", 0);
                        data.speed = parseDouble(headBlock, "mining_speed", 0.0);
                        data.attack = parseDouble(headBlock, "melee_attack", 0.0);
                    }
                }

                if (name.startsWith("data/tconstruct/tinkering/materials/traits/") && name.endsWith(".json")) {
                    String mat = name.substring("data/tconstruct/tinkering/materials/traits/".length(), name.length() - 5);
                    String content = readZip(zip, entry);
                    MatData data = materials.computeIfAbsent(mat, k -> new MatData());
                    data.id = mat;
                    Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"").matcher(content);
                    while (m.find()) {
                        data.traits.add(m.group(1).replace("tconstruct:", ""));
                    }
                }
            }
        }

        // Add custom materials
        MatData alumite = new MatData();
        alumite.id = "alumite";
        alumite.durability = 1000;
        alumite.speed = 8.0;
        alumite.attack = 3.0;
        alumite.traits = List.of("dense", "sharp");
        materials.put("alumite", alumite);

        MatData rock = new MatData();
        rock.id = "rock";
        rock.durability = 130;
        rock.speed = 4.0;
        rock.attack = 1.0;
        rock.traits = List.of("stonebound");
        materials.put("rock", rock);

        // Assign Tiers based on PRESET_TIERS
        // Tier 0: Flint Level
        setTier(materials, "flint", 0, "Кремень / Flint", "Кремень");
        setTier(materials, "rock", 0, "Кремень / Flint", "Булыжник (Rock)");

        // Tier 1: Copper Level
        setTier(materials, "copper", 1, "Медь / Copper", "Медь");
        setTier(materials, "lead", 1, "Медь / Copper", "Свинец");
        setTier(materials, "rose_gold", 1, "Медь / Copper", "Розовое золото");
        setTier(materials, "andesite_alloy", 1, "Медь / Copper", "Андезитовый сплав");
        setTier(materials, "cloggrum", 1, "Медь / Copper", "Клоггрум");

        // Tier 2: Iron Level
        setTier(materials, "iron", 2, "Железо / Iron", "Железо");
        setTier(materials, "silver", 2, "Железо / Iron", "Серебро");
        setTier(materials, "steeleaf", 2, "Железо / Iron", "Сталелист");
        setTier(materials, "ironwood", 2, "Железо / Iron", "Железное дерево");
        setTier(materials, "pewter", 2, "Железо / Iron", "Пьютер");
        setTier(materials, "pig_iron", 2, "Железо / Iron", "Свинское железо");
        setTier(materials, "constantan", 2, "Железо / Iron", "Константан");
        setTier(materials, "slimesteel", 2, "Железо / Iron", "Слизесталь");
        setTier(materials, "manasteel", 2, "Железо / Iron", "Манасталь");
        setTier(materials, "brass", 2, "Железо / Iron", "Латунь (Brass)");
        setTier(materials, "zinc", 2, "Железо / Iron", "Цинк");
        setTier(materials, "aluminum", 2, "Железо / Iron", "Алюминий");
        setTier(materials, "hematite", 2, "Железо / Iron", "Гематит");

        // Tier 3: Bronze Level
        setTier(materials, "bronze", 3, "Бронза / Bronze", "Бронза");
        setTier(materials, "amethyst_bronze", 3, "Бронза / Bronze", "Аметистовая бронза");
        setTier(materials, "electrum", 3, "Бронза / Bronze", "Электрум");
        setTier(materials, "osmium", 3, "Бронза / Bronze", "Осмий");
        setTier(materials, "knightmetal", 3, "Бронза / Bronze", "Рыцарский металл");
        setTier(materials, "invar", 3, "Бронза / Bronze", "Инвар");
        setTier(materials, "elementium", 3, "Бронза / Bronze", "Элементий");
        setTier(materials, "source_gem", 3, "Бронза / Bronze", "Самоцвет истока");

        // Tier 4: Alumite Level
        setTier(materials, "alumite", 4, "Алюмит / Alumite", "Алюмит");
        setTier(materials, "steel", 4, "Алюмит / Alumite", "Сталь");
        setTier(materials, "fiery", 4, "Алюмит / Alumite", "Огненный металл");
        setTier(materials, "necronium", 4, "Алюмит / Alumite", "Некроний");
        setTier(materials, "terrasteel", 4, "Алюмит / Alumite", "Террасталь");
        setTier(materials, "refined_obsidian", 4, "Алюмит / Alumite", "Очищенный обсидиан");
        setTier(materials, "refined_glowstone", 4, "Алюмит / Alumite", "Очищенный светокамень");

        // Tier 5: Cobalt Level
        setTier(materials, "cobalt", 5, "Кобальт / Cobalt", "Кобальт");
        setTier(materials, "hepatizon", 5, "Кобальт / Cobalt", "Гепатизон");
        setTier(materials, "draconium", 5, "Кобальт / Cobalt", "Драконий");
        setTier(materials, "ignitium", 5, "Кобальт / Cobalt", "Игнитиум");

        // Tier 6: Netherite Level
        setTier(materials, "manyullyn", 6, "Незерит / Netherite", "Мануллин");
        setTier(materials, "ancient", 6, "Незерит / Netherite", "Древний обломок (Ancient)");
        setTier(materials, "cinderslime", 6, "Незерит / Netherite", "Пепельная слизь");
        setTier(materials, "queens_slime", 6, "Незерит / Netherite", "Королевская слизь");
        setTier(materials, "awakened_draconium", 6, "Незерит / Netherite", "Пробужденный драконий");

        List<MatData> list = new ArrayList<>(materials.values());
        list.removeIf(m -> m.targetTierName == null || m.speed <= 0);
        list.sort(Comparator.comparingInt((MatData m) -> m.tierLevel).thenComparing(m -> m.id));

        for (MatData m : list) {
            System.out.printf("| %d | %-20s | %-22s | %10d | %5.1f | %5.1f | %-45s |%n",
                    m.tierLevel, m.targetTierName, m.nameRu, m.durability, m.speed, m.attack, String.join(", ", m.traits));
        }
    }

    private static void setTier(Map<String, MatData> map, String id, int level, String tierName, String ruName) {
        MatData d = map.computeIfAbsent(id, k -> new MatData());
        d.id = id;
        d.tierLevel = level;
        d.targetTierName = tierName;
        d.nameRu = ruName;
    }

    private static String readZip(ZipFile zip, ZipEntry entry) throws Exception {
        try (InputStream is = zip.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append("\n");
            return sb.toString();
        }
    }

    private static int parseInt(String json, String key, int def) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9]+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : def;
    }

    private static double parseDouble(String json, String key, double def) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9]+\\.?[0-9]*)").matcher(json);
        return m.find() ? Double.parseDouble(m.group(1)) : def;
    }
}
