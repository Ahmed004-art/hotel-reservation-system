package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.Animator;
import com.hotel.ui.Palette;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StatusPill;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.Tables;
import com.hotel.ui.Toast;
import com.hotel.util.A11y;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerDateModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** Make reservations, check guests in and out, cancel and print receipts. */
public class BookingsPage extends BasePage {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM");
    private static final String[] FILTERS = {"All", Booking.BOOKED, Booking.CHECKED_IN, Booking.CHECKED_OUT, Booking.CANCELLED};

    private final BookingDAO bookingDAO = new BookingDAO();
    private final GuestDAO guestDAO = new GuestDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final List<Booking> allBookings = new ArrayList<>();
    private final List<Booking> shownBookings = new ArrayList<>();
    private final List<Room> allRooms = new ArrayList<>();
    private Booking selectedBooking;
    private Integer highlightId;
    private String statusFilter = "All";

    // ----- form components -----
    private final DefaultComboBoxModel<Guest> guestModel = new DefaultComboBoxModel<>();
    private final JComboBox<Guest> guestBox = new JComboBox<>(guestModel);
    private final DefaultComboBoxModel<Room> roomModel = new DefaultComboBoxModel<>();
    private final JComboBox<Room> roomBox = new JComboBox<>(roomModel);
    private final JSpinner checkInSpinner = dateSpinner(0);
    private final JSpinner checkOutSpinner = dateSpinner(1);
    private final JComboBox<String> paymentBox;
    private final JCheckBox breakfastCheck = new JCheckBox("Breakfast (+SLE 50 / night)");
    private final StyledLabel nightsValue = new StyledLabel("1 night", StyledLabel.Style.STRONG);
    private final StyledLabel totalValue = new StyledLabel("SLE 0", StyledLabel.Style.TITLE, Palette.PRIMARY);
    private final StyledLabel formTitle = new StyledLabel("New booking", StyledLabel.Style.HEADING);
    private double shownTotal;
    private Timer totalAnim;

    private final AnimatedButton submit = new AnimatedButton("Book room", "plus", AnimatedButton.Variant.PRIMARY);
    private final AnimatedButton update = new AnimatedButton("Update", "save", AnimatedButton.Variant.SUCCESS);
    private final AnimatedButton checkIn = new AnimatedButton("Check in", "login", AnimatedButton.Variant.INFO);
    private final AnimatedButton checkOut = new AnimatedButton("Check out", "door", AnimatedButton.Variant.WARNING);
    private final AnimatedButton cancel = new AnimatedButton("Cancel", "x-circle", AnimatedButton.Variant.DANGER);
    private final AnimatedButton receipt = new AnimatedButton("Receipt", "receipt", AnimatedButton.Variant.GHOST);
    private final AnimatedButton clear = new AnimatedButton("Clear", "eraser", AnimatedButton.Variant.GHOST);
    private final AnimatedButton delete = new AnimatedButton("Delete", "trash", AnimatedButton.Variant.GHOST);

    // ----- table -----
    private final DefaultTableModel model = Tables.readOnlyModel(
            "#", "Guest", "Room", "Stay", "Total", "Status");
    private final JTable table = Tables.create(model);
    private final JTextField searchField = searchField("Search by guest or room...");
    private final StyledLabel countLabel = new StyledLabel(" ", StyledLabel.Style.SMALL);

