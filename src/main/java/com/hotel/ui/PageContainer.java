package com.hotel.ui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Holds the current page. When the page changes, the old page fades out while the
 * new page fades in and slides up slightly - a smooth, modern page transition.
 */
public class PageContainer extends JPanel {

    private BufferedImage oldPage;
    private float progress = 1f;
    private Timer transition;

    public PageContainer() {
        super(new BorderLayout());
        setOpaque(false);
    }

    public void showPage(JComponent page) {
        if (getComponentCount() > 0 && getWidth() > 0 && getHeight() > 0) {
            Component old = getComponent(0);
            oldPage = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = oldPage.createGraphics();
            old.paint(g);
            g.dispose();
        }
        removeAll();
        add(page, BorderLayout.CENTER);
        revalidate();

        if (transition != null) {
            transition.stop();
        }
        progress = 0f;
        transition = Animator.animate(420, p -> {
            progress = p;
            repaint();
        }, () -> {
            oldPage = null;
            repaint();
        });
    }

    @Override
    protected void paintChildren(Graphics g) {
        if (progress >= 1f) {
            super.paintChildren(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        if (oldPage != null) {
            g2.setComposite(AlphaComposite.SrcOver.derive(1f - progress));
            g2.drawImage(oldPage, 0, 0, null);
        }
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, progress)));
        g2.translate(0, Math.round((1f - progress) * 26));
        super.paintChildren(g2);
        g2.dispose();
    }
}
