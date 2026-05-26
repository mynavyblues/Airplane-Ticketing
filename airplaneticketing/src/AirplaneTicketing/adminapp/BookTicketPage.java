package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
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
        // Build page manually so inner scrolls fully — AdminUI.page() clips at NORTH
        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));
        inner.add(pageHeader("Tab 2 - Confirmations", "Confirm payments and approve or reject reschedule requests"));
        inner.add(Box.createVerticalStrut(20));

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

        // ── SECTION 2: Reschedule Requests ────────────────────────────────────
        inner.add(Box.createVerticalStrut(32));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(BORDER_CLR);
        inner.add(sep);
        inner.add(Box.createVerticalStrut(20));

        inner.add(pageTitle("Pending Reschedule Requests"));
        inner.add(Box.createVerticalStrut(6));

        JLabel rescheduleNote = new JLabel(
                "<html><i>Clients request a flight change from their My Bookings page. "
                + "Approve to apply the new flight and seat, or reject to keep the original booking.</i></html>");
        rescheduleNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rescheduleNote.setForeground(TEXT_MUTED);
        rescheduleNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(rescheduleNote);
        inner.add(Box.createVerticalStrut(12));

        JPanel rescheduleMsg = banner();
        inner.add(rescheduleMsg);
        inner.add(Box.createVerticalStrut(8));

        String[] rCols = {"Booking #", "Passenger", "Current Flight", "Current Route",
                          "Current Seat", "→ New Flight", "→ New Route", "→ New Seat", "→ Departure"};
        DefaultTableModel rModel = new DefaultTableModel(rescheduleRows(), rCols) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable rTable = table(rModel);
        rTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane rScroll = new JScrollPane(rTable);
        rScroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        rScroll.setPreferredSize(new Dimension(0, 220));

        RoundedPanel rTableWrap = new RoundedPanel(10, CARD_BG);
        rTableWrap.setLayout(new BorderLayout());
        rTableWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        rTableWrap.add(rScroll, BorderLayout.CENTER);
        inner.add(rTableWrap);
        inner.add(Box.createVerticalStrut(14));

        JPanel rActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rActions.setOpaque(false); rActions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton approveRescheduleBtn = accentButton("✓  Approve Reschedule");
        approveRescheduleBtn.setBackground(new Color(22, 128, 72));
        JButton rejectRescheduleBtn  = dangerButton("✕  Reject Reschedule");
        JButton refreshRescheduleBtn = ghostButton("Refresh");

        rActions.add(approveRescheduleBtn);
        rActions.add(rejectRescheduleBtn);
        rActions.add(refreshRescheduleBtn);
        inner.add(rActions);

        // Approve reschedule
        approveRescheduleBtn.addActionListener(e -> {
            int sel = rTable.getSelectedRow();
            if (sel < 0) { showBanner(rescheduleMsg, false, "Please select a reschedule request to approve."); return; }
            int row       = rTable.convertRowIndexToModel(sel);
            int bookingId = (Integer) rModel.getValueAt(row, 0);
            String pass   = String.valueOf(rModel.getValueAt(row, 1));
            String newFl  = String.valueOf(rModel.getValueAt(row, 5));
            String newSeat= String.valueOf(rModel.getValueAt(row, 7));

            int choice = JOptionPane.showConfirmDialog(frame,
                    "<html>Approve reschedule for booking <b>#" + bookingId + "</b>?<br>"
                    + "Passenger: <b>" + pass + "</b><br>"
                    + "New flight: <b>" + newFl + "</b>  Seat: <b>" + newSeat + "</b><br><br>"
                    + "The seat will be moved immediately.</html>",
                    "Approve Reschedule", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return Database.approveReschedule(bookingId); }
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            rModel.setDataVector(rescheduleRows(), rCols);
                            showBanner(rescheduleMsg, true,
                                    "Reschedule for booking #" + bookingId + " approved. Booking updated.");
                            refreshAll.run();
                        } else {
                            showBanner(rescheduleMsg, false,
                                    "Approval failed. The new flight may be full.");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        // Reject reschedule
        rejectRescheduleBtn.addActionListener(e -> {
            int sel = rTable.getSelectedRow();
            if (sel < 0) { showBanner(rescheduleMsg, false, "Please select a reschedule request to reject."); return; }
            int row       = rTable.convertRowIndexToModel(sel);
            int bookingId = (Integer) rModel.getValueAt(row, 0);
            String pass   = String.valueOf(rModel.getValueAt(row, 1));

            int choice = JOptionPane.showConfirmDialog(frame,
                    "<html>Reject reschedule request for booking <b>#" + bookingId + "</b>?<br>"
                    + "Passenger: <b>" + pass + "</b><br><br>"
                    + "The original booking will remain unchanged.</html>",
                    "Reject Reschedule", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return Database.rejectReschedule(bookingId); }
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            rModel.setDataVector(rescheduleRows(), rCols);
                            showBanner(rescheduleMsg, true,
                                    "Reschedule request #" + bookingId + " rejected. Original booking kept.");
                            refreshAll.run();
                        } else {
                            showBanner(rescheduleMsg, false, "Rejection failed. Please try again.");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        refreshRescheduleBtn.addActionListener(e -> rModel.setDataVector(rescheduleRows(), rCols));

        // Wrap inner in a scroll pane so both sections are reachable
        JScrollPane pageScroll = new JScrollPane(inner);
        pageScroll.setBorder(null);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(pageScroll, BorderLayout.CENTER);
        return wrapper;
    }

    private Object[][] rescheduleRows() {
        List<Database.RescheduleRequest> list = Database.getPendingReschedules();
        Object[][] rows = new Object[list.size()][9];
        for (int i = 0; i < list.size(); i++) {
            Database.RescheduleRequest r = list.get(i);
            rows[i] = new Object[]{
                r.bookingId, r.passengerName,
                r.currentFlightNo, r.currentRoute(), r.currentSeatNo,
                r.newFlightNo, r.newRoute(), r.newSeatNo, r.newDeparture
            };
        }
        return rows;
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
