package com.hotel.view;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.DashboardDAO;
import com.hotel.model.Booking;
import com.hotel.model.Staff;
import com.hotel.ui.Avatar;
import com.hotel.ui.BarChart;
import com.hotel.ui.DonutChart;
import com.hotel.ui.Palette;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StatCard;
import com.hotel.ui.StatusPill;
import com.hotel.ui.StyledLabel;

import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Overview of the hotel: key numbers, occupancy, revenue and the latest bookings. */
public class DashboardPage extends BasePage {

    private static final Color[] BAR_COLORS = {Palette.PRIMARY, Palette.CYAN, Palette.PINK, Palette.WARNING, Palette.SUCCESS};

    private final Staff user;
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final StatCard revenueCard = new StatCard("Total revenue", "money", Palette.PRIMARY);
    private final StatCard activeCard = new StatCard("Active bookings", "calendar", Palette.INFO);
    private final StatCard availableCard = new StatCard("Available rooms", "bed", Palette.SUCCESS);
    private final StatCard guestsCard = new StatCard("Registered guests", "users", Palette.PINK);

    private final DonutChart occupancy = new DonutChart();
    private final StyledLabel occupiedLegend = legend("Occupied", Palette.PRIMARY);
    private final StyledLabel availableLegend = legend("Available", Palette.SUCCESS);
    private final StyledLabel maintenanceLegend = legend("Maintenance", Palette.WARNING);
    private final BarChart revenueChart = new BarChart(v -> String.format("SLE %,.0f", v));
    private final DefaultListModel<Booking> recentModel = new DefaultListModel<>();
    private final JList<Booking> recentList = new JList<>(recentModel);

