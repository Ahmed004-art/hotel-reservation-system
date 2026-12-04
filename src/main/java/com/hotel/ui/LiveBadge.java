package com.hotel.ui;

import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * "Live" indicator in the header: a green dot that sends out a pulsing ring (like a radar
 * ping) to show the app is connected to the cloud database. Turns red when offline.
 */
public class LiveBadge extends AccessibleComponent {

    private final Timer pulse;
    private boolean online = true;
    private final long start = System.nanoTime();

    public LiveBadge() {
        setPreferredSize(new Dimension(150, 34));
        getAccessibleContext().setAccessibleName("Database status: live");
        pulse = new Timer(30, e -> repaint());
    }

    public void setOnline(boolean online) {
        this.online = online;
        getAccessibleContext().setAccessibleName("Database status: " + (online ? "live" : "offline"));
        repaint();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        pulse.start();
    }

    @Override
    public void removeNotify() {
        pulse.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color c = online ? Palette.SUCCESS : Palette.DANGER;
        int h = getHeight();

        g2.setColor(Palette.soft(c));
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);

        // radar ping: ring grows and fades every 1.4 seconds
        float t = ((System.nanoTime() - start) / 1_000_000f % 1400f) / 1400f;
        int cx = 18;
        int cy = h / 2;
        float r = 4 + 9 * t;
        g2.setColor(Animator.withAlpha(c, Math.round(160 * (1 - t))));
        g2.fillOval(Math.round(cx - r), Math.round(cy - r), Math.round(r * 2), Math.round(r * 2));
        g2.setColor(c);
        g2.fillOval(cx - 4, cy - 4, 8, 8);

        String text = online ? "Live · Supabase" : "Offline";
        g2.setFont(Theme.font(Font.BOLD, -1));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Palette.onSoft(c));
        g2.drawString(text, 32, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.font(Font.BOLD, -1));
        return new Dimension(fm.stringWidth("Live · Supabase") + 46, 34);
    }
}
