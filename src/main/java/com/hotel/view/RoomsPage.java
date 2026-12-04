package com.hotel.view;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.Icons;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StatusPill;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.Tables;
import com.hotel.ui.Toast;
import com.hotel.ui.ValidatedTextField;
import com.hotel.util.A11y;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/** Add, edit, delete and browse hotel rooms (grid of cards or table). */
public class RoomsPage extends BasePage {

    private final RoomDAO roomDAO = new RoomDAO();
    private final List<Room> allRooms = new ArrayList<>();
    private final List<Room> shownRooms = new ArrayList<>();
    private final List<RoomTile> tiles = new ArrayList<>();
    private Room selectedRoom;
    private String highlightRoom;

    // ----- form components -----
    private final ValidatedTextField numberField = new ValidatedTextField("e.g. 101",
            s -> s.matches("[A-Za-z0-9-]{1,10}"), "Room number: letters, digits or dash, up to 10 characters");
    private final JComboBox<String> typeBox;
    private final JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(250.0, 1.0, 1_000_000.0, 10.0));
    private final JComboBox<String> statusBox;
    private final JCheckBox wifiCheck = new JCheckBox("Wi-Fi", true);
    private final JCheckBox acCheck = new JCheckBox("Air conditioning");
    private final StyledLabel formTitle = new StyledLabel("Add room", StyledLabel.Style.HEADING);
    private final AnimatedButton submit = new AnimatedButton("Add room", "plus", AnimatedButton.Variant.PRIMARY);
    private final AnimatedButton update = new AnimatedButton("Update", "save", AnimatedButton.Variant.SUCCESS);
    private final AnimatedButton delete = new AnimatedButton("Delete", "trash", AnimatedButton.Variant.DANGER);
    private final AnimatedButton clear = new AnimatedButton("Clear", "eraser", AnimatedButton.Variant.GHOST);

    // ----- list views -----
    private final DefaultTableModel model = Tables.readOnlyModel("Room", "Type", "Price / night", "Status", "Wi-Fi", "A/C");
    private final JTable table = Tables.create(model);
    private final JPanel tileGrid = new JPanel(new GridLayout(0, 3, 4, 4));
    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewPanel = new JPanel(viewCards);
    private final JTextField searchField = searchField("Search rooms...");
    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All statuses", "Available", "Occupied", "Maintenance"});
    private final StyledLabel countLabel = new StyledLabel(" ", StyledLabel.Style.SMALL);

    public RoomsPage() {
        // ===================== FORM (GridLayout, as in the lecture example) =====================
        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.setOpaque(false);

        JLabel numberLabel = new JLabel("Room Number: ");

        JLabel typeLabel = new JLabel("Room Type: ");
        String[] types = {"Single", "Double", "Suite", "Deluxe"};
        typeBox = new JComboBox<>(types);

        JLabel priceLabel = new JLabel("Price / Night (SLE): ");

        JLabel statusLabel = new JLabel("Status: ");
        String[] statuses = {Room.AVAILABLE, Room.OCCUPIED, Room.MAINTENANCE};
        statusBox = new JComboBox<>(statuses);
        statusBox.setRenderer(new javax.swing.DefaultListCellRenderer() { // show "Available" not "AVAILABLE"
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                                   int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, com.hotel.ui.Palette.pretty((String) value),
                        index, selected, focus);
            }
        });

        JLabel amenitiesLabel = new JLabel("Amenities: ");
        JPanel amenitiesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        amenitiesPanel.setOpaque(false);
        wifiCheck.setOpaque(false);
        acCheck.setOpaque(false);
        amenitiesPanel.add(wifiCheck);
        amenitiesPanel.add(javax.swing.Box.createHorizontalStrut(10));
        amenitiesPanel.add(acCheck);

        panel.add(numberLabel);
        panel.add(numberField);
        panel.add(typeLabel);
        panel.add(typeBox);
        panel.add(priceLabel);
        panel.add(priceSpinner);
        panel.add(statusLabel);
        panel.add(statusBox);
        panel.add(amenitiesLabel);
        panel.add(amenitiesPanel);

        A11y.link(numberLabel, numberField, 'N', "Unique room number, for example 101");
        A11y.link(typeLabel, typeBox, 'T', "Room category");
        A11y.link(priceLabel, priceSpinner, 'P', "Price per night in Leones");
        A11y.link(statusLabel, statusBox, 'S', "Current room status");
        A11y.link(amenitiesLabel, wifiCheck, 'W', "Room facilities");
        acCheck.setMnemonic(KeyEvent.VK_O);
        submit.setMnemonic(KeyEvent.VK_A);
        update.setMnemonic(KeyEvent.VK_U);
        delete.setMnemonic(KeyEvent.VK_D);
        clear.setMnemonic(KeyEvent.VK_C);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(submit);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        // ===================== EVENTS =====================
        // ItemListener: choosing a room type suggests a price (only when adding a new room)
        typeBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && selectedRoom == null) {
                priceSpinner.setValue(suggestedPrice((String) e.getItem()));
            }
        });

        submit.addActionListener(e -> {
            Room room = readForm();
            if (room == null) {
                return;
            }
            runAsync(() -> roomDAO.insert(room), id -> {
                highlightRoom = room.getRoomNumber(); // highlight the new room after reload
                JOptionPane.showMessageDialog(frame(), "Room Successfully Added"
                        + "\nRoom Number: " + room.getRoomNumber()
                        + "\nType: " + room.getRoomType()
                        + String.format("%nPrice: SLE %,.2f per night", room.getPrice()));
                clearForm();
                refresh();
            });
        });

        update.addActionListener(e -> {
            if (selectedRoom == null) {
                warn("Select a room first.");
                return;
            }
            Room room = readForm();
            if (room == null) {
                return;
            }
            room.setId(selectedRoom.getId());
            runAsync(() -> roomDAO.update(room), ok -> {
                highlightRoom = room.getRoomNumber();
                toast("Room " + room.getRoomNumber() + " updated", Toast.Type.SUCCESS);
                clearForm();
                refresh();
            });
        });

        delete.addActionListener(e -> {
            if (selectedRoom == null) {
                warn("Select a room first.");
                return;
            }
            Room room = selectedRoom;
            if (!confirm("Delete room " + room.getRoomNumber() + " permanently?", "Delete room")) {
                return;
            }
            runAsync(() -> roomDAO.delete(room.getId()), ok -> {
                toast("Room " + room.getRoomNumber() + " deleted", Toast.Type.INFO);
                clearForm();
                refresh();
            });
        });

        clear.addActionListener(e -> clearForm());

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });
        filterBox.addActionListener(e -> applyFilter());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(shownRooms.get(table.convertRowIndexToModel(table.getSelectedRow())));
            }
        });

        // ===================== LAYOUT =====================
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusPill());
        A11y.describe(table, "Rooms table", "List of rooms. Use arrow keys to select a room.");
        A11y.describe(filterBox, "Status filter", "Show only rooms with this status");

        JPanel formBody = new JPanel(new BorderLayout(0, 18));
        formBody.setOpaque(false);
        formBody.add(panel, BorderLayout.NORTH);
        formBody.add(buttons, BorderLayout.CENTER);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 18));
        JPanel formHead = new JPanel(new GridLayout(2, 1));
        formHead.setOpaque(false);
        formHead.add(formTitle);
        formHead.add(new StyledLabel("Click a room card to edit it", StyledLabel.Style.SMALL));
        formCard.add(formHead, BorderLayout.NORTH);
        formCard.add(formBody, BorderLayout.CENTER);
        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.setOpaque(false);
        formHolder.add(formCard, BorderLayout.NORTH);
        formHolder.setPreferredSize(new Dimension(450, 0));

        // Grid / Table view switch: two toggle buttons in a ButtonGroup + CardLayout
        JToggleButton gridButton = new JToggleButton(Icons.themed("grid", 16), true);
        JToggleButton listButton = new JToggleButton(Icons.themed("list", 16));
        A11y.describe(gridButton, "Grid view", "Show rooms as cards");
        A11y.describe(listButton, "Table view", "Show rooms in a table");
        ButtonGroup viewGroup = new ButtonGroup();
        viewGroup.add(gridButton);
        viewGroup.add(listButton);
        gridButton.addActionListener(e -> viewCards.show(viewPanel, "grid"));
        listButton.addActionListener(e -> viewCards.show(viewPanel, "table"));

        tileGrid.setOpaque(false);
        JPanel tileHolder = new JPanel(new BorderLayout());
        tileHolder.setOpaque(false);
        tileHolder.add(tileGrid, BorderLayout.NORTH);
        JScrollPane tileScroll = new JScrollPane(tileHolder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        tileScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        tileScroll.setOpaque(false);
        tileScroll.getViewport().setOpaque(false);
        tileScroll.getVerticalScrollBar().setUnitIncrement(16);
        viewPanel.setOpaque(false);
        viewPanel.add(tileScroll, "grid");
        viewPanel.add(Tables.scroll(table), "table");

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        tools.add(searchField);
        tools.add(filterBox);
        tools.add(gridButton);
        tools.add(listButton);

        JPanel listHead = new JPanel(new BorderLayout(12, 0));
        listHead.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(new StyledLabel("All rooms", StyledLabel.Style.HEADING));
        titles.add(countLabel);
        listHead.add(titles, BorderLayout.WEST);
        listHead.add(tools, BorderLayout.EAST);

        RoundedPanel listCard = new RoundedPanel(new BorderLayout(0, 14));
        listCard.add(listHead, BorderLayout.NORTH);
        listCard.add(viewPanel, BorderLayout.CENTER);

        add(formHolder, BorderLayout.WEST);
        add(listCard, BorderLayout.CENTER);
        clearForm();
    }

    @Override
    public String getTitle() {
        return "Rooms";
    }

    @Override
    public String getSubtitle() {
        return "Manage room types, prices and availability";
    }

    @Override
    public String getIconName() {
        return "bed";
    }

    @Override
    public void refresh() {
        runAsync(roomDAO::findAll, list -> {
            allRooms.clear();
            allRooms.addAll(list);
            applyFilter();
        });
    }

    /** Filters the loaded rooms by the search text and status, then rebuilds both views. */
    private void applyFilter() {
        String keyword = searchField.getText().trim().toLowerCase();
        int filter = filterBox.getSelectedIndex();
        String status = filter == 0 ? null : new String[]{null, Room.AVAILABLE, Room.OCCUPIED, Room.MAINTENANCE}[filter];

        shownRooms.clear();
        for (Room r : allRooms) {
            boolean textMatch = keyword.isEmpty() || r.getRoomNumber().toLowerCase().contains(keyword)
                    || r.getRoomType().toLowerCase().contains(keyword);
            if (textMatch && (status == null || status.equals(r.getStatus()))) {
                shownRooms.add(r);
            }
        }

        model.setRowCount(0);
        tileGrid.removeAll();
        tiles.clear();
        for (Room r : shownRooms) {
            model.addRow(new Object[]{r.getRoomNumber(), r.getRoomType(), String.format("SLE %,.2f", r.getPrice()),
                    r.getStatus(), r.isHasWifi() ? "Yes" : "No", r.isHasAc() ? "Yes" : "No"});
            RoomTile tile = new RoomTile(r, this::fillForm);
            tile.setPreferredSize(new Dimension(150, 168)); // small width: GridLayout stretches tiles to fit
            tile.setSelected(selectedRoom != null && selectedRoom.getId() == r.getId());
            tile.playAppear(Math.min(tiles.size(), 12) * 30); // short staggered entrance
            tiles.add(tile);
            tileGrid.add(tile);
        }
        Tables.revealRows(table);
        if (highlightRoom != null) {
            Tables.highlight(table, 0, highlightRoom);
            for (RoomTile t : tiles) {
                if (t.getRoom().getRoomNumber().equals(highlightRoom)) {
                    t.flash();
                }
            }
            highlightRoom = null;
        }
        tileGrid.revalidate();
        tileGrid.repaint();
        countLabel.setText(shownRooms.size() + " of " + allRooms.size() + " rooms");
    }

    private static double suggestedPrice(String type) {
        return switch (type) {
            case "Double" -> 400.0;
            case "Suite" -> 750.0;
            case "Deluxe" -> 1000.0;
            default -> 250.0;
        };
    }

    private Room readForm() {
        try {
            priceSpinner.commitEdit();
        } catch (ParseException ex) {
            warn("Enter a valid price.");
            return null;
        }
        if (!numberField.check()) {
            return null;
        }
        return new Room(0, numberField.getText().trim(), (String) typeBox.getSelectedItem(),
                ((Number) priceSpinner.getValue()).doubleValue(), (String) statusBox.getSelectedItem(),
                wifiCheck.isSelected(), acCheck.isSelected());
    }

    private void fillForm(Room r) {
        selectedRoom = r;
        numberField.setText(r.getRoomNumber());
        typeBox.setSelectedItem(r.getRoomType());
        priceSpinner.setValue(r.getPrice());
        statusBox.setSelectedItem(r.getStatus());
        wifiCheck.setSelected(r.isHasWifi());
        acCheck.setSelected(r.isHasAc());
        formTitle.setText("Edit room " + r.getRoomNumber());
        update.setEnabled(true);
        delete.setEnabled(true);
        for (RoomTile t : tiles) {
            t.setSelected(t.getRoom().getId() == r.getId());
        }
    }

    private void clearForm() {
        selectedRoom = null;
        table.clearSelection();
        numberField.setText("");
        typeBox.setSelectedIndex(0);
        priceSpinner.setValue(suggestedPrice("Single"));
        statusBox.setSelectedIndex(0);
        wifiCheck.setSelected(true);
        acCheck.setSelected(false);
        formTitle.setText("Add room");
        update.setEnabled(false);
        delete.setEnabled(false);
        for (RoomTile t : tiles) {
            t.setSelected(false);
        }
    }
}
