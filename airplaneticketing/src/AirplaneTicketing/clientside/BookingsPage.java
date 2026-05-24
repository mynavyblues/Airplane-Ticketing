package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.clientside.UIComponents.*;

public class BookingsPage {

    private final Database.User currentUser;
    private final JFrame frame;
    private final Runnable onBookingsChanged;

    public BookingsPage(Database.User user, JFrame frame, Runnable onBookingsChanged) {
        this.currentUser = user;
        this.frame = frame;
        this.onBookingsChanged = onBookingsChanged;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Bookings", "View and manage your booked flights"));
        inner.add(Box.createVerticalStrut(20));

        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        banner.setVisible(false);
        JLabel bannerText = new JLabel("");
        bannerText.setFont(F_PLAIN);
        banner.add(bannerText);
        inner.add(banner);
        inner.add(Box.createVerticalStrut(10));

        List<Database.Booking> bookings = currentUser != null
                ? Database.getBookingsForUser(currentUser.id)
                : List.of();

        String[] cols = {"#", "Flight", "Passenger", "Route", "Date", "Time", "Seat", "Price", "Status"};
        Object[][] rows = new Object[bookings.size()][cols.length];
        for (int i = 0; i < bookings.size(); i++) {
            Database.Booking b = bookings.get(i);
            rows[i] = new Object[]{
                    b.id,
                    b.flightNo,
                    b.passengerName,
                    b.route(),
                    b.departureDate(),
                    b.departureTime(),
                    b.seatNo,
                    String.format("%.2f", b.price),
                    b.status
            };
        }

        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFont(F_PLAIN);
        table.setRowHeight(36);
        table.setGridColor(new Color(235, 238, 244));
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_MAIN);
        table.setSelectionBackground(BLUE_LIGHT);
        table.setSelectionForeground(TEXT_MAIN);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(F_LABEL);
        table.getTableHeader().setBackground(new Color(248, 249, 251));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 340));
        scroll.getViewport().setBackground(CARD_BG);

        RoundedPanel tableCard = new RoundedPanel(10, CARD_BG);
        tableCard.setLayout(new BorderLayout());
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableCard.add(scroll, BorderLayout.CENTER);
        inner.add(tableCard);
        inner.add(Box.createVerticalStrut(16));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelBtn = ghostButton("Cancel Selected");
        cancelBtn.setForeground(ERROR_FG);
        cancelBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                showBanner(banner, bannerText, false, "Please select a booking to cancel.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);
            String status = String.valueOf(model.getValueAt(modelRow, 8));
            if (!"confirmed".equalsIgnoreCase(status)) {
                showBanner(banner, bannerText, false, "Only confirmed bookings can be cancelled.");
                return;
            }

            int bookingId = (Integer) model.getValueAt(modelRow, 0);
            int choice = JOptionPane.showConfirmDialog(
                    frame,
                    "Cancel booking #" + bookingId + "?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() {
                    return Database.cancelBooking(bookingId);
                }

                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            showBanner(banner, bannerText, true, "Booking #" + bookingId + " cancelled.");
                            onBookingsChanged.run();
                        } else {
                            showBanner(banner, bannerText, false, "Cancellation failed. Please try again.");
                        }
                    } catch (Exception ex) {
                        showBanner(banner, bannerText, false, "Database error. Please try again.");
                        ex.printStackTrace();
                    }
                }
            }.execute();
        });

        JButton refreshBtn = blueButton("Refresh");
        refreshBtn.addActionListener(e -> onBookingsChanged.run());

        buttonRow.add(cancelBtn);
        buttonRow.add(refreshBtn);
        inner.add(buttonRow);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }
}
