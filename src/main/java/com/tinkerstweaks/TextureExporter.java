package com.tinkerstweaks;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class TextureExporter {

    public static void main(String[] args) {
        try {
            Path outDir = Paths.get("C:/TetraTinkersTweaks/exported_textures");
            Files.createDirectories(outDir);

            // 1. Copy our custom textures
            Path myItemTex = Paths.get("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures/item");
            Path myBlockTex = Paths.get("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures/block");

            Path myFluidTex = Paths.get("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures/fluid");

            Files.copy(myItemTex.resolve("alumite_ingot.png"), outDir.resolve("alumite_ingot.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(myItemTex.resolve("alumite_nugget.png"), outDir.resolve("alumite_nugget.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(myItemTex.resolve("molten_alumite_bucket.png"), outDir.resolve("molten_alumite_bucket.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(myBlockTex.resolve("alumite_block.png"), outDir.resolve("alumite_block.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(myFluidTex.resolve("molten_alumite_still.png"), outDir.resolve("molten_alumite_still.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(myFluidTex.resolve("molten_alumite_flow.png"), outDir.resolve("molten_alumite_flow.png"), StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Copied custom textures.");

            // 2. Extract vanilla textures from client jar
            String clientJarPath = "E:/ATLauncher/libraries/net/minecraft/client/1.20.1/client-1.20.1.jar";
            try (ZipFile clientZip = new ZipFile(new File(clientJarPath))) {
                extractEntry(clientZip, "assets/minecraft/textures/item/iron_ingot.png", outDir.resolve("iron_ingot.png"));
                extractEntry(clientZip, "assets/minecraft/textures/item/bucket.png", outDir.resolve("vanilla_bucket.png"));
                extractEntry(clientZip, "assets/minecraft/textures/item/lava_bucket.png", outDir.resolve("lava_bucket.png"));
            }
            System.out.println("Extracted vanilla textures.");

            // 3. Extract TConstruct textures
            String tcJarPath = "C:/TetraTinkersTweaks/libs/TConstruct-1.20.1-3.11.2.166.jar";
            try (ZipFile tcZip = new ZipFile(new File(tcJarPath))) {
                extractEntry(tcZip, "assets/tconstruct/textures/fluid/molten/ore/iron/still.png", outDir.resolve("tconstruct_molten_iron_still.png"));
                extractEntry(tcZip, "assets/tconstruct/textures/fluid/molten/ore/iron/flowing.png", outDir.resolve("tconstruct_molten_iron_flowing.png"));
                extractEntry(tcZip, "assets/tconstruct/textures/fluid/molten/still.png", outDir.resolve("tconstruct_molten_base_still.png"));
                extractEntry(tcZip, "assets/tconstruct/textures/fluid/molten/flowing.png", outDir.resolve("tconstruct_molten_base_flowing.png"));
            }
            System.out.println("Extracted TConstruct fluid textures.");

            // 4. Generate molten_iron_bucket.png (bucket filled with molten iron orange/golden-orange glow)
            generateMoltenIronBucket(outDir.resolve("vanilla_bucket.png"), outDir.resolve("molten_iron_bucket.png"));
            System.out.println("Generated molten_iron_bucket.png.");

            System.out.println("ALL TEXTURES EXPORTED SUCCESSFULLY!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void extractEntry(ZipFile zip, String entryName, Path dest) throws Exception {
        ZipEntry entry = zip.getEntry(entryName);
        if (entry != null) {
            try (InputStream in = zip.getInputStream(entry)) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Extracted: " + dest.getFileName());
            }
        } else {
            System.err.println("Entry not found: " + entryName);
        }
    }

    private static void generateMoltenIronBucket(Path bucketPath, Path dest) throws Exception {
        BufferedImage bucket = ImageIO.read(bucketPath.toFile());
        int w = bucket.getWidth();
        int h = bucket.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        // Standard liquid in bucket mask & molten iron color palette (fiery bright orange-red molten metal)
        int[][] liquidColors = new int[w][h];
        // Molten iron colors (bright incandescent orange/red):
        int cCore = 0xFFFF7A1A;  // #FF7A1A bright orange
        int cMid = 0xFFD94D0C;   // #D94D0C fiery reddish orange
        int cDark = 0xFFA62A00;  // #A62A00 dark molten red
        int cBright = 0xFFFFB347;// #FFB347 yellow-orange heat highlight

        // Fill bucket with base
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                result.setRGB(x, y, bucket.getRGB(x, y));
            }
        }

        // Fill fluid region inside bucket (pixels typically from y=5 to y=11, x=5 to x=10)
        int[][] fluidMask = {
            // x, y, color
            {6, 5, cBright}, {7, 5, cBright}, {8, 5, cCore}, {9, 5, cBright},
            {5, 6, cBright}, {6, 6, cCore}, {7, 6, cCore}, {8, 6, cMid}, {9, 6, cCore}, {10, 6, cMid},
            {5, 7, cCore}, {6, 7, cMid}, {7, 7, cCore}, {8, 7, cMid}, {9, 7, cDark}, {10, 7, cDark},
            {5, 8, cMid}, {6, 8, cMid}, {7, 8, cDark}, {8, 8, cDark}, {9, 8, cDark}, {10, 8, cDark},
            {6, 9, cDark}, {7, 9, cDark}, {8, 9, cDark}, {9, 9, cDark}
        };

        for (int[] p : fluidMask) {
            result.setRGB(p[0], p[1], p[2]);
        }

        ImageIO.write(result, "PNG", dest.toFile());
    }
}
