package com.hotel.ui;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * A "card": rounded corners, soft drop shadow and a thin border (INHERITANCE from JPanel).
 * Overrides {@link #paintComponent(Graphics)} (POLYMORPHISM). Subclasses can override
 * {@link #getCardColor()} or {@link #paintDecoration} to customise it further.
 * The shadow can be animated with {@link #animateElevation(float)} for a hover "lift".
 */
public class RoundedPanel extends JPanel {

    public static final int SHADOW = 6;

    private int arc = 20;
    private float elevation = 1f;
    private Timer elevationAnim;

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setPadding(18, 20, 20, 20);
    }

    public RoundedPanel() {
        this(new BorderLayout());
    }

    public final void setPadding(int top, int left, int bottom, int right) {
        setBorder(new EmptyBorder(SHADOW + top, SHADOW + left, SHADOW + bottom, SHADOW + right));
    }

    public int getArc() {
        return arc;
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    /** Smoothly changes the shadow depth (1 = resting, 2-3 = lifted). */
    public void animateElevation(float target) {
        if (elevationAnim != null) {
            elevationAnim.stop();
        }
        float from = elevation;
        elevationAnim = Animator.animate(220, p -> {
            elevation = Animator.lerp(from, target, p);
            repaint();
        });
    }

    protected Color getCardColor() {
        return Palette.card();
    }

    /** Hook for subclasses to draw extra decoration inside the card area. */
    protected void paintDecoration(Graphics2D g2, int x, int y, int w, int h) {
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int s = SHADOW;
        int lift = Math.round((elevation - 1f) * 1.5f);

        // soft shadow: several transparent layers that get wider and fainter
        int strength = Palette.dark() ? 14 : 7;
        for (int i = 0; i < s; i++) {
            int alpha = Math.round(strength * elevation * (s - i) / s);
            g2.setColor(new Color(15, 23, 42, Math.min(255, alpha)));
            g2.fillRoundRect(s - i, s - i + 2, w - 2 * (s - i), h - 2 * (s - i), arc + i * 2, arc + i * 2);
        }

        g2.setColor(getCardColor());
        g2.fillRoundRect(s, s - lift, w - 2 * s, h - 2 * s, arc, arc);
        g2.setColor(Palette.border());
        g2.drawRoundRect(s, s - lift, w - 2 * s - 1, h - 2 * s - 1, arc, arc);

        paintDecoration(g2, s, s - lift, w - 2 * s, h - 2 * s);
        g2.dispose();
    }
}
