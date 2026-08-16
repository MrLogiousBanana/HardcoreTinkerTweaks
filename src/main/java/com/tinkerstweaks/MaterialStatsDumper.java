package com.tinkerstweaks;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class MaterialStatsDumper {

    public static class MatInfo {
        String name;
        int durability;
        double speed;
        double attack;
        String tier = "unknown";
        List<String> traits = new ArrayList<>();
    }

    public static void main(String[] args) throws Exception {
        Map<String, MatInfo> materials = new TreeMap<>();

        String tcJar = "C:/TetraTinkersTweaks/libs/TConstruct-1.20.1-3.11.2.166.jar";
        try (ZipFile zip = new ZipFile(tcJar)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();

                if (name.startsWith("data/tconstruct/tinkering/materials/stats/") && name.endsWith(".json")) {
                    String mat = name.substring("data/tconstruct/tinkering/materials/stats/".length(), name.length() - 5);
                    String content = readZipEntry(zip, entry);
                    if (content.contains("tconstruct:head")) {
                        MatInfo info = materials.computeIfAbsent(mat, k -> new MatInfo());
                        info.name = mat;
                        info.durability = parseInt(content, "durability", 0);
                        info.speed = parseDouble(content, "mining_speed", 0.0);
                        info.attack = parseDouble(content, "melee_attack", 0.0);
                        info.tier = parseString(content, "tier", "unknown");
                    }
                }

                if (name.startsWith("data/tconstruct/tinkering/materials/traits/") && name.endsWith(".json")) {
                    String mat = name.substring("data/tconstruct/tinkering/materials/traits/".length(), name.length() - 5);
                    String content = readZipEntry(zip, entry);
                    MatInfo info = materials.computeIfAbsent(mat, k -> new MatInfo());
                    info.name = mat;
                    Pattern p = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
                    Matcher m = p.matcher(content);
                    while (m.find()) {
                        info.traits.add(m.group(1).replace("tconstruct:", ""));
                    }
                }
            }
        }

        // Add Alumite
        MatInfo alumite = new MatInfo();
        alumite.name = "alumite";
        alumite.durability = 1000;
        alumite.speed = 8.0;
        alumite.attack = 3.0;
        alumite.tier = "minecraft:diamond";
        alumite.traits = List.of("dense", "sharp");
        materials.put("alumite", alumite);

        // Banned set
        Set<String> banned = Set.of("livingrock", "whitestone", "seared_stone", "scorched_stone");

        System.out.println("------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-18s | %-24s | %-10s | %-6s | %-6s | %s%n", "Material", "Tier", "Durability", "Speed", "Damage", "Traits");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        for (MatInfo info : materials.values()) {
            if (banned.contains(info.name) || info.speed == 0) continue;
            System.out.printf("%-18s | %-24s | %-10d | %-6.1f | %-6.1f | %s%n",
                    info.name, info.tier, info.durability, info.speed, info.attack, String.join(", ", info.traits));
        }
        System.out.println("------------------------------------------------------------------------------------------------------------------");
    }

    private static String readZipEntry(ZipFile zip, ZipEntry entry) throws Exception {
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

    private static String parseString(String json, String key, String def) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return m.find() ? m.group(1) : def;
    }
}
