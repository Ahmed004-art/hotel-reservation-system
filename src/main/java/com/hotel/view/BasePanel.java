package com.hotel.view;

import com.hotel.dao.GenericDAO;
import com.hotel.model.Identifiable;
import com.hotel.util.A11y;
import com.hotel.view.components.StyledButton;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract template for every CRUD screen (INHERITANCE).
 *
 * Layout: BorderLayout (outer) - FlowLayout (search bar) - GridBagLayout (form) - GridLayout (buttons).
 * Events: ActionListener (buttons), KeyListener (live search), MouseListener (double-click row),
 *         ListSelectionListener (row selection).
 *
 * Subclasses override the abstract methods (POLYMORPHISM) to supply their own form,
 * columns and validation, while all event wiring and database calls are shared here.
 */
public abstract class BasePanel<T extends Identifiable> extends JPanel implements Refreshable {

    protected final GenericDAO<T> dao;
    protected final JTextField searchField = new JTextField(18);
    protected final JPanel formPanel = new JPanel(new GridBagLayout());
    protected final JPanel actionsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
    protected DefaultTableModel tableModel;
    protected JTable table;
    protected T selected;

    private List<T> rows = new ArrayList<>();
    private int formRow;

    protected BasePanel(GenericDAO<T> dao) {
        super(new BorderLayout(12, 12));
        this.dao = dao;
    }

    // ---------- methods each screen must provide (polymorphism) ----------
    protected abstract String getTitle();

    protected abstract String[] getColumns();

    protected abstract Object[] toRow(T item);

    protected abstract void buildForm();

    /** Read and validate the form. Return null if invalid (after telling the user). */
    protected abstract T readForm();

    protected abstract void fillForm(T item);

    protected abstract void clearForm();

    // ---------- optional hooks subclasses may override ----------
    protected void addExtraActions(JPanel panel) {
    }

    protected void showDetails(T item) {
        Object[] values = toRow(item);
        StringBuilder sb = new StringBuilder();
        String[] cols = getColumns();
        for (int i = 0; i < cols.length; i++) {
            sb.append(cols[i]).append(": ").append(values[i]).append('\n');
        }
        JOptionPane.showMessageDialog(this, sb.toString(), getTitle() + " details", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Must be called at the end of each subclass constructor (after its fields exist). */
    protected final void initUI() {
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // ----- North: title + live search (FlowLayout) -----
        JLabel title = new JLabel(getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBar.add(A11y.label("Search:", 'S', searchField));
        searchBar.add(A11y.describe(searchField, "Search " + getTitle(),
                "Type to filter " + getTitle().toLowerCase() + " instantly"));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    searchField.setText("");
                }
                runSearch();
            }
        });
        JPanel north = new JPanel(new BorderLayout());
        north.add(title, BorderLayout.WEST);
        north.add(searchBar, BorderLayout.EAST);
        add(north, BorderLayout.NORTH);

        // ----- Center: table -----
        tableModel = new DefaultTableModel(getColumns(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selected != null) {
                    showDetails(selected);
                }
            }
        });
        A11y.describe(table, getTitle() + " table",
                "List of " + getTitle().toLowerCase() + ". Use arrow keys to select, double-click for details.");
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- West: form (GridBagLayout) + action buttons (GridLayout) -----
        buildForm();
        StyledButton btnAdd = new StyledButton("Add", StyledButton.Variant.PRIMARY, KeyEvent.VK_A);
        StyledButton btnUpdate = new StyledButton("Update", StyledButton.Variant.SUCCESS, KeyEvent.VK_U);
        StyledButton btnDelete = new StyledButton("Delete", StyledButton.Variant.DANGER, KeyEvent.VK_D);
        StyledButton btnClear = new StyledButton("Clear", StyledButton.Variant.NEUTRAL, KeyEvent.VK_L);
        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> onClear());
        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        actionsPanel.add(btnClear);
        addExtraActions(actionsPanel);

        JPanel west = new JPanel(new BorderLayout(0, 12));
        west.setBorder(BorderFactory.createTitledBorder(getTitle() + " form"));
        west.add(formPanel, BorderLayout.NORTH);
        west.add(actionsPanel, BorderLayout.SOUTH);
        west.setPreferredSize(new Dimension(390, 0));
        add(new JScrollPane(west, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.WEST);
    }

    /** Adds a labelled row to the GridBagLayout form, wiring label-for and accessibility. */
    protected void addField(String label, char mnemonic, JComponent field, String description) {
        Component target = field instanceof JScrollPane sp ? sp.getViewport().getView() : field;
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = formRow;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 4, 4, 8);
        JLabel l = new JLabel(label);
        l.setLabelFor(target);
        if (mnemonic != 0) {
            l.setDisplayedMnemonic(mnemonic);
        }
        formPanel.add(l, g);

        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        formPanel.add(field, g);
        if (target instanceof JComponent jc) {
            A11y.describe(jc, label.replace(":", "").trim(), description);
        }
        formRow++;
    }

    // ---------- shared event handling ----------
    @Override
    public void refresh() {
        try {
            String keyword = searchField.getText().trim();
            setRows(keyword.isEmpty() ? dao.findAll() : dao.search(keyword));
            status(getTitle() + ": " + rows.size() + " record(s) loaded");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void runSearch() {
        refresh();
    }

    private void setRows(List<T> list) {
        rows = list;
        selected = null;
        tableModel.setRowCount(0);
        for (T item : list) {
            tableModel.addRow(toRow(item));
        }
    }

    private void onRowSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            selected = null;
            return;
        }
        selected = rows.get(table.convertRowIndexToModel(viewRow));
        fillForm(selected);
    }

    private void onAdd() {
        T item = readForm();
        if (item == null) {
            return;
        }
        try {
            item.setId(dao.insert(item));
            afterSave();
            status(getTitle() + ": record added (ID " + item.getId() + ")");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onUpdate() {
        if (selected == null) {
            warn("Select a record in the table first.");
            return;
        }
        int id = selected.getId();
        T item = readForm();
        if (item == null) {
            return;
        }
        item.setId(id);
        try {
            dao.update(item);
            afterSave();
            status(getTitle() + ": record " + id + " updated");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onDelete() {
        if (selected == null) {
            warn("Select a record in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete the selected record permanently?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = selected.getId();
            dao.delete(id);
            afterSave();
            status(getTitle() + ": record " + id + " deleted");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onClear() {
        table.clearSelection();
        selected = null;
        clearForm();
    }

    /** Hook run after any successful insert/update/delete. */
    protected void afterSave() {
        refresh();
        onClear();
    }

    // ---------- helpers ----------
    protected boolean require(boolean condition, String message, JComponent focus) {
        if (!condition) {
            warn(message);
            focus.requestFocusInWindow();
        }
        return condition;
    }

    protected static void commit(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
            // keeps last valid value
        }
    }

    protected void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    protected void showError(SQLException ex) {
        // SQLState class 23 = integrity constraint violation (duplicate key, foreign key, check)
        boolean constraint = ex instanceof SQLIntegrityConstraintViolationException
                || (ex.getSQLState() != null && ex.getSQLState().startsWith("23"));
        String msg = constraint
                ? "This action conflicts with existing data (duplicate value or record still in use).\n" + ex.getMessage()
                : "Database error:\n" + ex.getMessage();
        JOptionPane.showMessageDialog(this, msg, "Database error", JOptionPane.ERROR_MESSAGE);
        status("Error: " + ex.getMessage());
    }

    protected void status(String message) {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof MainFrame frame) {
            frame.setStatus(message);
        }
    }
}
