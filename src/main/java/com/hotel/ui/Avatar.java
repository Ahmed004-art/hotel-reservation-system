package com.hotel.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Round avatar showing a person's initials on a colourful gradient. */
public class Avatar extends AccessibleComponent {

    private static final Color[][] GRADIENTS = {
            {Palette.PRIMARY, Palette.PURPLE}, {Palette.CYAN, Palette.INFO}, {Palette.PINK, Palette.PURPLE},
            {Palette.SUCCESS, Palette.CYAN}, {Palette.WARNING, Palette.PINK}};

    private String initials = "";
    private Color[] colors = GRADIENTS[0];
    private final int size;

    public Avatar(String name, int size) {
        this.size = size;
        setName(name);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(getPreferredSize());
    }

    @Override
    public void setName(String name) {
        super.setName(name);
        initials = initialsOf(name);
        colors = GRADIENTS[Math.abs(name == null ? 0 : name.hashCode()) % GRADIENTS.length];
        getAccessibleContext().setAccessibleName("Avatar " + name);
        repaint();
    }

    public static String initialsOf(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int y = (getHeight() - size) / 2;
        g2.setPaint(new GradientPaint(0, y, colors[0], size, y + size, colors[1]));
        g2.fillOval(0, y, size, size);
        g2.setFont(Theme.font(Font.BOLD, size / 3f - 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(initials, (size - fm.stringWidth(initials)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
