package com.hotel.ui;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** The app logo: a hotel icon on a rounded gradient square. */
public class LogoMark extends AccessibleComponent {

    private final int size;
    private final Icon icon;

    public LogoMark(int size) {
        this.size = size;
        this.icon = Icons.get("hotel", size / 2 + 2, Color.WHITE);
        setPreferredSize(new Dimension(size, size));
        getAccessibleContext().setAccessibleName("Hotel logo");
    }

    /** The logo drawn at several sizes, for the window / taskbar icon. */
    public static java.util.List<java.awt.Image> windowIcons() {
        java.util.List<java.awt.Image> images = new java.util.ArrayList<>();
        for (int size : new int[]{16, 24, 32, 48, 64}) {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size,
                    java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            LogoMark mark = new LogoMark(size);
            mark.setSize(size, size);
            mark.paint(g);
            g.dispose();
            images.add(img);
        }
        return images;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int y = (getHeight() - size) / 2;
        g2.setPaint(new GradientPaint(0, y, Palette.PRIMARY, size, y + size, Palette.CYAN));
        g2.fillRoundRect(0, y, size, size, size / 3, size / 3);
        icon.paintIcon(this, g2, (size - icon.getIconWidth()) / 2, y + (size - icon.getIconHeight()) / 2);
        g2.dispose();
    }
}
