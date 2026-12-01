package com.hotel.util;

import javax.swing.JComponent;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

/**
 * Accessibility theming: high-contrast mode and adjustable text size.
 * Walks the component tree and remembers each component's original font/colours
 * so the changes can be reversed.
 */
public final class Theme {

    public static final Color HC_BACKGROUND = Color.BLACK;
    public static final Color HC_FOREGROUND = Color.YELLOW;

    private static boolean highContrast;
    private static float scale = 1f;

    private Theme() {
    }

    public static boolean isHighContrast() { return highContrast; }

    public static void setHighContrast(boolean on) { highContrast = on; }

    public static float getScale() { return scale; }

    public static void setScale(float newScale) { scale = Math.max(0.8f, Math.min(2.0f, newScale)); }

    /** Applies the current theme settings to a component and all its children. */
    public static void apply(Component root) {
        walk(root);
        root.revalidate();
        root.repaint();
    }

    private static void walk(Component c) {
        if (c instanceof JComponent jc) {
            Font baseFont = (Font) jc.getClientProperty("theme.font");
            if (baseFont == null && jc.getFont() != null) {
                baseFont = jc.getFont();
                jc.putClientProperty("theme.font", baseFont);
                jc.putClientProperty("theme.bg", jc.getBackground());
                jc.putClientProperty("theme.fg", jc.getForeground());
            }
            if (baseFont != null) {
                jc.setFont(baseFont.deriveFont(baseFont.getSize2D() * scale));
            }
            if (highContrast) {
                jc.setBackground(HC_BACKGROUND);
                jc.setForeground(HC_FOREGROUND);
                if (jc instanceof JTextComponent tc) {
                    tc.setCaretColor(HC_FOREGROUND);
                }
            } else if (jc.getClientProperty("theme.bg") != null) {
                jc.setBackground((Color) jc.getClientProperty("theme.bg"));
                jc.setForeground((Color) jc.getClientProperty("theme.fg"));
                if (jc instanceof JTextComponent tc) {
                    tc.setCaretColor(Color.BLACK);
                }
            }
        }
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                walk(child);
            }
        }
    }
}
