package com.hotel.view;

import com.hotel.model.Room;
import com.hotel.ui.Icons;
import com.hotel.ui.Palette;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StatusPill;
import com.hotel.ui.StyledLabel;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * A visual card for one room in the Rooms "grid" view (INHERITANCE from RoundedPanel).
 * Overrides getCardColor() and paintDecoration() (POLYMORPHISM) to change colour on hover
 * and draw a coloured status strip / selection outline.
 */
public class RoomTile extends RoundedPanel {

    private final Room room;
    private boolean hovered;
    private boolean selected;
    private float appear = 1f;

    public RoomTile(Room room, Consumer<Room> onClick) {
        super(new BorderLayout(0, 10));
        this.room = room;
        setPadding(18, 20, 16, 18);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(new StyledLabel(room.getRoomNumber(), StyledLabel.Style.TITLE), BorderLayout.WEST);
        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        pillHolder.setOpaque(false);
        pillHolder.add(new StatusPill(room.getStatus()));
        top.add(pillHolder, BorderLayout.CENTER);

        JPanel middle = new JPanel(new GridLayout(2, 1, 0, 2));
        middle.setOpaque(false);
        middle.add(new StyledLabel(room.getRoomType() + " room", Icons.muted("bed", 16), StyledLabel.Style.MUTED));
        middle.add(new StyledLabel(String.format("SLE %,.0f / night", room.getPrice()), StyledLabel.Style.STRONG));

        JPanel amenities = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        amenities.setOpaque(false);
        amenities.setBorder(new EmptyBorder(4, 0, 0, 0));
        if (room.isHasWifi()) {
            amenities.add(new StyledLabel("Wi-Fi   ", Icons.muted("wifi", 14), StyledLabel.Style.SMALL));
        }
        if (room.isHasAc()) {
            amenities.add(new StyledLabel("A/C", Icons.muted("snow", 14), StyledLabel.Style.SMALL));
        }

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        add(amenities, BorderLayout.SOUTH);

        getAccessibleContext().setAccessibleName("Room " + room.getRoomNumber());
        getAccessibleContext().setAccessibleDescription(room.getRoomType() + ", " + Palette.pretty(room.getStatus())
                + String.format(", %.0f Leones per night", room.getPrice()));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                animateElevation(2.8f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                animateElevation(1f);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.accept(room);
            }
        });
    }

    /** Pop-in animation: fades in, rises and grows slightly, after {@code delayMs}. */
    public void playAppear(int delayMs) {
        appear = 0f;
        javax.swing.Timer wait = new javax.swing.Timer(delayMs, e -> com.hotel.ui.Animator.animate(420, p -> {
            appear = p;
            repaint();
        }));
        wait.setRepeats(false);
        wait.start();
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (appear >= 1f) {
            super.paint(g);
            return;
        }
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        g2.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0f, appear)));
        double scale = 0.88 + 0.12 * appear;
        g2.translate(getWidth() / 2.0, getHeight() / 2.0 + (1 - appear) * 24);
        g2.scale(scale, scale);
        g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
        super.paint(g2);
        g2.dispose();
    }

    public Room getRoom() {
        return room;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected Color getCardColor() {
        return hovered ? Palette.cardHover() : Palette.card();
    }

    @Override
    protected void paintDecoration(Graphics2D g2, int x, int y, int w, int h) {
        Color c = Palette.status(room.getStatus());
        g2.setColor(c);
        g2.fillRoundRect(x, y + 16, 4, h - 32, 4, 4);
        if (selected) {
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Palette.PRIMARY);
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, getArc(), getArc());
        }
    }
}
