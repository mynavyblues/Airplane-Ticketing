package AirplaneTicketing.adminapp;

import AirplaneTicketing.RebookingData;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import static AirplaneTicketing.adminapp.AdminUI.*;

/**
 * RescheduleRequestsPage — admin page for reviewing, approving,
 * and rejecting reschedule requests submitted by clients via RebookingData.
 *
 * Wiring in AdminApp.java:
 *   1. Add a nav button:  links.add(navButton("Reschedule Requests", "reschedule"));
 *   2. Register the page: pageContainer.add(new RescheduleRequestsPage().build(), "reschedule");
 *      (also add it inside refreshPages() the same way)
 */
public class RescheduleRequestsPage {

    // Column definitions — matches RebookingData field layout
    private static final String[] COLS = {
        "Booking ID", "Flight", "Route",
        "Original Date", "Requested Date",
        "Reason", "Passenger", "Status"
    };

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        // ── Page header ───────────────────────────────────────────────────────
        inner.add(pageHeader(
                "Reschedule Requests",
                "Approve or reject date-change requests submitted by clients"));
        inner.add(Box.createVerticalStrut(20));

        // ── Summary chips ─────────────────────────────────────────────────────
        JPanel chips = new JPanel(new GridLayout(1, 3, 16, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel pendingVal  = chipValueLabel(RebookingData.countPending());
        JLabel approvedVal = chipValueLabel(RebookingData.countApproved());
        JLabel rejectedVal = chipValueLabel(RebookingData.countRejected());

        chips.add(buildChip("Pending",  pendingVal,  "🕐", WARN_BG,    WARN_FG));
        chips.add(buildChip("Approved", approvedVal, "✅", SUCCESS_BG, SUCCESS_FG));
        chips.add(buildChip("Rejected", rejectedVal, "✕",  ERROR_BG,   ERROR_FG));
        inner.add(chips);
        inner.add(Box.createVerticalStrut(20));

        // ── Warning note ──────────────────────────────────────────────────────
        RoundedPanel infoBox = new RoundedPanel(8, WARN_BG);
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 211, 77), 1, true),
                new EmptyBorder(9, 14, 9, 14)));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel infoLbl = new JLabel(
                "⚠  Approving updates the booking date in the client record. "
                + "Rejection retains the original date.");
        infoLbl.setFont(F_SMALL);
        infoLbl.setForeground(WARN_FG);
        infoBox.add(infoLbl, BorderLayout.CENTER);
        inner.add(infoBox);
        inner.add(Box.createVerticalStrut(14));

        // ── Requests table ────────────────────────────────────────────────────
        DefaultTableModel model = new DefaultTableModel(buildRows(), COLS) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildTable(model);
        inner.add(tableWrap(table));
        inner.add(Box.createVerticalStrut(12));

        // ── Action row ────────────────────────────────────────────────────────
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actRow.setOpaque(false);
        actRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton approveBtn = accentButton("✔  Approve");
        JButton rejectBtn  = dangerButton("✕  Reject");
        JButton refreshBtn = ghostButton("↻  Refresh");

        JPanel banner = makeBanner();
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Approve ───────────────────────────────────────────────────────────
        approveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showBanner(banner, false, "Select a request row first.");
                return;
            }
            String status = (String) model.getValueAt(row, 7);
            if (!status.equals("Pending")) {
                showBanner(banner, false, "Only Pending requests can be actioned.");
                return;
            }

            String note = JOptionPane.showInputDialog(null,
                    "Optional note to client (leave blank for default):",
                    "Approve — Admin Note", JOptionPane.PLAIN_MESSAGE);
            if (note == null) return;  // cancelled

            String bookingId = (String) model.getValueAt(row, 0);
            String newDate   = (String) model.getValueAt(row, 4);

            // Approve in shared store; find by booking ID + Pending status
            for (int i = 0; i < RebookingData.requests.size(); i++) {
                String[] r = RebookingData.requests.get(i);
                if (r[0].equals(bookingId) && r[6].equals("Pending")) {
                    RebookingData.approve(i, note);
                    break;
                }
            }

            refreshTable(model, table);
            refreshChipLabels(pendingVal, approvedVal, rejectedVal);
            showBanner(banner, true,
                    "✔  Approved: " + bookingId + " — new date set to " + newDate);
        });

        // ── Reject ────────────────────────────────────────────────────────────
        rejectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showBanner(banner, false, "Select a request row first.");
                return;
            }
            String status = (String) model.getValueAt(row, 7);
            if (!status.equals("Pending")) {
                showBanner(banner, false, "Only Pending requests can be actioned.");
                return;
            }

            String note = JOptionPane.showInputDialog(null,
                    "Reason for rejection (shown to client):",
                    "Reject — Admin Note", JOptionPane.PLAIN_MESSAGE);
            if (note == null) return;

            String bookingId = (String) model.getValueAt(row, 0);
            for (int i = 0; i < RebookingData.requests.size(); i++) {
                String[] r = RebookingData.requests.get(i);
                if (r[0].equals(bookingId) && r[6].equals("Pending")) {
                    RebookingData.reject(i, note);
                    break;
                }
            }

            refreshTable(model, table);
            refreshChipLabels(pendingVal, approvedVal, rejectedVal);
            showBanner(banner, false,
                    "✕  Rejected: " + bookingId + " — original date retained.");
        });

        // ── Refresh ───────────────────────────────────────────────────────────
        refreshBtn.addActionListener(e -> {
            refreshTable(model, table);
            refreshChipLabels(pendingVal, approvedVal, rejectedVal);
            showBanner(banner, true,
                    "Refreshed — " + RebookingData.countPending() + " pending.");
        });

        actRow.add(approveBtn);
        actRow.add(rejectBtn);
        actRow.add(refreshBtn);
        inner.add(actRow);
        inner.add(Box.createVerticalStrut(6));
        inner.add(banner);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Build Object[][] from RebookingData.requests for the table model. */
    private Object[][] buildRows() {
        java.util.List<String[]> reqs = RebookingData.requests;
        if (reqs.isEmpty()) return new Object[0][COLS.length];
        Object[][] rows = new Object[reqs.size()][COLS.length];
        for (int i = 0; i < reqs.size(); i++) {
            String[] r = reqs.get(i);
            // r: [0]bookingId [1]flightId [2]route [3]origDate [4]reqDate
            //    [5]reason    [6]status   [7]adminNote [8]passengerName
            rows[i] = new Object[]{ r[0], r[1], r[2], r[3], r[4], r[5], r[8], r[6] };
        }
        return rows;
    }

    private void refreshTable(DefaultTableModel model, JTable table) {
        model.setDataVector(buildRows(), COLS);
    }

    private void refreshChipLabels(JLabel pending, JLabel approved, JLabel rejected) {
        pending.setText(String.valueOf(RebookingData.countPending()));
        approved.setText(String.valueOf(RebookingData.countApproved()));
        rejected.setText(String.valueOf(RebookingData.countRejected()));
    }

    /** Styled value label used inside a chip card. */
    private JLabel chipValueLabel(long count) {
        JLabel l = new JLabel(String.valueOf(count));
        l.setFont(new Font("Segoe UI", Font.BOLD, 26));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Summary chip card (icon + value + label). */
    private JPanel buildChip(String label, JLabel valueLabel, String icon,
                              Color bg, Color fg) {
        RoundedPanel card = new RoundedPanel(10, bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));

        valueLabel.setForeground(fg);

        JLabel lbl = new JLabel(label);
        lbl.setFont(F_SMALL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(ico);
        card.add(Box.createVerticalStrut(5));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);
        return card;
    }

    /** Styled table — same colour rules as other admin tables. */
    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(F_PLAIN);
        table.setRowHeight(36);
        table.setGridColor(new Color(235, 238, 244));
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_MAIN);
        table.setSelectionBackground(ADM_LIGHT);
        table.setSelectionForeground(TEXT_MAIN);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(F_LABEL);
        header.setBackground(new Color(248, 246, 255));
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        header.setPreferredSize(new Dimension(0, 38));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? ADM_LIGHT
                        : (row % 2 == 0 ? CARD_BG : new Color(250, 249, 254)));
                String s = val == null ? "" : val.toString();
                switch (s) {
                    case "Approved" -> setForeground(SUCCESS_FG);
                    case "Rejected" -> setForeground(ERROR_FG);
                    case "Pending"  -> setForeground(WARN_FG);
                    default         -> setForeground(TEXT_MAIN);
                }
                return this;
            }
        });
        return table;
    }

    private JPanel tableWrap(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        int rows = Math.max(table.getRowCount(), 4);
        sp.setPreferredSize(new Dimension(0, rows * table.getRowHeight() + 42));
        sp.getViewport().setBackground(CARD_BG);
        RoundedPanel wrap = new RoundedPanel(10, CARD_BG);
        wrap.setLayout(new BorderLayout());
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    // ── Delegated UI helpers (mirror AdminUI pattern) ─────────────────────────

    private JPanel pageHeader(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 28));
        t.setForeground(TEXT_MAIN);
        JLabel s = new JLabel(sub);
        s.setFont(F_PLAIN);
        s.setForeground(TEXT_MUTED);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }

    private JPanel scrollWrap(JPanel page) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel makeBanner() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        b.setBackground(SUCCESS_BG);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setVisible(false);
        b.add(new JLabel(""));  // icon slot
        b.add(new JLabel(""));  // text slot
        return b;
    }

    private void showBanner(JPanel banner, boolean success, String msg) {
        banner.setBackground(success ? SUCCESS_BG : ERROR_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        success ? new Color(167, 243, 208) : new Color(252, 165, 165), 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        Component[] c = banner.getComponents();
        if (c.length >= 2) {
            ((JLabel) c[0]).setForeground(success ? SUCCESS_FG : ERROR_FG);
            ((JLabel) c[0]).setText(success ? "✓  " : "✕  ");
            ((JLabel) c[1]).setFont(F_PLAIN);
            ((JLabel) c[1]).setForeground(success ? SUCCESS_FG : ERROR_FG);
            ((JLabel) c[1]).setText(msg);
        }
        banner.setVisible(true);
        banner.revalidate();
    }
}
