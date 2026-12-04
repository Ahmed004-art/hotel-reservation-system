package com.hotel.ui;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Pop-up notification that slides in at the top-right of the window, stays for a few
 * seconds and then fades out. Used for success messages so the user is not interrupted.
 */
public final class Toast extends AccessibleComponent {

    public enum Type {
        SUCCESS(Palette.SUCCESS, "check-circle"), ERROR(Palette.DANGER, "x-circle"),
        INFO(Palette.INFO, "info"), WARNING(Palette.WARNING, "alert");

        final Color color;
        final String icon;

        Type(Color color, String icon) {
            this.color = color;
            this.icon = icon;
        }
    }

    private final String message;
    private final Type type;
    private final Icon icon;
    private float alpha;

    private Toast(String message, Type type) {
        this.message = message;
        this.type = type;
        this.icon = Icons.get(type.icon, 20, type.color);
        setFont(Theme.font(Font.BOLD, 0));
        getAccessibleContext().setAccessibleName(type.name().toLowerCase() + ": " + message);
    }

    /** Shows a toast in the window that contains {@code anyComponent}. */
    public static void show(Component anyComponent, String message, Type type) {
        JRootPane root = SwingUtilities.getRootPane(anyComponent);
        if (root == null) {
            return;
        }
        JLayeredPane layer = root.getLayeredPane();
        Toast toast = new Toast(message, type);
        Dimension d = toast.getPreferredSize();

        int stacked = 0;
        for (Component c : layer.getComponentsInLayer(JLayeredPane.POPUP_LAYER)) {
            if (c instanceof Toast) {
                stacked++;
            }
        }
        int y = 24 + stacked * (d.height + 10);
        int finalX = layer.getWidth() - d.width - 28;
        toast.setBounds(layer.getWidth(), y, d.width, d.height);
        layer.add(toast, JLayeredPane.POPUP_LAYER);

        Animator.animate(380, p -> {
            toast.alpha = p;
            toast.setLocation(Math.round(Animator.lerp(layer.getWidth(), finalX, p)), y);
        });
        Timer close = new Timer(3000, e -> Animator.animate(320, p -> {
            toast.alpha = 1 - p;
            toast.setLocation(finalX + Math.round(40 * p), y);
        }, () -> {
            layer.remove(toast);
            layer.repaint();
        }));
        close.setRepeats(false);
        close.start();
    }

    /** Screen readers treat toasts as alerts. */
    @Override
    protected javax.accessibility.AccessibleRole accessibleRole() {
        return javax.accessibility.AccessibleRole.ALERT;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.min(460, fm.stringWidth(message) + 84), 58);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, Math.min(1, alpha))));
        int w = getWidth();
        int h = getHeight();
        for (int i = 0; i < 4; i++) { // shadow
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fillRoundRect(4 - i, 6 - i, w - 8 + 2 * i, h - 8 + 2 * i, 16 + i, 16 + i);
        }
        g2.setColor(Palette.card());
        g2.fillRoundRect(2, 2, w - 6, h - 8, 16, 16);
        g2.setColor(type.color);
        g2.fillRoundRect(2, 2, 6, h - 8, 6, 6);
        icon.paintIcon(this, g2, 20, (h - 6 - icon.getIconHeight()) / 2);
        g2.setFont(getFont());
        g2.setColor(Palette.text());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(message, 52, (h - 6 - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
