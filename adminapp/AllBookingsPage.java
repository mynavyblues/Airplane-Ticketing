package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.adminapp.AdminUI.*;

public class AllBookingsPage {
    private final JFrame frame;
    private final Runnable refreshAll;

    public AllBookingsPage(JFrame frame, Runnable refreshAll) {
        this.frame = frame;
        this.refreshAll = refreshAll;
    }

    public JPanel build() {
        JPanel page = page("Tab 3 - All Bookings", "View every booking and cancel confirmed bookings");
        JPanel inner = body(page);
        JPanel msg = banner();
        inner.add(msg);
        inner.add(Box.createVerticalStrut(12));

        String[] cols = {"ID", "User ID", "Flight", "Passenger", "Route", "Departure", "Seat", "Price", "Status"};
        DefaultTableModel model = new DefaultTableModel(bookingRows(), cols) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = table(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 380));
        JPanel tableWrap = new RoundedPanel(10, CARD_BG);
        tableWrap.setLayout(new BorderLayout());
        tableWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableWrap.add(scroll, BorderLayout.CENTER);
        inner.add(tableWrap);
        inner.add(Box.createVerticalStrut(14));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton cancelBtn = dangerButton("Cancel Selected Booking");
        JButton refreshBtn = ghostButton("Refresh");
        actions.add(cancelBtn);
        actions.add(refreshBtn);
        inner.add(actions);

        refreshBtn.addActionListener(e -> model.setDataVector(bookingRows(), cols));

        cancelBtn.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
                showBanner(msg, false, "Please select a booking to cancel.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selected);
            String status = String.valueOf(model.getValueAt(modelRow, 8));
            if (!"confirmed".equalsIgnoreCase(status)) {
                showBanner(msg, false, "Only confirmed bookings can be cancelled.");
                return;
            }
            int bookingId = (Integer) model.getValueAt(modelRow, 0);
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Cancel booking #" + bookingId + "?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            boolean cancelled = Database.cancelBooking(bookingId);
            if (cancelled) {
                model.setDataVector(bookingRows(), cols);
                showBanner(msg, true, "Booking #" + bookingId + " cancelled.");
                refreshAll.run();
            } else {
                showBanner(msg, false, "Could not cancel booking. It may already be cancelled.");
            }
        });

        return scrollWrap(page);
    }

    private Object[][] bookingRows() {
        List<Database.Booking> bookings = Database.getAllBookings();
        Object[][] rows = new Object[bookings.size()][9];
        for (int i = 0; i < bookings.size(); i++) {
            Database.Booking b = bookings.get(i);
            rows[i] = new Object[]{b.id, b.userId, b.flightNo, b.passengerName, b.route(),
                    b.departure, b.seatNo, String.format("%.2f", b.price), b.status};
        }
        return rows;
    }
}
