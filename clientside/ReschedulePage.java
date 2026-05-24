package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import AirplaneTicketing.RebookingData;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.clientside.UIComponents.*;

/**
 * ReschedulePage — client-side.
 *
 * Renders the "My Reschedule Requests" panel: a table of the current user's
 * submitted requests and their statuses, plus a "New Request" button that
 * opens a dialog to pick a booking and propose a new date.
 *
 * Usage (wire into Clientside.java just like BookingsPage):
 *   pageContainer.add(new ReschedulePage(user, frame).build(), "reschedule");
 * Add a nav-bar button: navButton("Reschedule", "reschedule")
 */
public class ReschedulePage {

    private final Database.User currentUser;
    private final JFrame        frame;

    public ReschedulePage(Database.User user, JFrame frame) {
        this.currentUser = user;
        this.frame       = frame;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Reschedule Requests",
                "Submit and track date-change requests for your confirmed bookings"));
        inner.add(Box.createVerticalStrut(20));

        // ── Feedback banner ───────────────────────────────────────────────────
        JPanel banner    = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel bannerTxt = new JLabel("");
        bannerTxt.setFont(F_PLAIN);
        banner.add(bannerTxt);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        banner.setVisible(false);
        inner.add(banner);
        inner.add(Box.createVerticalStrut(10));

        // ── Requests table ────────────────────────────────────────────────────
        String[] cols = {"Booking ID", "Flight", "Route",
                         "Original Date", "Requested Date", "Reason", "Status", "Admin Note"};
        DefaultTableModel model = new DefaultTableModel(myRequestRows(cols.length), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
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

        // Colour-code Status column (col 6)
        table.setDefaultRenderer(Object.class,
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(
                        JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                    setBorder(new EmptyBorder(0, 10, 0, 10));
                    setBackground(sel ? BLUE_LIGHT
                            : (row % 2 == 0 ? CARD_BG : new Color(250, 251, 253)));
                    String s = val == null ? "" : val.toString();
                    if      (col == 6 && "Approved".equals(s)) setForeground(SUCCESS_FG);
                    else if (col == 6 && "Rejected".equals(s)) setForeground(ERROR_FG);
                    else if (col == 6 && "Pending".equals(s))  setForeground(new Color(146, 64, 14));
                    else                                        setForeground(TEXT_MAIN);
                    return this;
                }
            });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 280));
        scroll.getViewport().setBackground(CARD_BG);

        RoundedPanel tableCard = new RoundedPanel(10, CARD_BG);
        tableCard.setLayout(new BorderLayout());
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableCard.add(scroll, BorderLayout.CENTER);
        inner.add(tableCard);
        inner.add(Box.createVerticalStrut(16));

        // ── Button row ────────────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton newRequestBtn = rescheduleButton("+ New Request");
        JButton refreshBtn    = blueButton("Refresh");

        // ── New Request dialog ────────────────────────────────────────────────
        newRequestBtn.addActionListener(e -> {
            // Load the user's confirmed bookings to pick from
            java.util.List<Database.Booking> confirmed = new java.util.ArrayList<>();
            if (currentUser != null) {
                for (Database.Booking b : Database.getBookingsForUser(currentUser.id)) {
                    if ("confirmed".equalsIgnoreCase(b.status)) confirmed.add(b);
                }
            }
            if (confirmed.isEmpty()) {
                showBanner(banner, bannerTxt, false,
                        "You have no confirmed bookings eligible for rescheduling.");
                return;
            }

            // Build combo items: "BK-12 · FL-101 · Tokyo → Seoul (2026-06-15)"
            String[] items = confirmed.stream()
                    .map(b -> "#" + b.id + "  ·  " + b.flightNo
                            + "  ·  " + b.route() + "  (" + b.departureDate() + ")")
                    .toArray(String[]::new);

            JPanel dlg = new JPanel(new GridBagLayout());
            dlg.setPreferredSize(new Dimension(440, 200));
            GridBagConstraints gc = new GridBagConstraints();
            gc.fill    = GridBagConstraints.HORIZONTAL;
            gc.insets  = new Insets(6, 8, 6, 8);

            // Booking selector
            JLabel pickLbl = new JLabel("Select booking:");
            pickLbl.setFont(F_LABEL);
            gc.gridx = 0; gc.gridy = 0; gc.weightx = 0.4;
            dlg.add(pickLbl, gc);

            JComboBox<String> bookingBox = new JComboBox<>(items);
            bookingBox.setFont(F_PLAIN);
            gc.gridx = 1; gc.weightx = 0.6;
            dlg.add(bookingBox, gc);

            // New date
            JLabel dateLbl = new JLabel("New Travel Date (YYYY-MM-DD):");
            dateLbl.setFont(F_LABEL);
            gc.gridx = 0; gc.gridy = 1; gc.weightx = 0.4;
            dlg.add(dateLbl, gc);

            JTextField dateField = new JTextField();
            gc.gridx = 1; gc.weightx = 0.6;
            dlg.add(dateField, gc);

            // Reason
            JLabel reasonLbl = new JLabel("Reason (optional):");
            reasonLbl.setFont(F_LABEL);
            gc.gridx = 0; gc.gridy = 2; gc.weightx = 0.4;
            dlg.add(reasonLbl, gc);

            JTextField reasonField = new JTextField();
            gc.gridx = 1; gc.weightx = 0.6;
            dlg.add(reasonField, gc);

            int result = JOptionPane.showConfirmDialog(frame, dlg,
                    "Request Reschedule", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) return;

            String newDate = dateField.getText().trim();
            if (newDate.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a new travel date.",
                        "Date Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Database.Booking chosen = confirmed.get(bookingBox.getSelectedIndex());

            if (RebookingData.hasPending(String.valueOf(chosen.id))) {
                JOptionPane.showMessageDialog(frame,
                        "A reschedule request for booking #" + chosen.id
                        + " is already pending admin approval.",
                        "Request Pending", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String passengerName = (currentUser.fullName != null && !currentUser.fullName.isBlank())
                    ? currentUser.fullName : chosen.passengerName;

            RebookingData.submitRequest(
                    String.valueOf(chosen.id),
                    chosen.flightNo,
                    chosen.route(),
                    chosen.departureDate(),
                    newDate,
                    reasonField.getText().trim(),
                    passengerName);

            model.setDataVector(myRequestRows(cols.length), cols);
            showBanner(banner, bannerTxt, true,
                    "Reschedule request for booking #" + chosen.id
                    + " submitted — awaiting admin approval.");
        });

        refreshBtn.addActionListener(e -> {
            model.setDataVector(myRequestRows(cols.length), cols);
            showBanner(banner, bannerTxt, true, "List refreshed.");
        });

        btnRow.add(newRequestBtn);
        btnRow.add(refreshBtn);
        inner.add(btnRow);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Rows from RebookingData filtered to this user's passenger name. */
    private Object[][] myRequestRows(int colCount) {
        String myName = (currentUser != null && currentUser.fullName != null
                        && !currentUser.fullName.isBlank())
                ? currentUser.fullName
                : (currentUser != null ? currentUser.username : null);

        java.util.List<String[]> all = RebookingData.requests;
        java.util.List<String[]> mine = new java.util.ArrayList<>();
        for (String[] r : all) {
            if (myName == null || r[8].equals(myName)) mine.add(r);
        }

        if (mine.isEmpty()) return new Object[0][colCount];
        Object[][] rows = new Object[mine.size()][colCount];
        for (int i = 0; i < mine.size(); i++) {
            String[] r = mine.get(i);
            // r: [0]bookingId [1]flightNo [2]route [3]origDate [4]reqDate
            //    [5]reason    [6]status   [7]adminNote [8]passenger
            rows[i] = new Object[]{ r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7] };
        }
        return rows;
    }

    /** Yellow "Reschedule" branded button matching the booking-card style. */
    private static JButton rescheduleButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = new Color(234, 179, 8);
                g2.setColor(getModel().isPressed() ? base.darker() : base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(F_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));
        return btn;
    }
}