    public DashboardPage(Staff user) {
        this.user = user;

        // ----- row 1: four statistic cards (GridLayout) -----
        JPanel stats = new JPanel(new GridLayout(1, 4, 8, 8));
        stats.setOpaque(false);
        stats.add(revenueCard);
        stats.add(activeCard);
        stats.add(availableCard);
        stats.add(guestsCard);

        // ----- row 2: occupancy ring, revenue chart, recent bookings -----
        JPanel legendPanel = new JPanel(new GridLayout(3, 1, 0, 6));
        legendPanel.setOpaque(false);
        legendPanel.add(occupiedLegend);
        legendPanel.add(availableLegend);
        legendPanel.add(maintenanceLegend);
        JPanel occupancyBody = new JPanel(new BorderLayout(0, 16));
        occupancyBody.setOpaque(false);
        occupancyBody.add(occupancy, BorderLayout.CENTER);
        occupancyBody.add(legendPanel, BorderLayout.SOUTH);

        JPanel chartBody = new JPanel(new BorderLayout());
        chartBody.setOpaque(false);
        chartBody.setBorder(new EmptyBorder(8, 0, 0, 0));
        chartBody.add(revenueChart, BorderLayout.NORTH);

        recentList.setCellRenderer(new RecentBookingRenderer());
        recentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recentList.setOpaque(false);
        recentList.getAccessibleContext().setAccessibleName("Recent bookings");
        JScrollPane recentScroll = new JScrollPane(recentList, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        recentScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        recentScroll.setOpaque(false);
        recentScroll.getViewport().setOpaque(false);

        JPanel lower = new JPanel(new GridLayout(1, 3, 8, 8));
        lower.setOpaque(false);
        lower.add(card("Room occupancy", "Share of rooms occupied right now", occupancyBody));
        lower.add(card("Revenue by room type", "All bookings except cancelled", chartBody));
        lower.add(card("Recent bookings", "Newest reservations first", recentScroll));

        add(stats, BorderLayout.NORTH);
        add(lower, BorderLayout.CENTER);
    }

    @Override
    public String getTitle() {
        return "Dashboard";
    }

    @Override
    public String getSubtitle() {
        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        return greeting + ", " + user.getFullName() + ". Here is today's overview.";
    }

    @Override
    public String getIconName() {
        return "dashboard";
    }

    @Override
    public void refresh() {
        runAsync(() -> new Object[]{dashboardDAO.loadStats(), dashboardDAO.revenueByRoomType(), bookingDAO.findRecent(6)},
                data -> {
                    DashboardDAO.Stats s = (DashboardDAO.Stats) data[0];
                    @SuppressWarnings("unchecked") Map<String, Double> revenue = (Map<String, Double>) data[1];
                    @SuppressWarnings("unchecked") List<Booking> recent = (List<Booking>) data[2];

                    revenueCard.setValue(s.revenue(), true, "Cancelled not counted");
                    activeCard.setValue(s.activeBookings(), false, "Booked or checked in");
                    availableCard.setValue(s.availableRooms(), false, "of " + s.totalRooms() + " rooms");
                    guestsCard.setValue(s.guests(), false, "In the guest register");

                    occupancy.setValue((float) s.occupancyRate(), "occupied");
                    occupiedLegend.setText("Occupied  " + s.occupiedRooms());
                    availableLegend.setText("Available  " + s.availableRooms());
                    maintenanceLegend.setText("Maintenance  " + s.maintenanceRooms());

                    List<BarChart.Bar> bars = new ArrayList<>();
                    int i = 0;
                    for (Map.Entry<String, Double> e : revenue.entrySet()) {
                        bars.add(new BarChart.Bar(e.getKey(), e.getValue(), BAR_COLORS[i++ % BAR_COLORS.length]));
                    }
                    revenueChart.setData(bars);

                    recentModel.clear();
                    for (Booking b : recent) {
                        recentModel.addElement(b);
                    }
                });
    }

    private static StyledLabel legend(String text, Color color) {
        StyledLabel label = new StyledLabel(text, StyledLabel.Style.MUTED);
        label.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
                g.setColor(color);
                ((java.awt.Graphics2D) g).setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.fillOval(x, y + 1, 10, 10);
            }

            @Override
            public int getIconWidth() {
                return 10;
            }

            @Override
            public int getIconHeight() {
                return 12;
            }
        });
        label.setIconTextGap(10);
        return label;
    }

    /** Draws each recent booking as a row: avatar, name, room / dates and a status pill. */
    private static class RecentBookingRenderer extends JPanel implements ListCellRenderer<Booking> {

        private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("d MMM");
        private final Avatar avatar = new Avatar("", 36);
        private final StyledLabel name = new StyledLabel("", StyledLabel.Style.STRONG);
        private final StyledLabel detail = new StyledLabel("", StyledLabel.Style.SMALL);
        private final StatusPill pill = new StatusPill();

        RecentBookingRenderer() {
            super(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(8, 4, 8, 4));
            JPanel text = new JPanel(new GridLayout(2, 1));
            text.setOpaque(false);
            text.add(name);
            text.add(detail);
            JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            pillHolder.setOpaque(false);
            pillHolder.add(pill);
            add(avatar, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            add(pillHolder, BorderLayout.EAST);
        }

        /** Narrow preferred width so the list always fits its card (no sideways scrolling). */
        @Override
        public java.awt.Dimension getPreferredSize() {
            java.awt.Dimension d = super.getPreferredSize();
            return new java.awt.Dimension(120, d.height);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Booking> list, Booking b, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            avatar.setName(b.getGuestName());
            name.setText(b.getGuestName());
            detail.setText("Room " + b.getRoomNumber() + "  ·  " + b.getCheckIn().format(D) + " - "
                    + b.getCheckOut().format(D));
            pill.setStatus(b.getStatus());
            setOpaque(isSelected);
            setBackground(list.getSelectionBackground());
            ((JComponent) this).getAccessibleContext().setAccessibleName(
                    b.getGuestName() + ", room " + b.getRoomNumber() + ", " + Palette.pretty(b.getStatus()));
            return this;
        }
    }
}
