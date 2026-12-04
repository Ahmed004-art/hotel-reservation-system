package com.hotel.ui;

import com.hotel.db.DBConnection;

import javax.swing.JComponent;
import javax.swing.JWindow;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Animated start-up screen shown before the login window.
 *
 * While it plays, it REALLY opens the Supabase connection in the background (SwingWorker),
 * so the progress bar reflects actual work and login is instant afterwards.
 *
 * Animations (kept deliberately calm): window fade-in / fade-out, logo, title and tagline fading in
 * one after another, and a thin progress bar.
 */
public class SplashScreen extends JWindow {

    private static final int W = 560;
    private static final int H = 360;
    private static final String TITLE = "Serene Stay";
    private static final int MIN_SHOW_MS = 1700;

    private final long start = System.nanoTime();
    private final Timer frameTimer;
    private float progress;        // progress bar 0..1
    private String status = "Starting...";
    private boolean connected;
    private boolean finished;

    public SplashScreen() {
        setSize(W, H);
        setLocationRelativeTo(null);
        if (supportsFade()) {
            setBackground(new Color(0, 0, 0, 0)); // transparent corners (rounded window)
        }
        setContentPane(new Canvas());
        setAlwaysOnTop(true);
        getAccessibleContext().setAccessibleName("Serene Stay is starting");
        frameTimer = new Timer(15, e -> repaint());
    }

    /** Shows the splash, connects to the database, then runs {@code next} on the EDT. */
    public void play(Runnable next) {
        boolean fade = supportsFade();
        if (fade) {
            setOpacity(0f);
        }
        setVisible(true);
        frameTimer.start();
        if (fade) {
            Animator.animate(450, p -> setOpacity(Math.max(0.01f, p)));
        }

        // real background work: open the database connection
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    DBConnection.get();
                    connected = true;
                } catch (Exception e) {
                    connected = false; // the login screen will show the detailed error
                }
                return null;
            }

            @Override
            protected void done() {
                status = connected ? "Connected to Supabase" : "Offline - check your connection";
            }
        }.execute();

        // progress bar: runs to 90% on its own, the last 10% waits for the connection
        Timer progressTimer = new Timer(15, null);
        progressTimer.addActionListener(e -> {
            long elapsed = (System.nanoTime() - start) / 1_000_000;
            float target = Math.min(0.9f, elapsed / (float) MIN_SHOW_MS);
            if (status.startsWith("Connected") || status.startsWith("Offline")) {
                target = elapsed >= MIN_SHOW_MS ? 1f : target;
            } else if (elapsed > 500) {
                status = "Connecting to the cloud database...";
            }
            progress += (target - progress) * 0.12f;
            if (progress > 0.995f && !finished) {
                finished = true;
                progressTimer.stop();
                close(next, fade);
            }
        });
        progressTimer.start();
    }

    private void close(Runnable next, boolean fade) {
        Runnable done = () -> {
            frameTimer.stop();
            dispose();
            next.run();
        };
        if (fade) {
            Animator.animate(380, p -> setOpacity(Math.max(0f, 1f - p)), done);
        } else {
            done.run();
        }
    }

    private static boolean supportsFade() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        return gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.TRANSLUCENT)
                && gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
    }

    private float seconds() {
        return (System.nanoTime() - start) / 1_000_000_000f;
    }

    /** Everything on the splash is painted here. */
    private class Canvas extends JComponent {

        Canvas() {
            setPreferredSize(new Dimension(W, H));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            float t = seconds();

            // background: calm rounded gradient with one soft light
            g2.setClip(new RoundRectangle2D.Float(0, 0, W, H, 24, 24));
            g2.setPaint(new GradientPaint(0, 0, new Color(0x1E1B4B), W, H, new Color(0x0F172A)));
            g2.fillRect(0, 0, W, H);
            g2.setPaint(new RadialGradientPaint(W * 0.5f, H * 0.3f, 300, new float[]{0f, 1f},
                    new Color[]{new Color(99, 102, 241, 55), new Color(99, 102, 241, 0)}));
            g2.fillRect(0, 0, W, H);

            int cx = W / 2;

            // logo, title and tagline fade in one after another with a slight upward motion
            float logoIn = Animator.easeOutCubic(clamp(t / 0.6f));
            float titleIn = Animator.easeOutCubic(clamp((t - 0.25f) / 0.6f));
            float tagIn = Animator.easeOutCubic(clamp((t - 0.45f) / 0.6f));

            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, logoIn)));
            int size = 72;
            LogoMark logo = new LogoMark(size);
            logo.setSize(size, size);
            Graphics2D lg = (Graphics2D) g2.create(cx - size / 2, 92 + Math.round((1 - logoIn) * 10), size, size);
            logo.paint(lg);
            lg.dispose();

            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, titleIn)));
            g2.setFont(Theme.font(Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(TITLE, cx - fm.stringWidth(TITLE) / 2, 220 + Math.round((1 - titleIn) * 8));

            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, tagIn)));
            g2.setFont(Theme.font(Font.PLAIN, 0));
            FontMetrics tm = g2.getFontMetrics();
            String tagline = "Hotel Reservation System";
            g2.setColor(new Color(0xA5B4FC));
            g2.drawString(tagline, cx - tm.stringWidth(tagline) / 2, 248 + Math.round((1 - tagIn) * 8));
            g2.setComposite(AlphaComposite.SrcOver);

            // thin progress bar
            int barW = 240;
            int barX = cx - barW / 2;
            int barY = 296;
            g2.setColor(new Color(255, 255, 255, 28));
            g2.fillRoundRect(barX, barY, barW, 3, 3, 3);
            int filled = Math.round(barW * progress);
            if (filled > 0) {
                g2.setPaint(new GradientPaint(barX, 0, Palette.PRIMARY_LIGHT, barX + barW, 0, Palette.CYAN));
                g2.fillRoundRect(barX, barY, filled, 3, 3, 3);
            }

            g2.setFont(Theme.font(Font.PLAIN, -2));
            FontMetrics sm = g2.getFontMetrics();
            g2.setColor(new Color(0x94A3B8));
            g2.drawString(status, cx - sm.stringWidth(status) / 2, barY + 24);
            g2.dispose();
        }
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
