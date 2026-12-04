package com.hotel.ui;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Navigation entry in the {@link Sidebar} (INHERITANCE from JButton).
 * Hover fades in a light background; the selected item's highlight is drawn by the Sidebar
 * so it can slide between items. paintComponent is overridden (POLYMORPHISM).
 */
public class SidebarItem extends JButton {

    private static final Color IDLE_TEXT = new Color(0xA5B4CF);

    private final Icon icon;
    private boolean selectedItem;
    private float hover;
    private Timer hoverAnim;

    public SidebarItem(String text, String iconName) {
        super(text);
        this.icon = Icons.dynamic(iconName, 18, this::textColor);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setHorizontalAlignment(LEFT);
        setBorder(new EmptyBorder(0, 14, 0, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRequestFocusEnabled(false); // mouse clicks don't grab focus; Tab still reaches it
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setPreferredSize(new Dimension(200, 44));
        getAccessibleContext().setAccessibleName(text);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateHover(1f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateHover(0f);
            }
        });
    }

    public void setSelectedItem(boolean selected) {
        this.selectedItem = selected;
        getAccessibleContext().setAccessibleDescription(selected ? "current page" : null);
        repaint();
    }

    private Color textColor() {
        return selectedItem ? Color.WHITE : Animator.blend(IDLE_TEXT, Color.WHITE, hover);
    }

    private void animateHover(float target) {
        if (hoverAnim != null) {
            hoverAnim.stop();
        }
        float from = hover;
        hoverAnim = Animator.animate(160, p -> {
            hover = Animator.lerp(from, target, p);
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (!selectedItem && hover > 0) {
            g2.setColor(new Color(255, 255, 255, Math.round(18 * hover)));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
        }
        if (isFocusOwner() && !selectedItem) { // keyboard focus ring (the selected item is already highlighted)
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Palette.CYAN);
            g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
        }
        int x = getInsets().left + Math.round(3 * hover); // text nudges right on hover
        icon.paintIcon(this, g2, x, (h - icon.getIconHeight()) / 2);
        g2.setFont(Theme.font(selectedItem ? Font.BOLD : Font.PLAIN, 0));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(textColor());
        g2.drawString(getText(), x + icon.getIconWidth() + 12, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
