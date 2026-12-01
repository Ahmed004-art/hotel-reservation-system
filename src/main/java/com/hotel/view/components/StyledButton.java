package com.hotel.view.components;

import com.hotel.util.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom rounded button (INHERITANCE from JButton).
 * Overrides {@link #paintComponent(Graphics)} (POLYMORPHISM) and uses a MouseListener
 * for hover feedback. Draws a visible focus ring for keyboard users (ACCESSIBILITY).
 */
public class StyledButton extends JButton {

    public enum Variant {
        PRIMARY(new Color(25, 118, 210)),
        SUCCESS(new Color(46, 125, 50)),
        DANGER(new Color(198, 40, 40)),
        NEUTRAL(new Color(84, 84, 84));

        final Color color;

        Variant(Color color) {
            this.color = color;
        }
    }

    private final Variant variant;
    private boolean hover;

    public StyledButton(String text, Variant variant, int mnemonic) {
        super(text);
        this.variant = variant;
        if (mnemonic != 0) {
            setMnemonic(mnemonic);
        }
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setBorder(new EmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(text);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = Theme.isHighContrast() ? Theme.HC_BACKGROUND : variant.color;
        if (!isEnabled()) {
            fill = Color.GRAY;
        } else if (getModel().isPressed()) {
            fill = fill.darker();
        } else if (hover) {
            fill = Theme.isHighContrast() ? new Color(60, 60, 60) : fill.brighter();
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

        if (Theme.isHighContrast()) {
            g2.setColor(Theme.HC_FOREGROUND);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        }
        if (hasFocus()) {
            g2.setColor(Theme.isHighContrast() ? Color.CYAN : Color.ORANGE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 12, 12);
        }
        g2.dispose();
        super.paintComponent(g); // paints the text on top
    }
}
