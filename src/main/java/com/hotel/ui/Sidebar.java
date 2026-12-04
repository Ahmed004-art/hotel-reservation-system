package com.hotel.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Dark gradient navigation bar. The highlight behind the selected item SLIDES smoothly
 * to the newly selected item (animated with {@link Animator}).
 */
public class Sidebar extends JPanel {

    private final JPanel menu = new JPanel();
    private final List<SidebarItem> items = new ArrayList<>();
    private SidebarItem selected;
    private float indicatorY = -1;
    private Timer slide;

    public Sidebar(String brand, String tagline) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(250, 0));
        setBorder(new EmptyBorder(24, 16, 18, 16));

        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.add(new LogoMark(42), BorderLayout.WEST);
        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        brandText.add(new StyledLabel(brand, StyledLabel.Style.HEADING, Color.WHITE));
        brandText.add(new StyledLabel(tagline, StyledLabel.Style.SMALL, new Color(0x94A3B8)));
        brandPanel.add(brandText, BorderLayout.CENTER);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(34, 0, 0, 0));
        StyledLabel caption = new StyledLabel("MAIN MENU", StyledLabel.Style.CAPTION, new Color(0x64748B));
        caption.setBorder(new EmptyBorder(0, 14, 10, 0));
        caption.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(caption);

        add(brandPanel, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName("Navigation menu");
    }

    public SidebarItem addItem(String text, String iconName) {
        SidebarItem item = new SidebarItem(text, iconName);
        items.add(item);
        menu.add(item);
        menu.add(Box.createVerticalStrut(6));
        return item;
    }

    public void setFooter(JComponent footer) {
        add(footer, BorderLayout.SOUTH);
    }

    public List<SidebarItem> getItems() {
        return items;
    }

    /** Marks an item as current and slides the highlight to it. */
    public void select(SidebarItem item) {
        if (selected != null) {
            selected.setSelectedItem(false);
        }
        selected = item;
        item.setSelectedItem(true);
        if (item.getHeight() == 0 || indicatorY < 0) {
            indicatorY = -1; // not laid out yet - positioned on first paint
            repaint();
            return;
        }
        float from = indicatorY;
        float to = boundsOf(item).y;
        if (slide != null) {
            slide.stop();
        }
        slide = Animator.animate(320, p -> {
            indicatorY = Animator.lerp(from, to, p);
            repaint();
        });
    }

    private Rectangle boundsOf(JComponent c) {
        return SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Palette.sidebarTop(), 0, h, Palette.sidebarBottom()));
        g2.fillRect(0, 0, w, h);

        // soft decorative glow in the bottom corner
        g2.setPaint(new RadialGradientPaint(w * 0.1f, h * 0.92f, w * 0.9f,
                new float[]{0f, 1f}, new Color[]{new Color(99, 102, 241, 70), new Color(99, 102, 241, 0)}));
        g2.fillRect(0, 0, w, h);

        if (selected != null && selected.getHeight() > 0) {
            Rectangle r = boundsOf(selected);
            if (indicatorY < 0) {
                indicatorY = r.y;
            }
            int y = Math.round(indicatorY);
            g2.setPaint(new GradientPaint(r.x, 0, Palette.PRIMARY, r.x + r.width, 0, Palette.PURPLE));
            g2.fillRoundRect(r.x, y, r.width, r.height, 12, 12);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawRoundRect(r.x, y, r.width - 1, r.height - 1, 12, 12);
        }
        g2.dispose();
    }
}
