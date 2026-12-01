package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.view.components.StyledButton;

import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** Create bookings, check guests in/out, cancel and print receipts. */
public class BookingPanel extends BasePanel<Booking> {

    private static final String[] PAYMENTS = {"Cash", "Card", "Mobile Money"};

    private final BookingDAO bookingDAO;
    private final GuestDAO guestDAO = new GuestDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final List<Room> allRooms = new ArrayList<>();

    private JComboBox<Guest> cmbGuest;
    private DefaultListModel<Room> roomModel;
    private JList<Room> lstRooms;
    private JSpinner spnCheckIn;
    private JSpinner spnCheckOut;
    private JRadioButton[] rbPayments;
    private JComboBox<String> cmbStatus;
    private JLabel lblTotal;

    public BookingPanel() {
        this(new BookingDAO());
    }

    private BookingPanel(BookingDAO dao) {
        super(dao);
        this.bookingDAO = dao;
        initUI();
    }

    @Override
    protected String getTitle() {
        return "Bookings";
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"ID", "Guest", "Room", "Check-in", "Check-out", "Nights", "Total (SLE)", "Payment", "Status"};
    }

    @Override
    protected Object[] toRow(Booking b) {
        return new Object[]{b.getId(), b.getGuestName(), b.getRoomNumber(), b.getCheckIn(), b.getCheckOut(),
                b.getNights(), String.format("%.2f", b.getTotal()), b.getPaymentMethod(), b.getStatus()};
    }

    @Override
    protected void buildForm() {
        cmbGuest = new JComboBox<>();

        roomModel = new DefaultListModel<>();
        lstRooms = new JList<>(roomModel);
        lstRooms.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstRooms.setVisibleRowCount(5);
        lstRooms.addListSelectionListener(e -> updateTotal());

        spnCheckIn = dateSpinner(0);
        spnCheckOut = dateSpinner(1);
        spnCheckIn.addChangeListener(e -> updateTotal());
        spnCheckOut.addChangeListener(e -> updateTotal());

        ButtonGroup group = new ButtonGroup();
        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rbPayments = new JRadioButton[PAYMENTS.length];
        for (int i = 0; i < PAYMENTS.length; i++) {
            rbPayments[i] = new JRadioButton(PAYMENTS[i], i == 0);
            group.add(rbPayments[i]);
            paymentPanel.add(rbPayments[i]);
        }

        cmbStatus = new JComboBox<>(new String[]{Booking.BOOKED, Booking.CHECKED_IN, Booking.CHECKED_OUT, Booking.CANCELLED});

        lblTotal = new JLabel("SLE 0.00");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));

        addField("Guest:", 'G', cmbGuest, "Guest making the booking");
        addField("Room:", 'R', new JScrollPane(lstRooms), "Available rooms. Use arrow keys to choose.");
        addField("Check-in:", 'K', spnCheckIn, "Arrival date (year-month-day)");
        addField("Check-out:", 'O', spnCheckOut, "Departure date (year-month-day)");
        addField("Payment:", (char) 0, paymentPanel, "Payment method");
        addField("Status:", (char) 0, cmbStatus, "Booking status");
        addField("Total:", (char) 0, lblTotal, "Calculated total price");
    }

    @Override
    protected void addExtraActions(JPanel panel) {
        StyledButton btnCheckIn = new StyledButton("Check in", StyledButton.Variant.SUCCESS, KeyEvent.VK_I);
        StyledButton btnCheckOut = new StyledButton("Check out", StyledButton.Variant.PRIMARY, KeyEvent.VK_T);
        StyledButton btnCancel = new StyledButton("Cancel booking", StyledButton.Variant.DANGER, KeyEvent.VK_N);
        StyledButton btnReceipt = new StyledButton("Receipt", StyledButton.Variant.NEUTRAL, KeyEvent.VK_P);
        btnCheckIn.addActionListener(e -> changeStatus(Booking.BOOKED, Booking.CHECKED_IN, Room.OCCUPIED));
        btnCheckOut.addActionListener(e -> changeStatus(Booking.CHECKED_IN, Booking.CHECKED_OUT, Room.AVAILABLE));
        btnCancel.addActionListener(e -> changeStatus(Booking.BOOKED, Booking.CANCELLED, Room.AVAILABLE));
        btnReceipt.addActionListener(e -> {
            if (selected == null) {
                warn("Select a booking first.");
            } else {
                showDetails(selected);
            }
        });
        panel.add(btnCheckIn);
        panel.add(btnCheckOut);
        panel.add(btnCancel);
        panel.add(btnReceipt);
    }

    /** Overrides refresh() to also reload the guest and room choices (POLYMORPHISM). */
    @Override
    public void refresh() {
        try {
            Object currentGuest = cmbGuest.getSelectedItem();
            cmbGuest.removeAllItems();
            for (Guest g : guestDAO.findAll()) {
                cmbGuest.addItem(g);
            }
            if (currentGuest != null) {
                selectGuest(((Guest) currentGuest).getId());
            }
            allRooms.clear();
            allRooms.addAll(roomDAO.findAll());
            roomModel.clear();
            for (Room r : allRooms) {
                if (Room.AVAILABLE.equals(r.getStatus())) {
                    roomModel.addElement(r);
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
        super.refresh();
    }

    private void changeStatus(String requiredStatus, String newStatus, String roomStatus) {
        if (selected == null) {
            warn("Select a booking first.");
            return;
        }
        if (!requiredStatus.equals(selected.getStatus())) {
            warn("This action needs a booking with status " + requiredStatus + ".\nCurrent status: " + selected.getStatus());
            return;
        }
        try {
            bookingDAO.updateStatus(selected.getId(), newStatus);
            roomDAO.updateStatus(selected.getRoomId(), roomStatus);
            int id = selected.getId();
            afterSave();
            status("Booking " + id + " is now " + newStatus);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    @Override
    protected Booking readForm() {
        commit(spnCheckIn);
        commit(spnCheckOut);
        Guest guest = (Guest) cmbGuest.getSelectedItem();
        Room room = lstRooms.getSelectedValue();
        LocalDate in = toLocalDate(spnCheckIn);
        LocalDate out = toLocalDate(spnCheckOut);

        if (!require(guest != null, "Choose a guest (register guests in the Guests tab).", cmbGuest)
                || !require(room != null, "Choose a room from the list.", lstRooms)
                || !require(out.isAfter(in), "Check-out must be after check-in.", spnCheckOut)) {
            return null;
        }
        try {
            int excludeId = selected == null ? 0 : selected.getId();
            if (bookingDAO.hasConflict(room.getId(), in, out, excludeId)) {
                warn("Room " + room.getRoomNumber() + " is already booked for some of those dates.");
                return null;
            }
        } catch (SQLException ex) {
            showError(ex);
            return null;
        }
        double total = room.getPrice() * (out.toEpochDay() - in.toEpochDay());
        return new Booking(0, guest.getId(), room.getId(), in, out, total, selectedPayment(),
                (String) cmbStatus.getSelectedItem());
    }

    @Override
    protected void fillForm(Booking b) {
        selectGuest(b.getGuestId());
        Room room = null;
        for (int i = 0; i < roomModel.size(); i++) {
            if (roomModel.get(i).getId() == b.getRoomId()) {
                room = roomModel.get(i);
            }
        }
        if (room == null) { // booked room is not "available" - add it so it can be shown/edited
            for (Room r : allRooms) {
                if (r.getId() == b.getRoomId()) {
                    room = r;
                    roomModel.addElement(r);
                }
            }
        }
        lstRooms.setSelectedValue(room, true);
        spnCheckIn.setValue(toDate(b.getCheckIn()));
        spnCheckOut.setValue(toDate(b.getCheckOut()));
        for (JRadioButton rb : rbPayments) {
            rb.setSelected(rb.getText().equals(b.getPaymentMethod()));
        }
        cmbStatus.setSelectedItem(b.getStatus());
        updateTotal();
    }

    @Override
    protected void clearForm() {
        if (cmbGuest.getItemCount() > 0) {
            cmbGuest.setSelectedIndex(0);
        }
        lstRooms.clearSelection();
        spnCheckIn.setValue(toDate(LocalDate.now()));
        spnCheckOut.setValue(toDate(LocalDate.now().plusDays(1)));
        rbPayments[0].setSelected(true);
        cmbStatus.setSelectedItem(Booking.BOOKED);
        updateTotal();
    }

    /** Receipt view - overrides the default details dialog. */
    @Override
    protected void showDetails(Booking b) {
        String receipt = String.format(
                "        HOTEL RESERVATION RECEIPT%n"
                        + "----------------------------------------%n"
                        + "Booking no.  : %d%n"
                        + "Guest        : %s%n"
                        + "Room         : %s%n"
                        + "Check-in     : %s%n"
                        + "Check-out    : %s%n"
                        + "Nights       : %d%n"
                        + "Payment      : %s%n"
                        + "Status       : %s%n"
                        + "----------------------------------------%n"
                        + "TOTAL        : SLE %.2f%n"
                        + "----------------------------------------%n"
                        + "        Thank you for staying with us!",
                b.getId(), b.getGuestName(), b.getRoomNumber(), b.getCheckIn(), b.getCheckOut(),
                b.getNights(), b.getPaymentMethod(), b.getStatus(), b.getTotal());
        JTextArea area = new JTextArea(receipt);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        area.getAccessibleContext().setAccessibleName("Booking receipt");
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- helpers ----------
    private void updateTotal() {
        if (lblTotal == null) {
            return;
        }
        Room room = lstRooms.getSelectedValue();
        long nights = toLocalDate(spnCheckOut).toEpochDay() - toLocalDate(spnCheckIn).toEpochDay();
        if (room == null || nights <= 0) {
            lblTotal.setText(nights <= 0 ? "Invalid dates" : "SLE 0.00");
        } else {
            lblTotal.setText(String.format("SLE %.2f (%d night%s)", room.getPrice() * nights, nights,
                    nights == 1 ? "" : "s"));
        }
        lblTotal.getAccessibleContext().setAccessibleDescription(lblTotal.getText());
    }

    private void selectGuest(int guestId) {
        for (int i = 0; i < cmbGuest.getItemCount(); i++) {
            if (cmbGuest.getItemAt(i).getId() == guestId) {
                cmbGuest.setSelectedIndex(i);
                return;
            }
        }
    }

    private String selectedPayment() {
        for (JRadioButton rb : rbPayments) {
            if (rb.isSelected()) {
                return rb.getText();
            }
        }
        return PAYMENTS[0];
    }

    private static JSpinner dateSpinner(int daysFromToday) {
        SpinnerDateModel model = new SpinnerDateModel(toDate(LocalDate.now().plusDays(daysFromToday)),
                null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    private static LocalDate toLocalDate(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
