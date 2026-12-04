package com.hotel.view;

import com.hotel.ui.Animator;
import com.hotel.ui.Icons;
import com.hotel.ui.LogoMark;
import com.hotel.ui.Palette;
import com.hotel.ui.StyledLabel;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;

/**
 * Left half of the login window: an animated gradient with slowly floating glowing
 * "orbs" and the app's name and features, which fade and slide in when the window opens.
 */
public class BrandPanel extends JPanel {

    private static final Color TEXT = new Color(0xE0E7FF);

    private final Timer floatTimer;
    private float time;
    private float intro;

    public BrandPanel() {
        super(new BorderLayout());
        setBorder(new EmptyBorder(56, 56, 44, 56));

        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.add(new LogoMark(52), BorderLayout.WEST);
        JPanel name = new JPanel(new GridLayout(2, 1));
        name.setOpaque(false);
        name.add(new StyledLabel("Serene Stay", StyledLabel.Style.TITLE, Color.WHITE));
        name.add(new StyledLabel("Hotel Reservation System", StyledLabel.Style.MUTED, TEXT));
        top.add(name, BorderLayout.CENTER);

        JPanel headline = new JPanel(new GridLayout(2, 1, 0, 0));
        headline.setOpaque(false);
        headline.add(new StyledLabel("Every guest, room and", StyledLabel.Style.DISPLAY, Color.WHITE));
        headline.add(new StyledLabel("booking in one place.", StyledLabel.Style.DISPLAY, Color.WHITE));
        JPanel features = new JPanel(new GridLayout(3, 1, 0, 14));
        features.setOpaque(false);
        features.add(feature("Live room availability and occupancy"));
        features.add(feature("Bookings, check-in, check-out and receipts"));
        features.add(feature("Accessible: keyboard shortcuts, dark mode, large text"));
        JPanel middle = new JPanel(new BorderLayout(0, 34));
        middle.setOpaque(false);
        middle.setBorder(new EmptyBorder(70, 0, 0, 0));
        middle.add(headline, BorderLayout.NORTH);
        middle.add(features, BorderLayout.CENTER);
        JPanel middleHolder = new JPanel(new BorderLayout());
        middleHolder.setOpaque(false);
        middleHolder.add(middle, BorderLayout.NORTH);

        StyledLabel foot = new StyledLabel("Open source (MIT) · PROG209 Event Driven Programming",
                StyledLabel.Style.SMALL, new Color(0xA5B4FC));

        add(top, BorderLayout.NORTH);
        add(middleHolder, BorderLayout.CENTER);
        add(foot, BorderLayout.SOUTH);
        getAccessibleContext().setAccessibleName("Serene Stay Hotel Reservation System");

        floatTimer = new Timer(33, e -> {
            time += 0.012f; // slow, subtle drift
            repaint();
        });
    }

    private static StyledLabel feature(String text) {
        StyledLabel label = new StyledLabel(text, Icons.get("check-circle", 18, new Color(0x67E8F9)), StyledLabel.Style.BODY);
        label.setFixedColor(TEXT);
        return label;
    }

    // Start / stop the background animation when the panel is shown / removed (saves CPU)
    @Override
    public void addNotify() {
        super.addNotify();
        floatTimer.start();
        Animator.animate(900, p -> {
            intro = p;
            repaint();
        });
    }

    @Override
    public void removeNotify() {
        floatTimer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(0x1E1B4B), w, h, new Color(0x312E81)));
        g2.fillRect(0, 0, w, h);

        orb(g2, w * 0.85f + (float) Math.sin(time * 0.6) * 40, h * 0.18f + (float) Math.cos(time * 0.5) * 30, w * 0.55f, Palette.PURPLE);
        orb(g2, w * 0.10f + (float) Math.cos(time * 0.4) * 50, h * 0.85f + (float) Math.sin(time * 0.7) * 30, w * 0.60f, Palette.CYAN);
        orb(g2, w * 0.55f + (float) Math.sin(time * 0.3) * 60, h * 0.55f + (float) Math.cos(time * 0.45) * 40, w * 0.35f, Palette.PINK);
        g2.dispose();
    }

    private static void orb(Graphics2D g2, float cx, float cy, float radius, Color c) {
        g2.setPaint(new RadialGradientPaint(cx, cy, radius, new float[]{0f, 1f},
                new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), 110), new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
        g2.fillOval(Math.round(cx - radius), Math.round(cy - radius), Math.round(radius * 2), Math.round(radius * 2));
    }

    /** Intro animation: the text fades in while sliding up. */
    @Override
    protected void paintChildren(Graphics g) {
        if (intro >= 1f) {
            super.paintChildren(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, intro)));
        g2.translate(0, Math.round((1 - intro) * 30));
        super.paintChildren(g2);
        g2.dispose();
    }
}
