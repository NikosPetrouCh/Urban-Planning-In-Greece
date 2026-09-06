package gr.aueb.cf.urbanplanningingreece.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.ImageIO;

/**
 * Builds placeholder "photos" for seed/dummy buildings so the database
 * can serve images without relying on files on disk.
 */
public final class DummyImageFactory {

    private DummyImageFactory() {
    }

    public static byte[] createBuildingPhoto(String title, String cityName, String styleName) throws IOException {
        int width = 800;
        int height = 560;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Palette palette = Palette.fromStyle(styleName);

            GradientPaint sky = new GradientPaint(0, 0, palette.skyTop, 0, height, palette.skyBottom);
            g.setPaint(sky);
            g.fillRect(0, 0, width, height);

            g.setColor(palette.ground);
            g.fillRect(0, 400, width, 160);

            drawSkyline(g, palette, width);
            drawBanner(g, title, cityName, styleName, width, height, palette);
        } finally {
            g.dispose();
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private static void drawSkyline(Graphics2D g, Palette palette, int width) {
        int[] xs = {70, 230, 410, 560};
        int[] buildingWidths = {140, 150, 120, 170};
        int[] buildingHeights = {220, 280, 180, 250};

        for (int i = 0; i < xs.length; i++) {
            int x = xs[i];
            int w = buildingWidths[i];
            int h = buildingHeights[i];
            int y = 400 - h;

            g.setColor(palette.building);
            g.fillRoundRect(x, y, w, h, 8, 8);
            g.setColor(palette.buildingEdge);
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect(x, y, w, h, 8, 8);

            g.setColor(palette.window);
            int cols = 3 + (i % 2);
            int rows = Math.max(4, h / 45);
            int marginX = 18;
            int marginY = 24;
            int gapX = 12;
            int gapY = 14;
            int winW = Math.max(12, (w - (marginX * 2) - gapX * (cols - 1)) / cols);
            int winH = 16;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    int wx = x + marginX + col * (winW + gapX);
                    int wy = y + marginY + row * (winH + gapY);
                    if (wy + winH < 390) {
                        g.fillRoundRect(wx, wy, winW, winH, 3, 3);
                    }
                }
            }
        }
    }

    private static void drawBanner(Graphics2D g, String title, String cityName, String styleName,
                                   int width, int height, Palette palette) {
        g.setColor(new Color(15, 23, 42, 210));
        g.fillRect(0, height - 110, width, 110);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString(safe(title, "Building"), 32, height - 62);

        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        g.setColor(palette.accent);
        String subtitle = safe(cityName, "Greece") + "  ·  " + safe(styleName, "Architecture");
        g.drawString(subtitle, 32, height - 28);
    }

    private static String safe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private record Palette(Color skyTop, Color skyBottom, Color ground, Color building,
                           Color buildingEdge, Color window, Color accent) {
        static Palette fromStyle(String styleName) {
            String key = styleName == null ? "" : styleName.toLowerCase(Locale.ROOT);
            return switch (key) {
                case "ancient" -> new Palette(
                        new Color(255, 214, 153), new Color(232, 176, 106),
                        new Color(166, 124, 74), new Color(196, 154, 88),
                        new Color(92, 61, 30), new Color(255, 244, 214),
                        new Color(255, 213, 128));
                case "neoclassical" -> new Palette(
                        new Color(219, 234, 254), new Color(147, 197, 253),
                        new Color(148, 163, 184), new Color(241, 245, 249),
                        new Color(71, 85, 105), new Color(59, 130, 246),
                        new Color(191, 219, 254));
                case "modern" -> new Palette(
                        new Color(226, 232, 240), new Color(148, 163, 184),
                        new Color(71, 85, 105), new Color(51, 65, 85),
                        new Color(15, 23, 42), new Color(226, 232, 240),
                        new Color(125, 211, 252));
                case "futuristic" -> new Palette(
                        new Color(15, 23, 42), new Color(49, 46, 129),
                        new Color(15, 118, 110), new Color(14, 116, 144),
                        new Color(45, 212, 191), new Color(165, 243, 252),
                        new Color(94, 234, 212));
                default -> new Palette(
                        new Color(199, 210, 254), new Color(99, 102, 241),
                        new Color(67, 56, 202), new Color(79, 70, 229),
                        new Color(30, 27, 75), new Color(224, 231, 255),
                        new Color(196, 181, 253));
            };
        }
    }
}
