package com.hotel.ui;

import com.hotel.db.DBConnection;

import javax.swing.JComponent;
import javax.swing.JWindow;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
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
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Animated start-up screen shown before the login window.
 *
 * While it plays, it REALLY opens the Supabase connection in the background (SwingWorker),
 * so the progress bar reflects actual work and login is instant afterwards.
 *
 * Animations: window fade-in / fade-out, logo "bounce" (elastic scale), spinning gradient ring,
 * title typed letter by letter, tagline fade, progress bar with a moving shine.
 */
public class SplashScreen extends JWindow {

    private static final int W = 560;
    private static final int H = 360;
    private static final String TITLE = "Serene Stay";
    private static final int MIN_SHOW_MS = 2600;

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

    /** Elastic "bounce" easing used for the logo pop-in. */
    private static float easeOutBack(float t) {
        float c1 = 1.9f;
        float c3 = c1 + 1;
        float q = t - 1;
        return 1 + c3 * q * q * q + c1 * q * q;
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

            // background: rounded gradient card + drifting glow
            g2.setClip(new RoundRectangle2D.Float(0, 0, W, H, 32, 32));
            g2.setPaint(new GradientPaint(0, 0, new Color(0x1E1B4B), W, H, new Color(0x0F172A)));
            g2.fillRect(0, 0, W, H);
            float gx = W * 0.5f + (float) Math.sin(t * 0.8) * 120;
            g2.setPaint(new RadialGradientPaint(gx, H * 0.35f, 260, new float[]{0f, 1f},
                    new Color[]{new Color(139, 92, 246, 90), new Color(139, 92, 246, 0)}));
            g2.fillRect(0, 0, W, H);
            g2.setPaint(new RadialGradientPaint(W - gx, H * 0.9f, 240, new float[]{0f, 1f},
                    new Color[]{new Color(6, 182, 212, 70), new Color(6, 182, 212, 0)}));
            g2.fillRect(0, 0, W, H);

            int cx = W / 2;
            int cy = 120;

            // spinning gradient ring around the logo
            float ringIn = Math.min(1f, t / 0.6f);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setComposite(AlphaComposite.SrcOver.derive(ringIn));
            g2.setPaint(new GradientPaint(cx - 60, cy - 60, Palette.CYAN, cx + 60, cy + 60, Palette.PURPLE));
            float spin = t * 260f;
            g2.draw(new Arc2D.Float(cx - 58, cy - 58, 116, 116, -spin, 110, Arc2D.OPEN));
            g2.draw(new Arc2D.Float(cx - 58, cy - 58, 116, 116, -spin + 180, 110, Arc2D.OPEN));
            g2.setComposite(AlphaComposite.SrcOver);

            // logo bounces in (elastic scale)
            float pop = easeOutBack(Math.min(1f, t / 0.7f));
            int size = Math.max(1, Math.round(78 * pop));
            LogoMark logo = new LogoMark(size);
            logo.setSize(size, size);
            Graphics2D lg = (Graphics2D) g2.create(cx - size / 2, cy - size / 2, size, size);
            logo.paint(lg);
            lg.dispose();

            // title typed letter by letter
            int letters = Math.max(0, Math.min(TITLE.length(), (int) ((t - 0.5f) / 0.07f)));
            g2.setFont(Theme.font(Font.BOLD, 17));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            String typed = TITLE.substring(0, letters);
            int titleX = cx - fm.stringWidth(TITLE) / 2;
            g2.drawString(typed, titleX, 232);
            if (letters < TITLE.length() && ((int) (t * 3) % 2 == 0)) { // blinking caret
                g2.fillRect(titleX + fm.stringWidth(typed) + 2, 232 - fm.getAscent() + 4, 3, fm.getAscent() - 4);
            }

            // tagline fades in
            float tag = Math.max(0, Math.min(1, (t - 1.3f) / 0.5f));
            g2.setComposite(AlphaComposite.SrcOver.derive(tag));
            g2.setFont(Theme.font(Font.PLAIN, 1));
            FontMetrics tm = g2.getFontMetrics();
            String tagline = "Hotel Reservation System";
            g2.setColor(new Color(0xC7D2FE));
            g2.drawString(tagline, cx - tm.stringWidth(tagline) / 2, 262);
            g2.setComposite(AlphaComposite.SrcOver);

            // progress bar with a moving shine
            int barW = 320;
            int barX = cx - barW / 2;
            int barY = 300;
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillRoundRect(barX, barY, barW, 6, 6, 6);
            int filled = Math.round(barW * progress);
            if (filled > 0) {
                g2.setPaint(new GradientPaint(barX, 0, Palette.CYAN, barX + barW, 0, Palette.PURPLE));
                g2.fillRoundRect(barX, barY, filled, 6, 6, 6);
                float shineX = barX + ((t * 260) % (barW + 80)) - 40;
                g2.setClip(new RoundRectangle2D.Float(barX, barY, filled, 6, 6, 6));
                g2.setPaint(new GradientPaint(shineX - 30, 0, new Color(255, 255, 255, 0), shineX, 0,
                        new Color(255, 255, 255, 170), true));
                g2.fillRect(barX, barY, filled, 6);
                g2.setClip(new RoundRectangle2D.Float(0, 0, W, H, 32, 32));
            }

            g2.setFont(Theme.font(Font.PLAIN, -2));
            FontMetrics sm = g2.getFontMetrics();
            g2.setColor(new Color(0xA5B4FC));
            g2.drawString(status, cx - sm.stringWidth(status) / 2, barY + 26);
            g2.dispose();
        }
    }
}
