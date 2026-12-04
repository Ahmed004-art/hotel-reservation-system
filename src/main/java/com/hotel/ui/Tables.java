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

    /**
     * JTable whose rows appear one after another in a cascading wave (INHERITANCE from JTable).
     * paintComponent is overridden (POLYMORPHISM): rows that have not "arrived" yet are covered by
     * a fading veil and a coloured accent bar sweeps across each row as it appears.
     */
    public static class AnimatedTable extends JTable {
        private static final int STAGGER_MS = 70;
        private static final int ROW_MS = 520;
        private long revealStart = -1;
        private javax.swing.Timer timer;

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
            if (revealStart < 0) {
                return;
            }
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            long t = elapsed();
            Color veil = getBackground();
            for (int row = 0; row < getRowCount(); row++) {
                float p = Math.max(0f, Math.min(1f, (t - row * STAGGER_MS) / (float) ROW_MS));
                if (p >= 1f) {
                    continue;
                }
                float eased = Animator.easeOutCubic(p);
                java.awt.Rectangle r = getCellRect(row, 0, true);
                r.width = getWidth();
                // veil slides away to the right as the row arrives
                int covered = Math.round(r.width * (1 - eased));
                g2.setColor(veil);
                g2.fillRect(r.x + r.width - covered, r.y, covered, r.height);
                // glowing accent bar on the leading edge, with a soft trail behind it
                int edge = r.x + r.width - covered;
                g2.setPaint(new java.awt.GradientPaint(edge - 60, 0, Animator.withAlpha(Palette.PRIMARY_LIGHT, 0),
                        edge, 0, Animator.withAlpha(Palette.PRIMARY_LIGHT, Math.round(90 * (1 - eased)))));
                g2.fillRect(edge - 60, r.y, 60, r.height);
                g2.setColor(Animator.withAlpha(Palette.PRIMARY, Math.round(255 * (1 - eased))));
                g2.fillRoundRect(edge - 4, r.y + 8, 4, r.height - 16, 4, 4);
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
