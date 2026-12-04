package com.hotel.ui;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Coloured status "pill" (e.g. a green "Available" badge).
 * Works as a table cell renderer (implements TableCellRenderer) and as a normal component.
 */
public class StatusPill extends AccessibleComponent implements TableCellRenderer {

    private String status = "";
    private Color rowBackground;

    public StatusPill() {
        setOpaque(false);
    }

    public StatusPill(String status) {
        this();
        setStatus(status);
    }

    public void setStatus(String status) {
        this.status = status == null ? "" : status;
        getAccessibleContext().setAccessibleName("Status " + Palette.pretty(this.status));
        invalidate(); // width depends on the text - re-measure (important when re-used as a renderer)
        repaint();
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        setStatus(value == null ? "" : value.toString());
        Color alt = UIManager.getColor("Table.alternateRowColor");
        rowBackground = isSelected ? table.getSelectionBackground()
                : (row % 2 == 1 && alt != null ? alt : table.getBackground());
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.font(Font.BOLD, -1));
        return new Dimension(fm.stringWidth(Palette.pretty(status)) + 36, 28);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (rowBackground != null) {
            g2.setColor(rowBackground);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        String text = Palette.pretty(status);
        Color color = Palette.status(status);
        g2.setFont(Theme.font(Font.BOLD, -1));
        FontMetrics fm = g2.getFontMetrics();
        int pillW = fm.stringWidth(text) + 30;
        int pillH = 24;
        int x = rowBackground != null ? 12 : 0;
        int y = (getHeight() - pillH) / 2;
        g2.setColor(Palette.soft(color));
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);
        g2.setColor(color);
        g2.fillOval(x + 10, y + pillH / 2 - 3, 6, 6);
        g2.setColor(Palette.onSoft(color));
        g2.drawString(text, x + 22, y + (pillH - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
