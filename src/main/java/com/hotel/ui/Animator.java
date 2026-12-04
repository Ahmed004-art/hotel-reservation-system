package com.hotel.ui;

import javax.swing.Timer;
import java.awt.Color;
import java.util.function.Consumer;

/**
 * Tiny animation engine built on javax.swing.Timer, so every frame runs on the
 * Event Dispatch Thread (safe for Swing). Progress is eased for a natural feel.
 */
public final class Animator {

    private static final int FRAME_MS = 15; // ~60 frames per second

    private Animator() {
    }

    /**
     * Animates from 0 to 1 over {@code durationMs}.
     *
     * @param onFrame called every frame with eased progress (0..1)
     * @param onDone  called once at the end (may be null)
     * @return the running timer (call stop() to cancel)
     */
    public static Timer animate(int durationMs, Consumer<Float> onFrame, Runnable onDone) {
        final long start = System.nanoTime();
        Timer timer = new Timer(FRAME_MS, null);
        timer.addActionListener(e -> {
            float linear = Math.min(1f, (System.nanoTime() - start) / 1_000_000f / durationMs);
            onFrame.accept(easeOutCubic(linear));
            if (linear >= 1f) {
                timer.stop();
                if (onDone != null) {
                    onDone.run();
                }
            }
        });
        timer.setInitialDelay(0);
        timer.start();
        return timer;
    }

    public static Timer animate(int durationMs, Consumer<Float> onFrame) {
        return animate(durationMs, onFrame, null);
    }

    public static float easeOutCubic(float t) {
        float q = 1 - t;
        return 1 - q * q * q;
    }

    public static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    /** Mixes two colours: t = 0 gives a, t = 1 gives b. */
    public static Color blend(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
