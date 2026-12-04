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

    public static JTable create(DefaultTableModel model) {
        JTable table = new JTable(model);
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
