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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Horizontal bar chart whose bars grow in with a staggered animation. */
public class BarChart extends AccessibleComponent {

    public record Bar(String label, double value, Color color) {
    }

    private static final int ROW = 46;

    private final List<Bar> bars = new ArrayList<>();
    private final Function<Double, String> formatter;
    private float progress;

    public BarChart(Function<Double, String> formatter) {
        this.formatter = formatter;
        getAccessibleContext().setAccessibleName("Bar chart");
    }

    public void setData(List<Bar> data) {
        bars.clear();
        bars.addAll(data);
        StringBuilder desc = new StringBuilder();
        for (Bar b : data) {
            desc.append(b.label()).append(' ').append(formatter.apply(b.value())).append(". ");
        }
        getAccessibleContext().setAccessibleDescription(desc.toString());
        revalidate();
        Animator.animate(1300, p -> {
            progress = p;
            repaint();
        });
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, Math.max(1, bars.size()) * ROW);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double max = bars.stream().mapToDouble(Bar::value).max().orElse(1);
        if (max <= 0) {
            max = 1;
        }
        Font labelFont = Theme.font(Font.BOLD, -1);
        Font valueFont = Theme.font(Font.PLAIN, -1);
        int width = getWidth();

        for (int i = 0; i < bars.size(); i++) {
            Bar bar = bars.get(i);
            int y = i * ROW;
            // each bar starts a little later than the one above it
            float local = Math.max(0, Math.min(1, progress * 1.4f - i * 0.12f));

            g2.setFont(labelFont);
            g2.setColor(Palette.text());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(bar.label(), 0, y + fm.getAscent());

            String value = formatter.apply(bar.value() * local);
            g2.setFont(valueFont);
            g2.setColor(Palette.muted());
            FontMetrics vm = g2.getFontMetrics();
            g2.drawString(value, width - vm.stringWidth(value), y + vm.getAscent());

            int barY = y + fm.getHeight() + 6;
            g2.setColor(Palette.border());
            g2.fillRoundRect(0, barY, width, 10, 10, 10);
            int filled = (int) Math.round(width * (bar.value() / max) * local);
            if (filled > 0) {
                g2.setPaint(new GradientPaint(0, 0, bar.color(), width, 0, Animator.blend(bar.color(), Palette.PURPLE, 0.45f)));
                g2.fillRoundRect(0, barY, Math.max(filled, 10), 10, 10, 10);
            }
        }
        g2.dispose();
    }
}
