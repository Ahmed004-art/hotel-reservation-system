package com.hotel.ui;

import javax.swing.Icon;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

/**
 * JLabel with a typography role (INHERITANCE).
 * Overrides {@link #updateUI()} and {@link #getForeground()} (POLYMORPHISM) so the font size and
 * colour automatically follow the text-size setting and light / dark mode.
 */
public class StyledLabel extends JLabel {

    public enum Style {
        DISPLAY(13f, Font.BOLD),
        TITLE(9f, Font.BOLD),
        HEADING(3f, Font.BOLD),
        STRONG(0f, Font.BOLD),
        BODY(0f, Font.PLAIN),
        MUTED(0f, Font.PLAIN),
        SMALL(-1f, Font.PLAIN),
        CAPTION(-2f, Font.BOLD);

        final float sizeDelta;
        final int weight;

        Style(float sizeDelta, int weight) {
            this.sizeDelta = sizeDelta;
            this.weight = weight;
        }
    }

    private Style style;
    private Color fixedColor;

    public StyledLabel(String text, Style style) {
        super(text);
        this.style = style;
        applyFont();
    }

    public StyledLabel(String text, Style style, Color fixedColor) {
        this(text, style);
        this.fixedColor = fixedColor;
    }

    public StyledLabel(String text, Icon icon, Style style) {
        this(text, style);
        setIcon(icon);
        setIconTextGap(8);
    }

    public void setFixedColor(Color color) {
        this.fixedColor = color;
        repaint();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        applyFont(); // re-apply after a theme or text-size change
    }

    @Override
    public Color getForeground() {
        if (style == null) { // still inside the JLabel constructor
            return super.getForeground();
        }
        if (fixedColor != null) {
            return fixedColor;
        }
        return switch (style) {
            case MUTED, SMALL, CAPTION -> Palette.muted();
            default -> Palette.text();
        };
    }

    private void applyFont() {
        if (style != null) {
            setFont(Theme.font(style.weight, style.sizeDelta));
        }
    }
}
