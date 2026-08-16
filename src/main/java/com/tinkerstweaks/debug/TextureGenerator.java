package com.tinkerstweaks.debug;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TextureGenerator {

    public static void main(String[] args) throws IOException {
        File baseDir = new File("C:/TetraTinkersTweaks/src/main/resources/assets/tinkerstweaks/textures");
        File itemDir = new File(baseDir, "item");
        File blockDir = new File(baseDir, "block");
        File fluidDir = new File(baseDir, "fluid");
        itemDir.mkdirs();
        blockDir.mkdirs();
        fluidDir.mkdirs();

        generateIngot(new File(itemDir, "alumite_ingot.png"));
        generateNugget(new File(itemDir, "alumite_nugget.png"));
        generateBlock(new File(blockDir, "alumite_block.png"));
        generateBucket(new File(itemDir, "molten_alumite_bucket.png"));
        generateFluid(new File(fluidDir, "molten_alumite_still.png"));
        generateFluid(new File(fluidDir, "molten_alumite_flow.png"));
        generateCast(new File(itemDir, "tetra_blade_blank_cast.png"), 0);
        generateCast(new File(itemDir, "tetra_head_blank_cast.png"), 1);
        generateCast(new File(itemDir, "tetra_handle_blank_cast.png"), 2);

        System.out.println("All textures generated successfully!");
    }

    // Colors for Alumite
    // 0: transparent, 1: outline (dark purple), 2: shadow, 3: base mid, 4: light pink, 5: highlight white
    private static final int C_TRANS = 0x00000000;
    private static final int C_OUT = 0xFF431846;
    private static final int C_SHADOW = 0xFF7B3182;
    private static final int C_MID = 0xFFA649AC;
    private static final int C_LIGHT = 0xFFD870DE;
    private static final int C_HL = 0xFFF7BDFA;
    private static final int C_WHITE = 0xFFFFF5FF;

    private static void generateIngot(File out) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        // Standard vanilla/tinkers ingot pixel layout
        String[] map = {
            "................",
            "................",
            "................",
            ".....11111......",
            "....1555551.....",
            "...155444431....",
            "..15544333221...",
            "..15433222221...",
            ".154322222221...",
            ".15432222221....",
            ".1543222221.....",
            ".132222221......",
            "..1111111.......",
            "................",
            "................",
            "................"
        };
        drawMap(pixels, map);
        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void generateNugget(File out) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        String[] map = {
            "................",
            "................",
            "................",
            "................",
            "......111.......",
            ".....15551......",
            "....1544331.....",
            "...15443221.....",
            "...15432221.....",
            "....143221......",
            ".....1111.......",
            "................",
            "................",
            "................",
            "................",
            "................"
        };
        drawMap(pixels, map);
        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void generateBlock(File out) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        String[] map = {
            "5555555555555554",
            "5544444444444443",
            "5444433333333332",
            "5443333333333332",
            "5433334444333332",
            "5433344554433332",
            "5433445555443332",
            "5433455555543332",
            "5433455555543332",
            "5433445555443332",
            "5433344554433332",
            "5433334444333332",
            "5433333333333332",
            "5433333333333322",
            "5333333333333221",
            "4322222222222211"
        };
        drawMap(pixels, map);
        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void generateBucket(File out) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        // Iron bucket outline with molten pink liquid
        int B_OUT = 0xFF2A2A2A;
        int B_LIGHT = 0xFFE0E0E0;
        int B_MID = 0xFFB0B0B0;
        int B_DARK = 0xFF686868;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                pixels[y * 16 + x] = C_TRANS;
            }
        }
        String[] map = {
            "................",
            "................",
            "...BB......BB...",
            "..BMMB....BMMB..",
            "..BLMMBBBBMMDB..",
            "..BLMMLLLLMMDB..",
            "..BL554444MMDB..",
            "...B543322MDDB..",
            "...BL4322MDDB...",
            "...BL4322MDDB...",
            "....BL22MDDB....",
            "....BL22MDDB....",
            ".....BLMDDB.....",
            "......BBBB......",
            "................",
            "................"
        };
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char c = map[y].charAt(x);
                int color = switch (c) {
                    case 'B' -> B_OUT;
                    case 'L' -> B_LIGHT;
                    case 'M' -> B_MID;
                    case 'D' -> B_DARK;
                    case '5' -> C_HL;
                    case '4' -> C_LIGHT;
                    case '3' -> C_MID;
                    case '2' -> C_SHADOW;
                    case '1' -> C_OUT;
                    default -> C_TRANS;
                };
                pixels[y * 16 + x] = color;
            }
        }
        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void generateFluid(File out) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int noise = (int) (Math.sin(x * 0.8) * 20 + Math.cos(y * 0.8) * 20);
                int r = Math.min(255, Math.max(0, 216 + noise));
                int g = Math.min(255, Math.max(0, 112 + noise));
                int b = Math.min(255, Math.max(0, 222 + noise));
                pixels[y * 16 + x] = (0xFF << 24) | (r << 16) | (g << 8) | b;
            }
        }
        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void generateCast(File out, int type) throws IOException {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = new int[256];
        // Gold cast color
        int G_OUT = 0xFF5C3C00;
        int G_SHADOW = 0xFF8A5A00;
        int G_MID = 0xFFC99414;
        int G_LIGHT = 0xFFFAC837;
        int G_HL = 0xFFFFF19E;

        // Base blank cast shape
        for (int y = 2; y <= 13; y++) {
            for (int x = 2; x <= 13; x++) {
                if (x == 2 || y == 2) pixels[y * 16 + x] = G_HL;
                else if (x == 13 || y == 13) pixels[y * 16 + x] = G_SHADOW;
                else pixels[y * 16 + x] = G_MID;
            }
        }
        // Carve slot according to type
        if (type == 0) { // Blade
            for (int i = 0; i < 7; i++) {
                pixels[(4 + i) * 16 + (11 - i)] = G_OUT;
                pixels[(5 + i) * 16 + (11 - i)] = 0xFF2B1C00;
            }
        } else if (type == 1) { // Head
            for (int i = 0; i < 5; i++) {
                pixels[(4 + i) * 16 + 5] = G_OUT;
                pixels[4 * 16 + (5 + i)] = G_OUT;
                pixels[(5 + i) * 16 + 6] = 0xFF2B1C00;
            }
        } else { // Handle
            for (int i = 0; i < 8; i++) {
                pixels[(4 + i) * 16 + (4 + i)] = G_OUT;
            }
        }

        img.setRGB(0, 0, 16, 16, pixels, 0, 16);
        ImageIO.write(img, "PNG", out);
    }

    private static void drawMap(int[] pixels, String[] map) {
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char c = map[y].charAt(x);
                int color = switch (c) {
                    case '5' -> C_WHITE;
                    case '4' -> C_HL;
                    case '3' -> C_LIGHT;
                    case '2' -> C_MID;
                    case '1' -> C_SHADOW;
                    default -> C_TRANS;
                };
                pixels[y * 16 + x] = color;
            }
        }
    }
}
