package com.hotel.ui;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Dashboard statistic tile (INHERITANCE from RoundedPanel).
 * The number "counts up" when it changes and the card lifts when the mouse hovers over it.
 * Overrides {@link #paintDecoration} (POLYMORPHISM) to draw a coloured accent strip.
 */
public class StatCard extends RoundedPanel {

    private final StyledLabel valueLabel = new StyledLabel("0", StyledLabel.Style.DISPLAY);
    private final StyledLabel footLabel = new StyledLabel(" ", StyledLabel.Style.SMALL);
    private final Color accent;
    private final String title;
    private double shown;

    public StatCard(String title, String iconName, Color accent) {
        super(new BorderLayout(16, 0));
        this.title = title;
        this.accent = accent;
        setPadding(20, 20, 18, 20);

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 2));
        text.setOpaque(false);
        text.add(new StyledLabel(title.toUpperCase(), StyledLabel.Style.CAPTION));
        text.add(valueLabel);
        text.add(footLabel);

        add(new IconBadge(iconName, accent, 52), BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName(title);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateElevation(2.6f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateElevation(1f);
            }
        });
    }

    /** Animates the number from its current value to {@code target}. */
    public void setValue(double target, boolean money, String footnote) {
        double from = shown;
        Animator.animate(1100, p -> {
            shown = from + (target - from) * p;
            valueLabel.setText(money ? String.format("SLE %,.0f", shown) : String.format("%,d", Math.round(shown)));
        });
        footLabel.setText(footnote);
        String finalText = money ? String.format("SLE %,.0f", target) : String.format("%,d", Math.round(target));
        getAccessibleContext().setAccessibleDescription(title + ": " + finalText + ". " + footnote);
    }

    @Override
    protected void paintDecoration(Graphics2D g2, int x, int y, int w, int h) {
        g2.setClip(new RoundRectangle2D.Float(x, y, w, h, getArc(), getArc()));
        g2.setPaint(new GradientPaint(x, y, accent, x + w, y, Animator.withAlpha(accent, 0)));
        g2.fillRect(x, y, w, 4);
        g2.setClip(null);
    }
}