    public BookingsPage() {
        // ===================== FORM (GridLayout, as in the lecture example) =====================
        JPanel panel = new JPanel(new GridLayout(8, 2, 8, 8));
        panel.setOpaque(false);

        JLabel guestLabel = new JLabel("Guest: ");
        JLabel roomLabel = new JLabel("Room: ");
        JLabel checkInLabel = new JLabel("Check-in: ");
        JLabel checkOutLabel = new JLabel("Check-out: ");

        JLabel paymentLabel = new JLabel("Payment: ");
        String[] payments = {"Cash", "Card", "Mobile Money"};
        paymentBox = new JComboBox<>(payments);

        JLabel extrasLabel = new JLabel("Extras: ");
        breakfastCheck.setOpaque(false);
        JLabel nightsLabel = new JLabel("Nights: ");
        JLabel totalLabel = new JLabel("Total: ");

        panel.add(guestLabel);
        panel.add(guestBox);
        panel.add(roomLabel);
        panel.add(roomBox);
        panel.add(checkInLabel);
        panel.add(checkInSpinner);
        panel.add(checkOutLabel);
        panel.add(checkOutSpinner);
        panel.add(paymentLabel);
        panel.add(paymentBox);
        panel.add(extrasLabel);
        panel.add(breakfastCheck);
        panel.add(nightsLabel);
        panel.add(nightsValue);
        panel.add(totalLabel);
        panel.add(totalValue);

        A11y.link(guestLabel, guestBox, 'G', "Guest making the booking");
        A11y.link(roomLabel, roomBox, 'R', "Available room");
        A11y.link(checkInLabel, checkInSpinner, 'I', "Arrival date, year-month-day. Use up and down arrows to change.");
        A11y.link(checkOutLabel, checkOutSpinner, 'O', "Departure date, year-month-day. Use up and down arrows to change.");
        A11y.link(paymentLabel, paymentBox, 'P', "Payment method");
        A11y.link(extrasLabel, breakfastCheck, 'E', "Add breakfast for 50 Leones per night");
        A11y.describe(totalValue, "Total price", "Calculated total price");
        submit.setMnemonic(KeyEvent.VK_B);
        update.setMnemonic(KeyEvent.VK_U);
        checkIn.setMnemonic(KeyEvent.VK_K);
        checkOut.setMnemonic(KeyEvent.VK_T);
        cancel.setMnemonic(KeyEvent.VK_N);
        receipt.setMnemonic(KeyEvent.VK_C);
        clear.setMnemonic(KeyEvent.VK_L);
        delete.setMnemonic(KeyEvent.VK_D);

        JPanel buttons = new JPanel(new GridLayout(4, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(submit);
        buttons.add(update);
        buttons.add(checkIn);
        buttons.add(checkOut);
        buttons.add(cancel);
        buttons.add(receipt);
        buttons.add(delete);
        buttons.add(clear);

        // ===================== EVENTS =====================
        // ChangeListener / ItemListener / ActionListener: recalculate the price whenever an input changes
        checkInSpinner.addChangeListener(e -> updateTotal());
        checkOutSpinner.addChangeListener(e -> updateTotal());
        roomBox.addActionListener(e -> updateTotal());
        breakfastCheck.addItemListener(e -> updateTotal());

        submit.addActionListener(e -> {
            Booking booking = readForm(0);
            if (booking == null) {
                return;
            }
            Guest guest = (Guest) guestBox.getSelectedItem();
            Room room = (Room) roomBox.getSelectedItem();
            runAsync(() -> {
                if (bookingDAO.hasConflict(booking.getRoomId(), booking.getCheckIn(), booking.getCheckOut(), 0)) {
                    return -1;
                }
                return bookingDAO.insert(booking);
            }, id -> {
                if (id < 0) {
                    warn("That room is already booked for some of those dates.\nPlease choose other dates or another room.");
                    return;
                }
                highlightId = id; // highlight the new booking after reload
                javax.swing.JOptionPane.showMessageDialog(frame(), "Booking Successfully Created"
                        + "\nGuest: " + guest.getFullName()
                        + "\nRoom: " + room.getRoomNumber()
                        + "\nNights: " + booking.getNights()
                        + String.format("%nTotal: SLE %,.2f", booking.getTotal()));
                clearForm();
                refresh();
            });
        });

        update.addActionListener(e -> {
            if (selectedBooking == null) {
                warn("Select a booking in the table first.");
                return;
            }
            Booking booking = readForm(selectedBooking.getId());
            if (booking == null) {
                return;
            }
            booking.setId(selectedBooking.getId());
            runAsync(() -> {
                if (bookingDAO.hasConflict(booking.getRoomId(), booking.getCheckIn(), booking.getCheckOut(), booking.getId())) {
                    return false;
                }
                return bookingDAO.update(booking);
            }, ok -> {
                if (!ok) {
                    warn("That room is already booked for some of those dates.");
                    return;
                }
                highlightId = booking.getId();
                toast("Booking #" + booking.getId() + " updated", Toast.Type.SUCCESS);
                clearForm();
                refresh();
            });
        });

        checkIn.addActionListener(e -> changeStatus(Booking.BOOKED, Booking.CHECKED_IN, Room.OCCUPIED, "checked in"));
        checkOut.addActionListener(e -> changeStatus(Booking.CHECKED_IN, Booking.CHECKED_OUT, Room.AVAILABLE, "checked out"));
        cancel.addActionListener(e -> {
            if (selectedBooking != null && confirm("Cancel booking #" + selectedBooking.getId() + "?", "Cancel booking")) {
                changeStatus(Booking.BOOKED, Booking.CANCELLED, null, "cancelled");
            }
        });

        delete.addActionListener(e -> {
            if (selectedBooking == null) {
                warn("Select a booking in the table first.");
                return;
            }
            Booking b = selectedBooking;
            if (Booking.CHECKED_IN.equals(b.getStatus())) {
                warn("This guest is checked in. Check them out before deleting the booking.");
                return;
            }
            if (!confirm("Delete booking #" + b.getId() + " permanently?", "Delete booking")) {
                return;
            }
            runAsync(() -> bookingDAO.delete(b.getId()), ok -> {
                toast("Booking #" + b.getId() + " deleted", Toast.Type.INFO);
                clearForm();
                refresh();
            });
        });

        receipt.addActionListener(e -> {
            if (selectedBooking == null) {
                warn("Select a booking in the table first.");
            } else {
                new ReceiptDialog(frame(), selectedBooking).setVisible(true);
            }
        });

        clear.addActionListener(e -> clearForm());

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(shownBookings.get(table.convertRowIndexToModel(table.getSelectedRow())));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selectedBooking != null) {
                    new ReceiptDialog(frame(), selectedBooking).setVisible(true);
                }
            }
        });

        // ===================== LAYOUT =====================
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusPill());
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setMaxWidth(66);
        table.getColumnModel().getColumn(3).setPreferredWidth(175);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setMinWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        A11y.describe(table, "Bookings table", "List of bookings. Select one to edit, double-click for the receipt.");

        JPanel formBody = new JPanel(new BorderLayout(0, 18));
        formBody.setOpaque(false);
        formBody.add(panel, BorderLayout.NORTH);
        formBody.add(buttons, BorderLayout.CENTER);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 18));
        JPanel formHead = new JPanel(new GridLayout(2, 1));
        formHead.setOpaque(false);
        formHead.add(formTitle);
        formHead.add(new StyledLabel("Room price + extras are calculated live", StyledLabel.Style.SMALL));
        formCard.add(formHead, BorderLayout.NORTH);
        formCard.add(formBody, BorderLayout.CENTER);
        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.setOpaque(false);
        formHolder.add(formCard, BorderLayout.NORTH);
        formHolder.setPreferredSize(new Dimension(440, 0));

        // status filter "chips": toggle buttons in a ButtonGroup
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        ButtonGroup chipGroup = new ButtonGroup();
        for (String f : FILTERS) {
            JToggleButton chip = new JToggleButton(f.equals("All") ? "All" : Palette.pretty(f), f.equals("All"));
            chip.putClientProperty("JButton.buttonType", "roundRect");
            chip.addActionListener(e -> {
                statusFilter = f;
                applyFilter();
            });
            chipGroup.add(chip);
            chips.add(chip);
        }

        JPanel tableHead = new JPanel(new BorderLayout(12, 12));
        tableHead.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(new StyledLabel("All bookings", StyledLabel.Style.HEADING));
        titles.add(countLabel);
        tableHead.add(titles, BorderLayout.WEST);
        tableHead.add(searchField, BorderLayout.EAST);
        tableHead.add(chips, BorderLayout.SOUTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 14));
        tableCard.add(tableHead, BorderLayout.NORTH);
        tableCard.add(Tables.scroll(table), BorderLayout.CENTER);

        add(formHolder, BorderLayout.WEST);
        add(tableCard, BorderLayout.CENTER);
        clearForm();
    }

    @Override
    public String getTitle() {
        return "Bookings";
    }

    @Override
    public String getSubtitle() {
        return "Reservations, check-in, check-out and receipts";
    }

    @Override
    public String getIconName() {
        return "calendar";
    }

    /** Overridden to reload guests and rooms for the drop-downs as well as the bookings. */
    @Override
    public void refresh() {
        runAsync(() -> new Object[]{guestDAO.findAll(), roomDAO.findAll(), bookingDAO.findAll()}, data -> {
            @SuppressWarnings("unchecked") List<Guest> guests = (List<Guest>) data[0];
            @SuppressWarnings("unchecked") List<Room> rooms = (List<Room>) data[1];
            @SuppressWarnings("unchecked") List<Booking> bookings = (List<Booking>) data[2];

            Guest currentGuest = (Guest) guestBox.getSelectedItem();
            guestModel.removeAllElements();
            for (Guest g : guests) {
                guestModel.addElement(g);
            }
            if (currentGuest != null) {
                selectGuest(currentGuest.getId());
            }

            allRooms.clear();
            allRooms.addAll(rooms);
            loadAvailableRooms();

            allBookings.clear();
            allBookings.addAll(bookings);
            applyFilter();
            updateTotal();
        });
    }

    private void loadAvailableRooms() {
        roomModel.removeAllElements();
        for (Room r : allRooms) {
            if (Room.AVAILABLE.equals(r.getStatus())) {
                roomModel.addElement(r);
            }
        }
    }

    private void applyFilter() {
        String keyword = searchField.getText().trim().toLowerCase();
        shownBookings.clear();
        for (Booking b : allBookings) {
            boolean textMatch = keyword.isEmpty() || b.getGuestName().toLowerCase().contains(keyword)
                    || b.getRoomNumber().toLowerCase().contains(keyword);
            if (textMatch && ("All".equals(statusFilter) || statusFilter.equals(b.getStatus()))) {
                shownBookings.add(b);
            }
        }
        model.setRowCount(0);
        for (Booking b : shownBookings) {
            model.addRow(new Object[]{b.getId(), b.getGuestName(), b.getRoomNumber(),
                    b.getCheckIn().format(DATE) + " - " + b.getCheckOut().format(DATE)
                            + "  (" + b.getNights() + "n)",
                    String.format("SLE %,.0f", b.getTotal()), b.getStatus()});
        }
        Tables.revealRows(table);
        if (highlightId != null) {
            Tables.highlight(table, 0, highlightId);
            highlightId = null;
        }
        countLabel.setText(shownBookings.size() + " of " + allBookings.size() + " bookings");
    }

    private void changeStatus(String requiredStatus, String newStatus, String roomStatus, String verb) {
        if (selectedBooking == null) {
            warn("Select a booking in the table first.");
            return;
        }
        Booking b = selectedBooking;
        if (!requiredStatus.equals(b.getStatus())) {
            warn("Only bookings with status \"" + Palette.pretty(requiredStatus) + "\" can be " + verb + ".\n"
                    + "This booking is \"" + Palette.pretty(b.getStatus()) + "\".");
            return;
        }
        runAsync(() -> {
            bookingDAO.updateStatus(b.getId(), newStatus);
            if (roomStatus != null) {
                roomDAO.updateStatus(b.getRoomId(), roomStatus);
            }
            return true;
        }, ok -> {
            highlightId = b.getId();
            toast(b.getGuestName() + " " + verb + " (room " + b.getRoomNumber() + ")", Toast.Type.SUCCESS);
            clearForm();
            refresh();
        });
    }

    /** Validates the form and builds a Booking; returns null if something is wrong. */
    private Booking readForm(int bookingId) {
        try {
            checkInSpinner.commitEdit();
            checkOutSpinner.commitEdit();
        } catch (ParseException ex) {
            warn("Please enter dates as year-month-day, e.g. 2026-12-24.");
            return null;
        }
        Guest guest = (Guest) guestBox.getSelectedItem();
        Room room = (Room) roomBox.getSelectedItem();
        LocalDate in = toLocalDate(checkInSpinner);
        LocalDate out = toLocalDate(checkOutSpinner);
        if (guest == null) {
            warn("Choose a guest. New guests are registered on the Guests page.");
            return null;
        }
        if (room == null) {
            warn("Choose a room. Only available rooms are listed.");
            return null;
        }
        if (!out.isAfter(in)) {
            warn("Check-out must be after check-in.");
            return null;
        }
        if (bookingId == 0 && in.isBefore(LocalDate.now())) {
            warn("Check-in cannot be in the past.");
            return null;
        }
        long nights = out.toEpochDay() - in.toEpochDay();
        String status = selectedBooking != null ? selectedBooking.getStatus() : Booking.BOOKED;
        return new Booking(0, guest.getId(), room.getId(), in, out,
                Booking.calculateTotal(room.getPrice(), nights, breakfastCheck.isSelected()),
                (String) paymentBox.getSelectedItem(), status, breakfastCheck.isSelected());
    }

    private void fillForm(Booking b) {
        selectedBooking = b;
        selectGuest(b.getGuestId());
        Room room = null;
        for (int i = 0; i < roomModel.getSize(); i++) {
            if (roomModel.getElementAt(i).getId() == b.getRoomId()) {
                room = roomModel.getElementAt(i);
            }
        }
        if (room == null) { // the booked room may be occupied - add it so it can be shown
            for (Room r : allRooms) {
                if (r.getId() == b.getRoomId()) {
                    room = r;
                    roomModel.addElement(r);
                }
            }
        }
        roomBox.setSelectedItem(room);
        checkInSpinner.setValue(toDate(b.getCheckIn()));
        checkOutSpinner.setValue(toDate(b.getCheckOut()));
        paymentBox.setSelectedItem(b.getPaymentMethod());
        breakfastCheck.setSelected(b.isBreakfast());
        formTitle.setText("Booking #" + b.getId() + " · " + Palette.pretty(b.getStatus()));
        setEditing(true);
        updateTotal();
    }

    private void clearForm() {
        selectedBooking = null;
        table.clearSelection();
        loadAvailableRooms();
        if (guestModel.getSize() > 0) {
            guestBox.setSelectedIndex(0);
        }
        if (roomModel.getSize() > 0) {
            roomBox.setSelectedIndex(0);
        }
        checkInSpinner.setValue(toDate(LocalDate.now()));
        checkOutSpinner.setValue(toDate(LocalDate.now().plusDays(1)));
        paymentBox.setSelectedIndex(0);
        breakfastCheck.setSelected(false);
        formTitle.setText("New booking");
        setEditing(false);
        updateTotal();
    }

    private void setEditing(boolean editing) {
        submit.setEnabled(!editing);
        update.setEnabled(editing);
        checkIn.setEnabled(editing);
        checkOut.setEnabled(editing);
        cancel.setEnabled(editing);
        receipt.setEnabled(editing);
        delete.setEnabled(editing);
    }

    /** Recalculates nights and total, and animates the total to its new value. */
    private void updateTotal() {
        Room room = (Room) roomBox.getSelectedItem();
        long nights = toLocalDate(checkOutSpinner).toEpochDay() - toLocalDate(checkInSpinner).toEpochDay();
        if (nights <= 0) {
            nightsValue.setText("Check-out must be after check-in");
            nightsValue.setFixedColor(Palette.DANGER);
            animateTotal(0);
            return;
        }
        nightsValue.setFixedColor(null);
        nightsValue.setText(nights + (nights == 1 ? " night" : " nights"));
        animateTotal(room == null ? 0 : Booking.calculateTotal(room.getPrice(), nights, breakfastCheck.isSelected()));
    }

    private void animateTotal(double target) {
        if (totalAnim != null) {
            totalAnim.stop();
        }
        double from = shownTotal;
        totalAnim = Animator.animate(500, p -> {
            shownTotal = from + (target - from) * p;
            totalValue.setText(String.format("SLE %,.0f", shownTotal));
        });
        totalValue.getAccessibleContext().setAccessibleDescription(String.format("Total %.0f Leones", target));
    }

    private void selectGuest(int guestId) {
        for (int i = 0; i < guestModel.getSize(); i++) {
            if (guestModel.getElementAt(i).getId() == guestId) {
                guestBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private static JSpinner dateSpinner(int daysFromToday) {
        SpinnerDateModel dateModel = new SpinnerDateModel(toDate(LocalDate.now().plusDays(daysFromToday)),
                null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(dateModel);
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
