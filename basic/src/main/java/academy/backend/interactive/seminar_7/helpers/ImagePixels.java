package academy.backend.interactive.seminar_7.helpers;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public final class ImagePixels {

    private ImagePixels() {
    }

    public static int[] create(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics.setColor(new Color(0xF7F3E8));
        graphics.fillRect(0, 0, width, height);

        graphics.setColor(new Color(0x6B442D));
        graphics.fillPolygon(new int[]{13, 20, 43}, new int[]{38, 4, 28}, 3);
        graphics.fillPolygon(new int[]{57, 80, 87}, new int[]{28, 4, 38}, 3);
        graphics.fillOval(10, 20, 80, 75);

        graphics.setColor(new Color(0xD6A354));
        graphics.fillPolygon(new int[]{19, 22, 38}, new int[]{32, 12, 29}, 3);
        graphics.fillPolygon(new int[]{62, 78, 81}, new int[]{29, 12, 32}, 3);
        graphics.fillOval(14, 23, 72, 69);

        graphics.setColor(new Color(0xF0D090));
        graphics.fillOval(21, 48, 58, 39);
        graphics.fillOval(30, 29, 40, 27);

        graphics.setColor(new Color(0x171717));
        graphics.setStroke(new BasicStroke(4));
        graphics.drawLine(12, 39, 22, 42);
        graphics.drawLine(78, 42, 88, 39);
        graphics.fillRoundRect(18, 38, 31, 23, 7, 7);
        graphics.fillRoundRect(51, 38, 31, 23, 7, 7);
        graphics.fillRect(45, 44, 11, 5);

        graphics.setColor(new Color(0x657786));
        graphics.setStroke(new BasicStroke(2));
        graphics.drawLine(23, 43, 33, 43);
        graphics.drawLine(56, 43, 66, 43);

        graphics.setColor(new Color(0x171717));
        graphics.fillRoundRect(43, 61, 14, 10, 5, 5);
        graphics.setStroke(new BasicStroke(2));
        graphics.drawLine(50, 70, 50, 75);
        graphics.drawArc(38, 67, 13, 14, 190, 90);
        graphics.drawArc(49, 67, 13, 14, 260, 90);

        graphics.dispose();
        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);
        return pixels;
    }
}
