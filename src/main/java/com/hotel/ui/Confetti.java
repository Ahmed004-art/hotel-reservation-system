package com.hotel.ui;

import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Celebration effect: a burst of colourful confetti pieces with simple physics
 * (velocity, gravity, air drag, spin and fade). Played when a booking is created,
 * a guest is registered or a room is added. It sits in the window's layered pane
 * and removes itself when finished.
 */
public final class Confetti extends AccessibleComponent {

    private static final Color[] COLORS = {Palette.PRIMARY, Palette.PURPLE, Palette.PINK, Palette.CYAN,
            Palette.SUCCESS, Palette.WARNING};
    private static final int LIFE_MS = 3200;

    private final List<Piece> pieces = new ArrayList<>();
    private final long start = System.nanoTime();
    private Timer timer;
    private long lastStep;
    private java.awt.Rectangle lastBounds;

    private static final class Piece {
        float x, y, vx, vy, angle, spin, w, h;
        Color color;
        boolean circle;
    }

    private Confetti() {
        setOpaque(false);
    }

    /** Fires a confetti burst from the top-centre of the window that contains {@code anyComponent}. */
    public static void burst(Component anyComponent) {
        JRootPane root = SwingUtilities.getRootPane(anyComponent);
        if (root == null) {
            return;
        }
        JLayeredPane layer = root.getLayeredPane();
        Confetti c = new Confetti();
        c.setBounds(0, 0, layer.getWidth(), layer.getHeight());
        Random rnd = new Random();
        // two "confetti cannons" in the bottom corners fire up and inwards
        int w = layer.getWidth();
        int h = layer.getHeight();
        for (int i = 0; i < 220; i++) {
            Piece p = new Piece();
            boolean left = i % 2 == 0;
            p.x = left ? 40 : w - 40;
            p.y = h - 30;
            double base = left ? -62 : -118;   // degrees: up and towards the centre
            double dir = Math.toRadians(base + (rnd.nextDouble() - 0.5) * 34);
            float speed = 17 + rnd.nextFloat() * 15 * (h / 880f);
            p.vx = (float) Math.cos(dir) * speed;
            p.vy = (float) Math.sin(dir) * speed;
            p.angle = rnd.nextFloat() * 360;
            p.spin = (rnd.nextFloat() - 0.5f) * 22;
            p.w = 6 + rnd.nextFloat() * 6;
            p.h = 4 + rnd.nextFloat() * 4;
            p.color = COLORS[rnd.nextInt(COLORS.length)];
            p.circle = rnd.nextInt(4) == 0;
            c.pieces.add(p);
        }
        layer.add(c, JLayeredPane.DRAG_LAYER);
        c.timer = new Timer(15, e -> c.step(layer));
        c.timer.start();
    }

    private void step(JLayeredPane layer) {
        // time-based physics: the motion speed stays the same even if frames are skipped
        long now = System.nanoTime();
        float dt = lastStep == 0 ? 1f : Math.min(4f, (now - lastStep) / 16_666_666f);
        lastStep = now;
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (Piece p : pieces) {
            p.vy += 0.42f * dt;                                    // gravity
            float drag = (float) Math.pow(0.988, dt);              // air drag
            p.vx *= drag;
            p.vy *= drag;
            p.x += (p.vx + (float) Math.sin(p.angle * 0.05) * 0.8f) * dt; // + side-to-side flutter
            p.y += p.vy * dt;
            p.angle += p.spin * dt;
            minX = Math.min(minX, p.x);
            minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x);
            maxY = Math.max(maxY, p.y);
        }
        // repaint only the area the confetti covers (plus where it was last frame) - much faster
        java.awt.Rectangle now2 = new java.awt.Rectangle(Math.round(minX) - 14, Math.round(minY) - 14,
                Math.round(maxX - minX) + 28, Math.round(maxY - minY) + 28);
        repaint(lastBounds == null ? now2 : now2.union(lastBounds));
        lastBounds = now2;
        if (elapsed() > LIFE_MS) {
            timer.stop();
            layer.remove(this);
            layer.repaint();
        }
    }

    private long elapsed() {
        return (System.nanoTime() - start) / 1_000_000;
    }

    @Override
    public boolean contains(int x, int y) {
        return false; // never blocks mouse clicks
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float fade = Math.max(0f, Math.min(1f, (LIFE_MS - elapsed()) / 600f)); // fade out at the end
        for (Piece p : pieces) {
            Graphics2D pg = (Graphics2D) g2.create();
            pg.translate(p.x, p.y);
            pg.rotate(Math.toRadians(p.angle));
            // squash on one axis to fake a 3D "flutter"
            pg.scale(1, Math.abs(Math.cos(Math.toRadians(p.angle * 1.5))) * 0.8 + 0.2);
            pg.setColor(Animator.withAlpha(p.color, Math.round(255 * fade)));
            if (p.circle) {
                pg.fillOval(Math.round(-p.h / 2), Math.round(-p.h / 2), Math.round(p.h), Math.round(p.h));
            } else {
                pg.fillRect(Math.round(-p.w / 2), Math.round(-p.h / 2), Math.round(p.w), Math.round(p.h));
            }
            pg.dispose();
        }
        g2.dispose();
    }
}
