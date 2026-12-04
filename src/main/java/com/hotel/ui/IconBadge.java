package com.hotel.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** A rounded, softly tinted square with an icon in the middle (used on stat cards). */
public class IconBadge extends AccessibleComponent {

    private final Icon icon;
    private final Color accent;
    private final int size;

    public IconBadge(String iconName, Color accent, int size) {
        this.accent = accent;
        this.size = size;
        this.icon = Icons.dynamic(iconName, size / 2, () -> Palette.onSoft(accent));
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(getPreferredSize());
        setMaximumSize(getPreferredSize());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int y = (getHeight() - size) / 2;
        g2.setColor(Palette.soft(accent));
        g2.fillRoundRect(0, y, size, size, 14, 14);
        icon.paintIcon(this, g2, (size - icon.getIconWidth()) / 2, y + (size - icon.getIconHeight()) / 2);
        g2.dispose();
    }
}
