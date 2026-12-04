package com.hotel.ui;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern button (INHERITANCE from JButton) with:
 *  - a smooth colour fade on hover (MouseListener + Animator)
 *  - a "ripple" circle that spreads from the click point
 *  - a gradient fill and a clear focus ring for keyboard users (ACCESSIBILITY)
 * {@link #paintComponent(Graphics)} is completely overridden (POLYMORPHISM).
 */
public class AnimatedButton extends JButton {

    public enum Variant {
        PRIMARY(Palette.PRIMARY), SUCCESS(Palette.SUCCESS), DANGER(Palette.DANGER),
        WARNING(Palette.WARNING), INFO(Palette.INFO), GHOST(null);

        final Color color;

        Variant(Color color) {
            this.color = color;
        }
    }

    private static final int ARC = 14;

    private Variant variant;
    private float hover;
    private float ripple = -1f;
    private Point ripplePoint = new Point();
    private Timer hoverAnim;
    private Timer spinner;
    private float spinAngle;

    public AnimatedButton(String text, Variant variant) {
        this(text, null, variant);
    }

    public AnimatedButton(String text, String iconName, Variant variant) {
        super(text);
        this.variant = variant;
        if (iconName != null) {
            setIcon(variant == Variant.GHOST
                    ? Icons.dynamic(iconName, 16, () -> isEnabled() ? Palette.text() : Palette.muted())
                    : Icons.get(iconName, 16, Color.WHITE));
        }
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setIconTextGap(8);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

            @Override
            public void mousePressed(MouseEvent e) {
                if (!isEnabled()) {
                    return;
                }
                ripplePoint = e.getPoint();
                Animator.animate(500, p -> {
                    ripple = p;
                    repaint();
                }, () -> {
                    ripple = -1f;
                    repaint();
                });
            }
        });
    }

    /** Shows a spinning loading circle in place of the icon (e.g. while signing in). */
    public void setLoading(boolean loading) {
        if (loading && spinner == null) {
            spinner = new Timer(15, e -> {
                spinAngle = (spinAngle + 9) % 360;
                repaint();
            });
            spinner.start();
        } else if (!loading && spinner != null) {
            spinner.stop();
            spinner = null;
            repaint();
        }
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
        repaint();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        setFont(Theme.font(java.awt.Font.BOLD, 0));
    }

    private void animateHover(float target) {
        if (hoverAnim != null) {
            hoverAnim.stop();
        }
        float from = hover;
        hoverAnim = Animator.animate(180, p -> {
            hover = Animator.lerp(from, target, p);
            repaint();
        });
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        String text = getText() == null ? "" : getText();
        Icon icon = getIcon();
        int textW = fm.stringWidth(text);
        int iconW = icon == null ? 0 : icon.getIconWidth();
        int gap = icon != null && !text.isEmpty() ? getIconTextGap() : 0;
        int w = textW + iconW + gap + in.left + in.right;
        int h = Math.max(fm.getHeight(), icon == null ? 0 : icon.getIconHeight()) + in.top + in.bottom;
        return new Dimension(text.isEmpty() ? Math.max(w, 40) : Math.max(w, 96), Math.max(h, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ARC, ARC);
        boolean ghost = variant == Variant.GHOST;
        boolean pressed = getModel().isArmed() && getModel().isPressed();

        // ----- background -----
        if (ghost) {
            Color hoverBg = Palette.dark() ? new Color(0x1E293B) : new Color(0xEEF2FF);
            g2.setColor(Animator.blend(Palette.card(), hoverBg, hover));
            g2.fill(shape);
            g2.setColor(Animator.blend(Palette.border(), Palette.PRIMARY_LIGHT, hover * 0.6f));
            g2.draw(shape);
        } else {
            Color base = isEnabled() ? variant.color : Palette.SLATE;
            Color fill = Animator.blend(base, base.darker(), pressed ? 0.35f : hover * 0.18f);
            Color end = !isEnabled() ? fill
                    : variant == Variant.PRIMARY ? Animator.blend(fill, Palette.PURPLE, 0.55f) : fill.brighter();
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(0.45f));
            }
            g2.setPaint(new GradientPaint(0, 0, fill, w, h, end));
            g2.fill(shape);
        }

        // ----- ripple -----
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.SrcOver.derive(ghost ? 0.5f : 0.8f));
        }
        if (ripple >= 0) {
            g2.setClip(shape);
            float radius = ripple * Math.max(w, h) * 1.4f;
            Color rc = ghost ? Palette.PRIMARY : Color.WHITE;
            g2.setComposite(AlphaComposite.SrcOver.derive((1 - ripple) * 0.30f));
            g2.setColor(rc);
            g2.fillOval(Math.round(ripplePoint.x - radius), Math.round(ripplePoint.y - radius),
                    Math.round(radius * 2), Math.round(radius * 2));
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setClip(null);
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.SrcOver.derive(ghost ? 0.5f : 0.8f));
            }
        }

        // ----- focus ring (keyboard users) -----
        if (isFocusOwner()) {
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(ghost ? Palette.PRIMARY_LIGHT : Animator.withAlpha(Color.WHITE, 200));
            g2.drawRoundRect(2, 2, w - 5, h - 5, ARC - 2, ARC - 2);
        }

        // ----- icon + text, centred -----
        FontMetrics fm = g2.getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        Icon icon = getIcon();
        int textW = fm.stringWidth(text);
        int iconW = spinner != null ? 16 : icon == null ? 0 : icon.getIconWidth();
        int gap = iconW > 0 && !text.isEmpty() ? getIconTextGap() : 0;
        int x = (w - (iconW + gap + textW)) / 2;
        if (spinner != null) { // loading: spinning arc instead of the icon
            Graphics2D sg = (Graphics2D) g2.create();
            sg.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            sg.setColor(ghost ? Palette.PRIMARY : Color.WHITE);
            sg.drawArc(x + 1, (h - 14) / 2, 14, 14, Math.round(-spinAngle), 270);
            sg.dispose();
            x += iconW + gap;
        } else if (icon != null) {
            icon.paintIcon(this, g2, x, (h - icon.getIconHeight()) / 2);
            x += iconW + gap;
        }
        g2.setFont(getFont());
        g2.setColor(ghost ? (isEnabled() ? Palette.text() : Palette.muted()) : Color.WHITE);
        g2.drawString(text, x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
