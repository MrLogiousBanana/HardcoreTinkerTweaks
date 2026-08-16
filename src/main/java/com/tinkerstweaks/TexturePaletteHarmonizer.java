package com.tinkerstweaks;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class TexturePaletteHarmonizer {

    // Palette extracted directly from user's custom ingot:
    private static final int C_SHINE   = 0xFFFFFFFF; // Specular shine
    private static final int C_LIGHT   = 0xFFF1E3F2; // Light surface
    private static final int C_BODY    = 0xFFE1C1E3; // Main body
    private static final int C_MID     = 0xFFCE9AD1; // Mid tone
    private static final int C_SHADOW  = 0xFFB86FBD; // Dark tone
    private static final int C_OUTLINE = 0xFF9D64A2; // Shadow outline
    private static final int C_DEEP    = 0xFF7A4380; // Deepest outline
    private static final int TRANS     = 0x00000000;

    public static void main(String[] args) {
        try {
            Path resItem = Paths.get("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures/item");
            Path resFluid = Paths.get("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures/fluid");
            Path exportDir = Paths.get("C:/TetraTinkersTweaks/exported_textures");

            // 1. Nugget (16x16)
            BufferedImage nugget = generateNugget();
            saveBoth(nugget, resItem.resolve("alumite_nugget.png"), exportDir.resolve("alumite_nugget.png"));

            // 2. Molten Alumite Bucket (16x16)
            BufferedImage bucket = generateAlumiteBucket(exportDir.resolve("vanilla_bucket.png"));
            saveBoth(bucket, resItem.resolve("molten_alumite_bucket.png"), exportDir.resolve("molten_alumite_bucket.png"));

            // 3. Fluid Still & Flow (16x16)
            BufferedImage still = generateFluidStill();
            BufferedImage flow = generateFluidFlow();
            saveBoth(still, resFluid.resolve("molten_alumite_still.png"), exportDir.resolve("molten_alumite_still.png"));
            saveBoth(flow, resFluid.resolve("molten_alumite_flow.png"), exportDir.resolve("molten_alumite_flow.png"));

            System.out.println("All textures harmonized to new alumite ingot palette successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void saveBoth(BufferedImage img, Path p1, Path p2) throws Exception {
        ImageIO.write(img, "PNG", p1.toFile());
        ImageIO.write(img, "PNG", p2.toFile());
    }

    private static BufferedImage generateNugget() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[][] map = {
            // Standard Minecraft nugget shape centered
            {6, 7, C_OUTLINE}, {7, 7, C_SHINE}, {8, 7, C_LIGHT}, {9, 7, C_OUTLINE},
            {5, 8, C_OUTLINE}, {6, 8, C_LIGHT}, {7, 8, C_BODY}, {8, 8, C_MID}, {9, 8, C_SHADOW}, {10, 8, C_OUTLINE},
            {5, 9, C_OUTLINE}, {6, 9, C_BODY}, {7, 9, C_MID}, {8, 9, C_SHADOW}, {9, 9, C_DEEP}, {10, 9, C_OUTLINE},
            {6, 10, C_OUTLINE}, {7, 10, C_SHADOW}, {8, 10, C_DEEP}, {9, 10, C_OUTLINE}
        };
        for (int[] p : map) {
            img.setRGB(p[0], p[1], p[2]);
        }
        return img;
    }

    private static BufferedImage generateAlumiteBucket(Path bucketPath) throws Exception {
        BufferedImage bucket = ImageIO.read(bucketPath.toFile());
        int w = bucket.getWidth();
        int h = bucket.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                result.setRGB(x, y, bucket.getRGB(x, y));
            }
        }

        int[][] fluidMask = {
            {6, 5, C_SHINE}, {7, 5, C_LIGHT}, {8, 5, C_LIGHT}, {9, 5, C_BODY},
            {5, 6, C_SHINE}, {6, 6, C_LIGHT}, {7, 6, C_BODY}, {8, 6, C_MID}, {9, 6, C_BODY}, {10, 6, C_SHADOW},
            {5, 7, C_LIGHT}, {6, 7, C_BODY}, {7, 7, C_BODY}, {8, 7, C_MID}, {9, 7, C_SHADOW}, {10, 7, C_DEEP},
            {5, 8, C_MID}, {6, 8, C_MID}, {7, 8, C_SHADOW}, {8, 8, C_SHADOW}, {9, 8, C_DEEP}, {10, 8, C_DEEP},
            {6, 9, C_SHADOW}, {7, 9, C_DEEP}, {8, 9, C_DEEP}, {9, 9, C_DEEP}
        };

        for (int[] p : fluidMask) {
            result.setRGB(p[0], p[1], p[2]);
        }

        return result;
    }

    private static BufferedImage generateFluidStill() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                int hash = (x * 7 + y * 13 + (x ^ y) * 3) & 0xF;
                if (hash == 0) img.setRGB(x, y, C_SHINE);
                else if (hash < 4) img.setRGB(x, y, C_LIGHT);
                else if (hash < 9) img.setRGB(x, y, C_BODY);
                else if (hash < 13) img.setRGB(x, y, C_MID);
                else img.setRGB(x, y, C_SHADOW);
            }
        }
        return img;
    }

    private static BufferedImage generateFluidFlow() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                int hash = ((x + y * 2) * 5 + (x ^ y)) & 0xF;
                if (hash == 0) img.setRGB(x, y, C_SHINE);
                else if (hash < 4) img.setRGB(x, y, C_LIGHT);
                else if (hash < 9) img.setRGB(x, y, C_BODY);
                else if (hash < 13) img.setRGB(x, y, C_MID);
                else img.setRGB(x, y, C_SHADOW);
            }
        }
        return img;
    }
}
