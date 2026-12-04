package com.hotel.ui;

import com.formdev.flatlaf.FlatLaf;

import java.awt.Color;

/**
 * The app's colour system. Methods (not constants) are used for surface colours so every
 * custom-painted component automatically follows light / dark mode.
 */
public final class Palette {

    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_LIGHT = new Color(0x818CF8);
    public static final Color PURPLE = new Color(0x8B5CF6);
    public static final Color PINK = new Color(0xEC4899);
    public static final Color CYAN = new Color(0x06B6D4);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color INFO = new Color(0x3B82F6);
    public static final Color SLATE = new Color(0x64748B);

    private Palette() {
    }

    public static boolean dark() {
        return FlatLaf.isLafDark();
    }

    public static Color background() { return dark() ? new Color(0x0B1120) : new Color(0xF1F5F9); }

    public static Color card() { return dark() ? new Color(0x151E32) : Color.WHITE; }

    public static Color cardHover() { return dark() ? new Color(0x1C2740) : new Color(0xF8FAFF); }

    public static Color text() { return dark() ? new Color(0xE2E8F0) : new Color(0x0F172A); }

    public static Color muted() { return dark() ? new Color(0x94A3B8) : new Color(0x64748B); }

    public static Color border() { return dark() ? new Color(0x24304A) : new Color(0xE2E8F0); }

    public static Color sidebarTop() { return dark() ? new Color(0x060A16) : new Color(0x0F172A); }

    public static Color sidebarBottom() { return dark() ? new Color(0x111033) : new Color(0x1E1B4B); }

    /** A transparent tint of a colour, used for soft badge / pill backgrounds. */
    public static Color soft(Color c) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), dark() ? 55 : 30);
    }

    /** Readable text version of an accent colour on a soft background. */
    public static Color onSoft(Color c) {
        return dark() ? Animator.blend(c, Color.WHITE, 0.25f) : Animator.blend(c, Color.BLACK, 0.25f);
    }

    /** Colour used for each room / booking status everywhere in the app. */
    public static Color status(String status) {
        if (status == null) {
            return SLATE;
        }
        return switch (status) {
            case "AVAILABLE", "CHECKED_IN" -> SUCCESS;
            case "OCCUPIED" -> PRIMARY;
            case "MAINTENANCE" -> WARNING;
            case "BOOKED" -> INFO;
            case "CANCELLED" -> DANGER;
            default -> SLATE;
        };
    }

    /** "CHECKED_IN" becomes "Checked in". */
    public static String pretty(String status) {
        if (status == null || status.isEmpty()) {
            return "";
        }
        String s = status.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
