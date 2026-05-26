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
    private final JFrame        frame;
    private final Runnable      onBookingsChanged;

    public BookingsPage(Database.User user, JFrame frame, Runnable onBookingsChanged) {
        this.currentUser      = user;
        this.frame            = frame;
        this.onBookingsChanged = onBookingsChanged;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Bookings", "View, cancel, or change the schedule of your booked flights"));
        inner.add(Box.createVerticalStrut(20));

        // Banner
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        banner.setVisible(false);
        JLabel bannerText = new JLabel("");
        bannerText.setFont(F_PLAIN);
        banner.add(bannerText);
        inner.add(banner);
        inner.add(Box.createVerticalStrut(10));

        // Load bookings
        List<Database.Booking> bookings = currentUser != null
                ? Database.getBookingsForUser(currentUser.id)
                : List.of();

        String[] cols = {"#", "Flight", "Passenger", "Route", "Date", "Time", "Seat", "Price", "Status"};
        Object[][] rows = buildRows(bookings, cols.length);

        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(F_LABEL);
        table.getTableHeader().setBackground(new Color(248, 249, 251));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        // Color-code the Status column
        table.getColumnModel().getColumn(8).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(
                        JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                    setBorder(new EmptyBorder(0, 10, 0, 10));
                    String s = val == null ? "" : val.toString();
                    setBackground(sel ? BLUE_LIGHT : (row % 2 == 0 ? CARD_BG : new Color(250, 251, 253)));
                    switch (s.toLowerCase()) {
                        case "confirmed"        -> setForeground(SUCCESS_FG);
                        case "cancelled"        -> setForeground(ERROR_FG);
                        case "pending_payment"  -> setForeground(new Color(146, 64, 14));
                        default                 -> setForeground(TEXT_MAIN);
                    }
                    return this;
                }
            });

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

        // ── Action buttons ────────────────────────────────────────────────────
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton changeBtn  = blueButton("Change Schedule");
        JButton cancelBtn  = ghostButton("Cancel Booking");
        cancelBtn.setForeground(ERROR_FG);
        JButton refreshBtn = ghostButton("Refresh");

        buttonRow.add(changeBtn);
        buttonRow.add(cancelBtn);
        buttonRow.add(refreshBtn);
        inner.add(buttonRow);

        // ── Change Schedule ───────────────────────────────────────────────────
        changeBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                showBanner(banner, bannerText, false, "Please select a booking to reschedule.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selectedRow);
            String status = String.valueOf(model.getValueAt(modelRow, 8));
            if (!"confirmed".equalsIgnoreCase(status)) {
                showBanner(banner, bannerText, false,
                        "Only confirmed bookings can be rescheduled. "
                        + "Pending payment, pending reschedule, and cancelled bookings cannot be changed.");
                return;
            }
            int bookingId        = (Integer) model.getValueAt(modelRow, 0);
            String currentFlight = String.valueOf(model.getValueAt(modelRow, 1));
            String currentRoute  = String.valueOf(model.getValueAt(modelRow, 3));
            String currentSeat   = String.valueOf(model.getValueAt(modelRow, 6));
            showChangeScheduleDialog(bookingId, currentFlight, currentRoute,
                    currentSeat, banner, bannerText, model, cols, bookings);
        });

        // ── Cancel Booking ────────────────────────────────────────────────────
        cancelBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                showBanner(banner, bannerText, false, "Please select a booking to cancel.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selectedRow);
            String status = String.valueOf(model.getValueAt(modelRow, 8));
            if (!"confirmed".equalsIgnoreCase(status) && !"pending_payment".equalsIgnoreCase(status)) {
                showBanner(banner, bannerText, false, "This booking cannot be cancelled.");
                return;
            }
            int bookingId = (Integer) model.getValueAt(modelRow, 0);
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Cancel booking #" + bookingId + "?\nThis cannot be undone.",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return Database.cancelBooking(bookingId); }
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

        // ── Refresh ───────────────────────────────────────────────────────────
        refreshBtn.addActionListener(e -> onBookingsChanged.run());

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ── Change Schedule dialog ────────────────────────────────────────────────
    private void showChangeScheduleDialog(int bookingId, String currentFlight,
                                          String currentRoute, String currentSeat,
                                          JPanel banner, JLabel bannerText,
                                          DefaultTableModel model, String[] cols,
                                          List<Database.Booking> bookings) {
        List<Database.Flight> flights = Database.getAllFlights();

        // Only show flights that have available seats and are not the current flight
        List<Database.Flight> available = flights.stream()
                .filter(f -> f.seats > 0 && !f.flightNo.equals(currentFlight))
                .toList();

        if (available.isEmpty()) {
            showBanner(banner, bannerText, false, "No other flights are available for rescheduling right now.");
            return;
        }

        // Build dialog
        JDialog dialog = new JDialog(frame, "Change Schedule — Booking #" + bookingId, true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);
        dialog.setMinimumSize(new Dimension(520, 380));

        // Header
        JPanel top = new JPanel();
        top.setBackground(BLUE);
        top.setBorder(new EmptyBorder(14, 20, 14, 20));
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Change Schedule");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE); title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Booking #" + bookingId + "  ·  Currently: " + currentFlight + " (" + currentRoute + ")");
        sub.setFont(F_SMALL); sub.setForeground(new Color(255, 255, 255, 200));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title); top.add(Box.createVerticalStrut(4)); top.add(sub);
        dialog.add(top, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Current booking info card
        RoundedPanel currentCard = new RoundedPanel(8, new Color(250, 251, 253));
        currentCard.setLayout(new GridLayout(1, 3, 12, 0));
        currentCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        currentCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        currentCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        currentCard.add(infoCell("Current Flight",  currentFlight));
        currentCard.add(infoCell("Current Route",   currentRoute));
        currentCard.add(infoCell("Current Seat",    currentSeat));
        body.add(currentCard);
        body.add(Box.createVerticalStrut(18));

        // New flight dropdown
        String[] options = available.stream().map(f ->
                f.flightNo + "  |  " + f.origin + " → " + f.destination
                + "  |  " + f.departure + "  |  " + f.seats + " seats"
        ).toArray(String[]::new);

        JComboBox<String> flightCombo = styledCombo(options);
        flightCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        flightCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(labeledComp("New Flight", flightCombo));
        body.add(Box.createVerticalStrut(12));

        // New seat field — pre-filled with current seat
        JTextField seatField = styledField("e.g. 12A");
        seatField.setText(currentSeat);
        seatField.setAlignmentX(Component.LEFT_ALIGNMENT);
        seatField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(labeledComp("New Seat Number", seatField));
        body.add(Box.createVerticalStrut(6));

        JLabel seatNote = new JLabel("Leave the seat as-is or enter a new one for the selected flight.");
        seatNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        seatNote.setForeground(TEXT_MUTED); seatNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(seatNote);
        body.add(Box.createVerticalStrut(16));

        // Inline error label
        JLabel errorLbl = new JLabel(" ");
        errorLbl.setFont(F_SMALL); errorLbl.setForeground(ERROR_FG);
        errorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(errorLbl);

        dialog.add(body, BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(new EmptyBorder(0, 16, 16, 16));

        JButton confirmBtn = blueButton("Submit Request");
        JButton cancelDlg  = ghostButton("Cancel");
        bottom.add(cancelDlg); bottom.add(confirmBtn);
        dialog.add(bottom, BorderLayout.SOUTH);

        cancelDlg.addActionListener(e -> dialog.dispose());

        confirmBtn.addActionListener(e -> {
            String newSeat = seatField.getText().trim().toUpperCase();
            Database.Flight newFlight = available.get(flightCombo.getSelectedIndex());

            // Validate seat format and row range
            if (!newSeat.matches("[1-9][0-9]?[0-9]?[A-F]")) {
                errorLbl.setText("Invalid seat format. Use row + letter, e.g. 12A.");
                return;
            }
            int rowNum = Integer.parseInt(newSeat.replaceAll("[A-F]$", ""));
            if (rowNum < 1 || rowNum > 60) {
                errorLbl.setText("Row must be between 1 and 60.");
                return;
            }
            // Check seat not taken on the new flight
            if (Database.isSeatTaken(newFlight.id, newSeat)) {
                errorLbl.setText("Seat " + newSeat + " is already taken on " + newFlight.flightNo + ". Try another.");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(dialog,
                    "<html>Request schedule change for booking <b>#" + bookingId + "</b>?<br><br>"
                    + "<b>New flight:</b> " + newFlight.flightNo + "  —  "
                    + newFlight.origin + " → " + newFlight.destination + "<br>"
                    + "Departure: " + newFlight.departure + "<br>"
                    + "New Seat: <b>" + newSeat + "</b><br><br>"
                    + "Your request will be reviewed by an admin before the change takes effect.</html>",
                    "Confirm Reschedule Request",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            confirmBtn.setEnabled(false);
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() {
                    return Database.requestReschedule(bookingId, newFlight.id, newSeat);
                }
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    confirmBtn.setEnabled(true);
                    try {
                        if (get()) {
                            dialog.dispose();
                            showBanner(banner, bannerText, true,
                                    "Reschedule request submitted for booking #" + bookingId
                                    + " → " + newFlight.flightNo + " (" + newFlight.origin
                                    + " → " + newFlight.destination + "), Seat " + newSeat
                                    + ". Awaiting admin approval.");
                            onBookingsChanged.run();
                        } else {
                            errorLbl.setText("Request failed. Please try again.");
                        }
                    } catch (Exception ex) {
                        errorLbl.setText("Database error. Please try again.");
                        ex.printStackTrace();
                    }
                }
            }.execute();
        });

        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private Object[][] buildRows(List<Database.Booking> bookings, int colCount) {
        Object[][] rows = new Object[bookings.size()][colCount];
        for (int i = 0; i < bookings.size(); i++) {
            Database.Booking b = bookings.get(i);
            rows[i] = new Object[]{b.id, b.flightNo, b.passengerName, b.route(),
                    b.departureDate(), b.departureTime(), b.seatNo,
                    String.format("%.2f", b.price), b.status};
        }
        return rows;
    }
}