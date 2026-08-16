package com.tinkerstweaks;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

public class PaletteInspector {
    public static void main(String[] args) throws Exception {
        BufferedImage ingot = ImageIO.read(new File("C:/TetraTinkersTweaks/exported_textures/alumite_ingot.png"));
        Map<Integer, Integer> counts = new HashMap<>();
        for (int y = 0; y < ingot.getHeight(); y++) {
            for (int x = 0; x < ingot.getWidth(); x++) {
                int argb = ingot.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a > 20) {
                    counts.put(argb, counts.getOrDefault(argb, 0) + 1);
                }
            }
        }
        List<Map.Entry<Integer, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((e1, e2) -> {
            int c1 = e1.getKey();
            int c2 = e2.getKey();
            double lum1 = 0.299 * ((c1 >> 16) & 0xFF) + 0.587 * ((c1 >> 8) & 0xFF) + 0.114 * (c1 & 0xFF);
            double lum2 = 0.299 * ((c2 >> 16) & 0xFF) + 0.587 * ((c2 >> 8) & 0xFF) + 0.114 * (c2 & 0xFF);
            return Double.compare(lum1, lum2);
        });
        System.out.println("Alumite Ingot Palette (darkest to lightest):");
        for (var entry : list) {
            int c = entry.getKey();
            System.out.printf("ARGB: #%08X (R:%d, G:%d, B:%d, A:%d) count=%d%n",
                c, (c>>16)&0xFF, (c>>8)&0xFF, c&0xFF, (c>>24)&0xFF, entry.getValue());
        }
    }
}
