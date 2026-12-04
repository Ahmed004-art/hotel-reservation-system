package com.hotel.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/** Helpers that give every JTable the same clean, modern style. */
public final class Tables {

    private Tables() {
    }

    /** A table model whose cells cannot be edited by typing (editing happens in the form). */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Plays the cascading row reveal (call after loading new rows). */
    public static void revealRows(JTable table) {
        if (table instanceof AnimatedTable at) {
            at.reveal();
        }
    }

    /** Briefly highlights the row whose {@code column} equals {@code value} (e.g. a newly added record). */
    public static void highlight(JTable table, int column, Object value) {
        if (table instanceof AnimatedTable at) {
            at.highlight(column, value);
        }
    }

    /**
     * JTable with two subtle animations (INHERITANCE from JTable; paintComponent is overridden - POLYMORPHISM):
     *  - when data loads, rows fade in quickly one after another;
     *  - a newly added or edited record is highlighted with a soft accent tint that fades away,
     *    so the user can see exactly what changed.
     */
    public static class AnimatedTable extends JTable {
        private static final int STAGGER_MS = 25;
        private static final int ROW_MS = 260;
        private static final int HIGHLIGHT_MS = 2200;
        private long revealStart = -1;
        private javax.swing.Timer timer;
        private int highlightRow = -1;
        private long highlightStart;
        private javax.swing.Timer highlightTimer;

        void highlight(int column, Object value) {
            for (int row = 0; row < getRowCount(); row++) {
                if (value != null && value.equals(getValueAt(row, column))) {
                    highlightRow = row;
                    highlightStart = System.nanoTime();
                    scrollRectToVisible(getCellRect(row, 0, true));
                    if (highlightTimer != null) {
                        highlightTimer.stop();
                    }
                    highlightTimer = new javax.swing.Timer(30, e -> {
                        repaint();
                        if ((System.nanoTime() - highlightStart) / 1_000_000 > HIGHLIGHT_MS) {
                            ((javax.swing.Timer) e.getSource()).stop();
                            highlightRow = -1;
                            repaint();
                        }
                    });
                    highlightTimer.start();
                    return;
                }
            }
        }

        public AnimatedTable(DefaultTableModel model) {
            super(model);
        }

        void reveal() {
            revealStart = System.nanoTime();
            if (timer != null) {
                timer.stop();
            }
            timer = new javax.swing.Timer(15, e -> {
                repaint();
                if (elapsed() > getRowCount() * STAGGER_MS + ROW_MS) {
                    ((javax.swing.Timer) e.getSource()).stop();
                    revealStart = -1;
                    repaint();
                }
            });
            timer.start();
        }

        private long elapsed() {
            return (System.nanoTime() - revealStart) / 1_000_000;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            if (highlightRow >= 0 && highlightRow < getRowCount()) {
                // soft accent tint: holds briefly, then fades out
                float t = (System.nanoTime() - highlightStart) / 1_000_000f / HIGHLIGHT_MS;
                float strength = t < 0.35f ? 1f : Math.max(0f, 1f - (t - 0.35f) / 0.65f);
                java.awt.Rectangle r = getCellRect(highlightRow, 0, true);
                g2.setColor(Animator.withAlpha(Palette.PRIMARY, Math.round(38 * strength)));
                g2.fillRect(0, r.y, getWidth(), r.height);
                g2.setColor(Animator.withAlpha(Palette.PRIMARY, Math.round(230 * strength)));
                g2.fillRect(0, r.y, 3, r.height);
            }
            if (revealStart >= 0) {
                // rows fade in quickly, top to bottom
                long t = elapsed();
                Color veil = getBackground();
                for (int row = 0; row < getRowCount(); row++) {
                    float p = Math.max(0f, Math.min(1f, (t - row * STAGGER_MS) / (float) ROW_MS));
                    if (p < 1f) {
                        java.awt.Rectangle r = getCellRect(row, 0, true);
                        g2.setColor(Animator.withAlpha(veil, Math.round(255 * (1 - Animator.easeOutCubic(p)))));
                        g2.fillRect(0, r.y, getWidth(), r.height);
                    }
                }
            }
            g2.dispose();
        }
    }

    public static JTable create(DefaultTableModel model) {
        JTable table = new AnimatedTable(model);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().putClientProperty("FlatLaf.style", "font: bold");
        table.setDefaultRenderer(Object.class, new PaddedRenderer());
        table.setDefaultRenderer(Number.class, new PaddedRenderer());
        return table;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    /** Cell renderer with comfortable padding and striped rows. */
    public static class PaddedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            c.setBorder(new EmptyBorder(0, 14, 0, 14));
            c.setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);
            if (!isSelected) {
                Color alt = UIManager.getColor("Table.alternateRowColor");
                c.setBackground(row % 2 == 1 && alt != null ? alt : table.getBackground());
                c.setForeground(table.getForeground());
            }
            return c;
        }
    }
}
