package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.GuestDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import com.hotel.view.components.StatCard;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Overview screen built with a GridLayout of StatCards. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final RoomDAO roomDAO = new RoomDAO();
    private final GuestDAO guestDAO = new GuestDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final StatCard totalRooms = new StatCard("Total rooms", new Color(25, 118, 210));
    private final StatCard availableRooms = new StatCard("Available rooms", new Color(46, 125, 50));
    private final StatCard occupiedRooms = new StatCard("Occupied rooms", new Color(230, 81, 0));
    private final StatCard guests = new StatCard("Registered guests", new Color(106, 27, 154));
    private final StatCard activeBookings = new StatCard("Active bookings", new Color(0, 121, 107));
    private final StatCard revenue = new StatCard("Revenue (SLE)", new Color(55, 71, 79));
    private final JLabel updated = new JLabel(" ");

    public DashboardPanel() {
        super(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.add(totalRooms);
        grid.add(availableRooms);
        grid.add(occupiedRooms);
        grid.add(guests);
        grid.add(activeBookings);
        grid.add(revenue);
        add(grid, BorderLayout.CENTER);
        add(updated, BorderLayout.SOUTH);
        getAccessibleContext().setAccessibleName("Dashboard summary");
    }

    @Override
    public void refresh() {
        try {
            totalRooms.setValue(String.valueOf(roomDAO.countAll()));
            availableRooms.setValue(String.valueOf(roomDAO.countByStatus(Room.AVAILABLE)));
            occupiedRooms.setValue(String.valueOf(roomDAO.countByStatus(Room.OCCUPIED)));
            guests.setValue(String.valueOf(guestDAO.countAll()));
            activeBookings.setValue(String.valueOf(bookingDAO.countActive()));
            revenue.setValue(String.format("%,.2f", bookingDAO.totalRevenue()));
            updated.setText("Last updated: "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
