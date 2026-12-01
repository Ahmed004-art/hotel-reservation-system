package com.hotel.view.components;

import com.hotel.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Rounded dashboard tile (INHERITANCE from JPanel, overrides paintComponent). */
public class StatCard extends JPanel {

    private final Color accent;
    private final JLabel valueLabel = new JLabel("-", SwingConstants.CENTER);
    private final String title;

    public StatCard(String title, Color accent) {
        super(new BorderLayout());
        this.title = title;
        this.accent = accent;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setForeground(Color.WHITE);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 30f));
        valueLabel.setForeground(Color.WHITE);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName(title);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
        getAccessibleContext().setAccessibleDescription(title + ": " + value);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.isHighContrast() ? Theme.HC_BACKGROUND : accent);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        if (Theme.isHighContrast()) {
            g2.setColor(Theme.HC_FOREGROUND);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
