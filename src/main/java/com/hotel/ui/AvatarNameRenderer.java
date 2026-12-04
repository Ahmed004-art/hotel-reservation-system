package com.hotel.ui;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;

/** Table cell that shows a person's avatar (initials) next to their name. */
public class AvatarNameRenderer extends JPanel implements TableCellRenderer {

    private final Avatar avatar = new Avatar("", 30);
    private final StyledLabel name = new StyledLabel("", StyledLabel.Style.STRONG);

    public AvatarNameRenderer() {
        super(new BorderLayout(10, 0));
        setBorder(new EmptyBorder(0, 12, 0, 8));
        add(avatar, BorderLayout.WEST);
        add(name, BorderLayout.CENTER);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        String text = value == null ? "" : value.toString();
        avatar.setName(text);
        name.setText(text);
        name.setFixedColor(isSelected ? table.getSelectionForeground() : null);
        Color alt = UIManager.getColor("Table.alternateRowColor");
        setBackground(isSelected ? table.getSelectionBackground()
                : (row % 2 == 1 && alt != null ? alt : table.getBackground()));
        return this;
    }
}
