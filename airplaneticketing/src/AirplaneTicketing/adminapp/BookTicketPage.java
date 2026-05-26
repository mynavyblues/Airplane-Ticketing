package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.adminapp.AdminUI.*;

/**
 * Admin Tab 2 — Payment Confirmation Queue.
 * Shows all bookings with status 'pending_payment'.
 * Admin reviews the payment reference number submitted by the client
 * and either confirms (marks booking confirmed + payment paid)
 * or rejects (cancels booking + restores seat + marks payment refunded).
 */
public class BookTicketPage {

    private final JFrame   frame;
    private final Runnable refreshAll;

    public BookTicketPage(JFrame frame, Runnable refreshAll) {
        this.frame      = frame;
        this.refreshAll = refreshAll;
    }

    public JPanel build() {
        JPanel page = page("Tab 2 - Payment Confirmation", "Review client payment submissions and confirm or reject");
        JPanel inner = body(page);

        JPanel msg = banner();
        inner.add(msg);
        inner.add(Box.createVerticalStrut(12));

        JLabel note = new JLabel("<html><i>Clients submit a payment reference number (receipt / GCash ref / bank ref) "
                + "after choosing their payment method. Verify the reference against your payment records, "
                + "then confirm or reject below.</i></html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(TEXT_MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(note);
        inner.add(Box.createVerticalStrut(16));

        String[] cols = {"Booking #", "Client ID", "Flight", "Passenger", "Route",
                         "Departure", "Seat", "Amount (₱)", "Pay Method", "Reference No.", "Submitted"};
        DefaultTableModel model = new DefaultTableModel(pendingRows(), cols) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = table(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(9).setPreferredWidth(180);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 300));

        RoundedPanel tableWrap = new RoundedPanel(10, CARD_BG);
        tableWrap.setLayout(new BorderLayout());
        tableWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableWrap.add(scroll, BorderLayout.CENTER);

        inner.add(pageTitle("Pending Payment Approvals"));
        inner.add(Box.createVerticalStrut(10));
        inner.add(tableWrap);
        inner.add(Box.createVerticalStrut(16));

        // Detail card
        RoundedPanel detailCard = new RoundedPanel(10, new Color(237, 233, 254));
        detailCard.setLayout(new GridLayout(2, 4, 12, 8));
        detailCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        detailCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        detailCard.setVisible(false);

        JLabel dBooking   = cell("Booking #",  "—"); JLabel dPassenger = cell("Passenger",   "—");
        JLabel dFlight    = cell("Flight",     "—"); JLabel dRoute     = cell("Route",        "—");
        JLabel dAmount    = cell("Amount",     "—"); JLabel dMethod    = cell("Pay Method",   "—");
        JLabel dRef       = cell("Reference",  "—"); JLabel dSeat      = cell("Seat",         "—");
        detailCard.add(dBooking); detailCard.add(dPassenger);
        detailCard.add(dFlight);  detailCard.add(dRoute);
        detailCard.add(dAmount);  detailCard.add(dMethod);
        detailCard.add(dRef);     detailCard.add(dSeat);
        inner.add(detailCard);
        inner.add(Box.createVerticalStrut(14));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int sel = table.getSelectedRow();
            if (sel < 0) { detailCard.setVisible(false); return; }
            int row = table.convertRowIndexToModel(sel);
            dBooking.setText(  html("Booking #",    String.valueOf(model.getValueAt(row, 0))));
            dPassenger.setText(html("Passenger",     String.valueOf(model.getValueAt(row, 3))));
            dFlight.setText(   html("Flight",        String.valueOf(model.getValueAt(row, 2))));
            dRoute.setText(    html("Route",         String.valueOf(model.getValueAt(row, 4))));
            dAmount.setText(   html("Amount",        "₱" + model.getValueAt(row, 7)));
            dMethod.setText(   html("Pay Method",    String.valueOf(model.getValueAt(row, 8))));
            dRef.setText(      html("Reference No.", String.valueOf(model.getValueAt(row, 9))));
            dSeat.setText(     html("Seat",          String.valueOf(model.getValueAt(row, 6))));
            detailCard.setVisible(true);
            detailCard.revalidate();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false); actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton confirmBtn = accentButton("✓  Confirm Payment");
        confirmBtn.setBackground(new Color(22, 128, 72));
        JButton rejectBtn  = dangerButton("✕  Reject & Cancel");
        JButton refreshBtn = ghostButton("Refresh");
        actions.add(confirmBtn); actions.add(rejectBtn); actions.add(refreshBtn);
        inner.add(actions);

        confirmBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) { showBanner(msg, false, "Please select a booking to confirm."); return; }
            int row = table.convertRowIndexToModel(sel);
            int bookingId = (Integer) model.getValueAt(row, 0);
            String ref    = String.valueOf(model.getValueAt(row, 9));
            String pass   = String.valueOf(model.getValueAt(row, 3));

            int choice = JOptionPane.showConfirmDialog(frame,
                    "<html>Confirm payment for booking <b>#" + bookingId + "</b>?<br>"
                    + "Passenger: <b>" + pass + "</b><br>Reference No: <b>" + ref + "</b><br><br>"
                    + "Ensure you have verified this reference in your payment records.</html>",
                    "Confirm Payment", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return Database.confirmPayment(bookingId); }
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            model.setDataVector(pendingRows(), cols);
                            detailCard.setVisible(false);
                            showBanner(msg, true, "Booking #" + bookingId + " confirmed. Client is fully booked.");
                            refreshAll.run();
                        } else {
                            showBanner(msg, false, "Confirmation failed. Booking may already be processed.");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        rejectBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) { showBanner(msg, false, "Please select a booking to reject."); return; }
            int row = table.convertRowIndexToModel(sel);
            int bookingId = (Integer) model.getValueAt(row, 0);
            String ref    = String.valueOf(model.getValueAt(row, 9));
            String pass   = String.valueOf(model.getValueAt(row, 3));

            int choice = JOptionPane.showConfirmDialog(frame,
                    "<html>Reject and cancel booking <b>#" + bookingId + "</b>?<br>"
                    + "Passenger: <b>" + pass + "</b><br>Reference No: <b>" + ref + "</b><br><br>"
                    + "The seat will be restored and the booking marked cancelled.</html>",
                    "Reject Payment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return Database.rejectPayment(bookingId); }
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            model.setDataVector(pendingRows(), cols);
                            detailCard.setVisible(false);
                            showBanner(msg, true, "Booking #" + bookingId + " rejected. Seat restored.");
                            refreshAll.run();
                        } else {
                            showBanner(msg, false, "Rejection failed. Booking may already be processed.");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        refreshBtn.addActionListener(e -> {
            model.setDataVector(pendingRows(), cols);
            detailCard.setVisible(false);
        });

        return scrollWrap(page);
    }

    private Object[][] pendingRows() {
        List<Database.Booking> list = Database.getPendingBookings();
        Object[][] rows = new Object[list.size()][11];
        for (int i = 0; i < list.size(); i++) {
            Database.Booking b = list.get(i);
            rows[i] = new Object[]{b.id, b.userId, b.flightNo, b.passengerName,
                    b.route(), b.departure, b.seatNo,
                    String.format("%.2f", b.price),
                    b.paymentMethod, b.paymentRef, b.bookedAt};
        }
        return rows;
    }

    private JLabel cell(String label, String value) {
        JLabel l = new JLabel(html(label, value));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private String html(String label, String value) {
        return "<html><small style='color:#6b7280'>" + label + "</small><br><b>" + value + "</b></html>";
    }
}