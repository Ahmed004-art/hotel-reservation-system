package com.hotel.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

/** Animated ring chart showing a percentage (used for room occupancy). */
public class DonutChart extends AccessibleComponent {

    private float value;      // target 0..1
    private float progress;   // animation 0..1
    private String caption = "";

    public DonutChart() {
        setPreferredSize(new Dimension(190, 190));
        getAccessibleContext().setAccessibleName("Occupancy chart");
    }

    public void setValue(float value, String caption) {
        this.value = Math.max(0, Math.min(1, value));
        this.caption = caption;
        getAccessibleContext().setAccessibleDescription(Math.round(this.value * 100) + "% " + caption);
        Animator.animate(1200, p -> {
            progress = p;
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int stroke = 18;
        int size = Math.min(getWidth(), getHeight()) - stroke - 4;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Palette.border());
        g2.draw(new Arc2D.Float(x, y, size, size, 0, 360, Arc2D.OPEN));

        float sweep = -360f * value * progress;
        if (sweep != 0) {
            g2.setPaint(new GradientPaint(x, y, Palette.PRIMARY, x + size, y + size, Palette.CYAN));
            g2.draw(new Arc2D.Float(x, y, size, size, 90, sweep, Arc2D.OPEN));
        }

        String pct = Math.round(value * progress * 100) + "%";
        g2.setFont(Theme.font(Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Palette.text());
        int cy = getHeight() / 2;
        g2.drawString(pct, (getWidth() - fm.stringWidth(pct)) / 2, cy + fm.getAscent() / 2 - 8);
        g2.setFont(Theme.font(Font.PLAIN, -1));
        FontMetrics fm2 = g2.getFontMetrics();
        g2.setColor(Palette.muted());
        g2.drawString(caption, (getWidth() - fm2.stringWidth(caption)) / 2, cy + fm.getAscent() / 2 + 12);
        g2.dispose();
    }
}
