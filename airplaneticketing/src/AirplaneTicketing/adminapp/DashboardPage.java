package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.adminapp.AdminUI.*;

public class DashboardPage {
    private final CardLayout cardLayout;
    private final JPanel pageContainer;

    public DashboardPage(CardLayout cardLayout, JPanel pageContainer) {
        this.cardLayout = cardLayout;
        this.pageContainer = pageContainer;
    }

    public JPanel build() {
        JPanel page = page("Admin Dashboard", "Live database overview");
        JPanel inner = body(page);

        List<Database.Flight> flights = Database.getAllFlights();
        List<Database.Booking> bookings = Database.getAllBookings();
        long confirmed = bookings.stream().filter(b -> "confirmed".equalsIgnoreCase(b.status)).count();
        long full = flights.stream().filter(f -> f.seats <= 0).count();

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(stat("Total Flights", String.valueOf(flights.size()), ADM_LIGHT, ADM_ACCENT));
        stats.add(stat("Total Bookings", String.valueOf(bookings.size()), BLUE_LIGHT, BLUE));
        stats.add(stat("Confirmed", String.valueOf(confirmed), SUCCESS_BG, SUCCESS_FG));
        stats.add(stat("Full Flights", String.valueOf(full), ERROR_BG, ERROR_FG));
        inner.add(stats);
        inner.add(Box.createVerticalStrut(24));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton flightsBtn = accentButton("Manage Flights");
        flightsBtn.addActionListener(e -> cardLayout.show(pageContainer, "flights"));
        JButton bookingsBtn = ghostButton("View All Bookings");
        bookingsBtn.addActionListener(e -> cardLayout.show(pageContainer, "allbookings"));
        actions.add(flightsBtn);
        actions.add(bookingsBtn);
        inner.add(actions);
        inner.add(Box.createVerticalStrut(24));

        inner.add(pageTitle("Recent Bookings"));
        inner.add(Box.createVerticalStrut(12));
        String[] cols = {"ID", "Flight", "Passenger", "Route", "Date", "Seat", "Status"};
        int count = Math.min(bookings.size(), 6);
        Object[][] rows = new Object[count][cols.length];
        for (int i = 0; i < count; i++) {
            Database.Booking b = bookings.get(i);
            rows[i] = new Object[]{b.id, b.flightNo, b.passengerName, b.route(), b.departureDate(), b.seatNo, b.status};
        }
        inner.add(tableCard(new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }));

        return scrollWrap(page);
    }

    private JPanel stat(String label, String value, Color bg, Color fg) {
        RoundedPanel card = new RoundedPanel(10, bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 26));
        v.setForeground(fg);
        JLabel l = new JLabel(label);
        l.setFont(F_SMALL);
        l.setForeground(TEXT_MUTED);
        card.add(v);
        card.add(Box.createVerticalStrut(4));
        card.add(l);
        return card;
    }
}
