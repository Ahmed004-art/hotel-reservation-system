package com.hotel.view;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import com.hotel.view.components.ValidatedTextField;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.awt.event.KeyEvent;

/** Manage hotel rooms. */
public class RoomPanel extends BasePanel<Room> {

    private static final String[] TYPES = {"Single", "Double", "Suite", "Deluxe"};

    private ValidatedTextField txtNumber;
    private JComboBox<String> cmbType;
    private JSpinner spnPrice;
    private JRadioButton rbAvailable;
    private JRadioButton rbOccupied;
    private JRadioButton rbMaintenance;
    private JCheckBox chkWifi;
    private JCheckBox chkAc;

    public RoomPanel() {
        super(new RoomDAO());
        initUI();
    }

    @Override
    protected String getTitle() {
        return "Rooms";
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"ID", "Room No.", "Type", "Price (SLE)", "Status", "Wi-Fi", "A/C"};
    }

    @Override
    protected Object[] toRow(Room r) {
        return new Object[]{r.getId(), r.getRoomNumber(), r.getRoomType(), String.format("%.2f", r.getPrice()),
                r.getStatus(), r.isHasWifi() ? "Yes" : "No", r.isHasAc() ? "Yes" : "No"};
    }

    @Override
    protected void buildForm() {
        txtNumber = new ValidatedTextField(12, "e.g. 101", s -> s.matches("[A-Za-z0-9-]{1,10}"),
                "Room number: letters, digits or dash, up to 10 characters");
        cmbType = new JComboBox<>(TYPES);
        spnPrice = new JSpinner(new SpinnerNumberModel(250.0, 0.0, 1_000_000.0, 10.0));

        // ItemListener: suggest a price when the room type changes (only for new rooms)
        cmbType.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && selected == null) {
                spnPrice.setValue(suggestedPrice((String) e.getItem()));
            }
        });

        rbAvailable = new JRadioButton("Available", true);
        rbOccupied = new JRadioButton("Occupied");
        rbMaintenance = new JRadioButton("Maintenance");
        rbAvailable.setMnemonic(KeyEvent.VK_V);
        rbOccupied.setMnemonic(KeyEvent.VK_O);
        rbMaintenance.setMnemonic(KeyEvent.VK_M);
        ButtonGroup group = new ButtonGroup();
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (JRadioButton rb : new JRadioButton[]{rbAvailable, rbOccupied, rbMaintenance}) {
            group.add(rb);
            statusPanel.add(rb);
        }

        chkWifi = new JCheckBox("Wi-Fi", true);
        chkAc = new JCheckBox("Air conditioning");
        chkWifi.setMnemonic(KeyEvent.VK_W);
        chkAc.setMnemonic(KeyEvent.VK_I);
        JPanel amenities = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        amenities.add(chkWifi);
        amenities.add(chkAc);

        addField("Room number:", 'N', txtNumber, "Unique room number, e.g. 101");
        addField("Type:", 'T', cmbType, "Room category");
        addField("Price / night:", 'P', spnPrice, "Price per night in Leones");
        addField("Status:", (char) 0, statusPanel, "Current room status");
        addField("Amenities:", (char) 0, amenities, "Facilities in the room");
    }

    private static double suggestedPrice(String type) {
        return switch (type) {
            case "Double" -> 400.0;
            case "Suite" -> 750.0;
            case "Deluxe" -> 1000.0;
            default -> 250.0;
        };
    }

    private String selectedStatus() {
        if (rbOccupied.isSelected()) {
            return Room.OCCUPIED;
        }
        return rbMaintenance.isSelected() ? Room.MAINTENANCE : Room.AVAILABLE;
    }

    @Override
    protected Room readForm() {
        commit(spnPrice);
        if (!require(txtNumber.isValidInput(), "Enter a valid room number (letters/digits, max 10).", txtNumber)) {
            return null;
        }
        double price = ((Number) spnPrice.getValue()).doubleValue();
        if (!require(price > 0, "Price must be greater than zero.", spnPrice)) {
            return null;
        }
        return new Room(0, txtNumber.getText().trim(), (String) cmbType.getSelectedItem(), price,
                selectedStatus(), chkWifi.isSelected(), chkAc.isSelected());
    }

    @Override
    protected void fillForm(Room r) {
        txtNumber.setText(r.getRoomNumber());
        cmbType.setSelectedItem(r.getRoomType());
        spnPrice.setValue(r.getPrice());
        switch (r.getStatus()) {
            case Room.OCCUPIED -> rbOccupied.setSelected(true);
            case Room.MAINTENANCE -> rbMaintenance.setSelected(true);
            default -> rbAvailable.setSelected(true);
        }
        chkWifi.setSelected(r.isHasWifi());
        chkAc.setSelected(r.isHasAc());
    }

    @Override
    protected void clearForm() {
        txtNumber.setText("");
        cmbType.setSelectedIndex(0);
        spnPrice.setValue(suggestedPrice(TYPES[0]));
        rbAvailable.setSelected(true);
        chkWifi.setSelected(true);
        chkAc.setSelected(false);
        txtNumber.requestFocusInWindow();
    }
}
