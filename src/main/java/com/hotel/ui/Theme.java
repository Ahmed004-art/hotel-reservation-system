package com.hotel.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;

import javax.swing.UIManager;
import java.awt.Font;

/**
 * Look and feel set-up: FlatLaf with the Inter font, our colour files in
 * resources/themes, animated light/dark switching and adjustable text size (ACCESSIBILITY).
 */
public final class Theme {

    public static final int DEFAULT_FONT_SIZE = 13;
    private static int fontSize = DEFAULT_FONT_SIZE;
    private static boolean dark;

    private Theme() {
    }

    /** Call once, before any window is created. */
    public static void setup() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.registerCustomDefaultsSource("themes");
        FlatLightLaf.setup();
        applyFontSize();
    }

    public static boolean isDark() {
        return dark;
    }

    /** Switches between light and dark mode with a smooth cross-fade. */
    public static void toggleDark() {
        dark = !dark;
        FlatAnimatedLafChange.showSnapshot();
        if (dark) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        applyFontSize();
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    public static int getFontSize() {
        return fontSize;
    }

    /** Changes the base text size for the whole app (11 - 20 pt). */
    public static void setFontSize(int size) {
        fontSize = Math.max(11, Math.min(20, size));
        FlatAnimatedLafChange.showSnapshot();
        applyFontSize();
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    private static void applyFontSize() {
        UIManager.put("defaultFont", new Font(FlatInterFont.FAMILY, Font.PLAIN, fontSize));
    }

    /** The current base font (follows the text-size setting). */
    public static Font font(int style, float sizeDelta) {
        Font base = UIManager.getFont("defaultFont");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, fontSize);
        }
        return base.deriveFont(style, base.getSize2D() + sizeDelta);
    }
}
