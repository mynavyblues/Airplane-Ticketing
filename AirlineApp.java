import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class AirlineApp extends JFrame {

    // ── Shared colors ──────────────────────────────────────────────────────
    static final Color NAVY   = new Color(0x1B2A4A);
    static final Color BLUE   = new Color(0x2E6DA4);
    static final Color AMBER  = new Color(0xE8A317);
    static final Color BG     = new Color(0xF0F4F8);
    static final Color WHITE  = Color.WHITE;
    static final Color RED    = new Color(0xC0392B);
    static final Color GREEN  = new Color(0x27AE60);

    private JTabbedPane tabs;

    // ─── Tab panels ────────────────────────────────────────────────────────
    private FlightsTab   flightsTab;
    private BookingTab   bookingTab;
    private BookingsTab  bookingsTab;

    public AirlineApp() {
        setTitle("Airline Ticketing System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 620);
        setLocationRelativeTo(null);
        setBackground(BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("AirlineMS  —  Ticketing Prototype");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(WHITE);
        header.add(logo, BorderLayout.WEST);

        JLabel hint = new JLabel("Group 7");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(0x90A4B7));
        header.add(hint, BorderLayout.EAST);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(BG);

        flightsTab  = new FlightsTab(this);
        bookingTab  = new BookingTab(this);
        bookingsTab = new BookingsTab(this);

        tabs.addTab(" Flights  ",    flightsTab);
        tabs.addTab(" Book Ticket  ", bookingTab);
        tabs.addTab(" Bookings  ",   bookingsTab);

        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);
    }

    void refreshAll() {
        flightsTab.refresh();
        bookingTab.refresh();
        bookingsTab.refresh();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TAB 1 — Flights (view all + add + delete)
    // ══════════════════════════════════════════════════════════════════════
    static class FlightsTab extends JPanel {

        private final AirlineApp  app;
        private DefaultTableModel model;
        private JTable            table;

        FlightsTab(AirlineApp app) {
            this.app = app;
            setLayout(new BorderLayout(8, 8));
            setBackground(BG);
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            // Table
            String[] cols = {"ID", "Flight No", "From", "To", "Departure", "Seats", "Price (₱)"};
            model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = styledTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            // Bottom: Add form + Delete button
            JPanel bottom = new JPanel(new BorderLayout(12, 0));
            bottom.setBackground(BG);

            // ─ Add flight form ─────────────────────────────────────────────
            JPanel addForm = new JPanel();
            addForm.setLayout(new BoxLayout(addForm, BoxLayout.Y_AXIS));
            addForm.setBackground(WHITE);
            addForm.setBorder(BorderFactory.createTitledBorder("Add New Flight"));
            addForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Add New Flight"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));

            JTextField tFlightNo = field(8);  tFlightNo.setText("AIR-005");
            JTextField tOrigin   = field(10); tOrigin.setText("Manila");
            JTextField tDest     = field(10); tDest.setText("Tokyo");
            JTextField tDepart   = field(16); tDepart.setText("2026-07-01 09:00:00");
            JTextField tSeats    = field(4);  tSeats.setText("50");
            JTextField tPrice    = field(8);  tPrice.setText("11000");

            // Row 1: Flight# and From
            JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row1.setBackground(WHITE);
            row1.add(lbl("Flight#:")); row1.add(tFlightNo);
            row1.add(lbl("From:"));   row1.add(tOrigin);
            row1.add(lbl("To:"));     row1.add(tDest);
            addForm.add(row1);

            // Row 2: Depart, Seats, Price
            JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row2.setBackground(WHITE);
            row2.add(lbl("Depart (yyyy-MM-dd HH:mm:ss):")); row2.add(tDepart);
            row2.add(lbl("Seats:")); row2.add(tSeats);
            row2.add(lbl("Price:")); row2.add(tPrice);
            addForm.add(row2);

            // Row 3: Add Button
            JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row3.setBackground(WHITE);
            JButton addBtn = btn("+ Add Flight", GREEN);
            addBtn.addActionListener(e -> {
                try {
                    boolean ok = Database.addFlight(
                        tFlightNo.getText().trim(),
                        tOrigin.getText().trim(),
                        tDest.getText().trim(),
                        tDepart.getText().trim(),
                        Integer.parseInt(tSeats.getText().trim()),
                        Double.parseDouble(tPrice.getText().trim())
                    );
                    if (ok) { app.refreshAll(); showMsg(app, "Flight added!", false); }
                    else      showMsg(app, "Failed to add flight.", true);
                } catch (NumberFormatException ex) {
                    showMsg(app, "Seats and Price must be numbers.", true);
                }
            });
            row3.add(addBtn);
            addForm.add(row3);

            // ─ Delete button ────────────────────────────────────────────────
            JButton delBtn = btn("Delete Selected", RED);
            delBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { showMsg(app, "Select a flight first.", true); return; }
                int id = (int) model.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(app,
                    "Delete flight #" + id + "? This cannot be undone.", "Confirm",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    Database.deleteFlight(id);
                    app.refreshAll();
                }
            });

            JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            rightBtns.setBackground(BG);
            rightBtns.add(delBtn);

            bottom.add(addForm,    BorderLayout.CENTER);
            bottom.add(rightBtns,  BorderLayout.EAST);
            add(bottom, BorderLayout.SOUTH);

            refresh();
        }

        void refresh() {
            model.setRowCount(0);
            for (Database.Flight f : Database.getAllFlights()) {
                model.addRow(new Object[]{
                    f.id, f.flightNo, f.origin, f.destination,
                    f.departure, f.seats, String.format("%.2f", f.price)
                });
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TAB 2 — Book a Ticket
    // ══════════════════════════════════════════════════════════════════════
    static class BookingTab extends JPanel {

        private final AirlineApp  app;
        private JComboBox<String> flightCombo;
        private List<Database.Flight> flights;

        BookingTab(AirlineApp app) {
            this.app = app;
            setLayout(new GridBagLayout());
            setBackground(BG);
        }

        // called on init and refresh
        void buildUI() {
            removeAll();
            flights = Database.getAllFlights();

            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.anchor = GridBagConstraints.WEST;
            g.fill   = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("Book a Ticket");
            title.setFont(new Font("Segoe UI", Font.BOLD, 18));
            title.setForeground(NAVY);
            g.gridx=0; g.gridy=0; g.gridwidth=2;
            add(title, g);

            // Search filter
            g.gridy=1; g.gridwidth=1;
            add(lbl("Filter by Origin:"), g);
            JTextField searchOrigin = field(14);
            g.gridx=1; add(searchOrigin, g);

            g.gridx=2;
            JButton searchBtn = btn("Search", BLUE);
            add(searchBtn, g);

            // Flight selector
            g.gridx=0; g.gridy=2;
            add(lbl("Select Flight:"), g);
            flightCombo = new JComboBox<>();
            flightCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            flightCombo.setPreferredSize(new Dimension(500, 30));
            loadCombo(flights);
            g.gridx=1; g.gridwidth=2;
            add(flightCombo, g);

            searchBtn.addActionListener(e -> {
                List<Database.Flight> filtered = Database.searchFlights(searchOrigin.getText().trim(), "");
                loadCombo(filtered);
            });

            // Passenger name
            g.gridx=0; g.gridy=3; g.gridwidth=1;
            add(lbl("Passenger Name:"), g);
            JTextField tName = field(20);
            g.gridx=1; g.gridwidth=2;
            add(tName, g);

            // Seat number
            g.gridx=0; g.gridy=4; g.gridwidth=1;
            add(lbl("Seat No (e.g. A12):"), g);
            JTextField tSeat = field(6);
            g.gridx=1; g.gridwidth=1;
            add(tSeat, g);

            // Book button
            g.gridx=0; g.gridy=5; g.gridwidth=3; g.fill=GridBagConstraints.NONE;
            JButton bookBtn = btn("  ✈  Confirm Booking  ", AMBER);
            bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            bookBtn.setForeground(NAVY);
            add(bookBtn, g);

            // Result label
            g.gridy=6;
            JLabel resultLbl = new JLabel(" ");
            resultLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            add(resultLbl, g);

            bookBtn.addActionListener(e -> {
                if (flightCombo.getSelectedIndex() < 0 || flights.isEmpty()) {
                    resultLbl.setText("No flight selected.");
                    resultLbl.setForeground(RED);
                    return;
                }
                String name = tName.getText().trim();
                String seat = tSeat.getText().trim();
                if (name.isEmpty() || seat.isEmpty()) {
                    resultLbl.setText("Please fill in passenger name and seat.");
                    resultLbl.setForeground(RED);
                    return;
                }
                int flightId = flights.get(flightCombo.getSelectedIndex()).id;
                int bookingId = Database.bookFlight(flightId, name, seat);
                if (bookingId > 0) {
                    resultLbl.setForeground(GREEN);
                    resultLbl.setText("✔  Booked! Booking ID: " + bookingId + "  — Passenger: " + name + "  — Seat: " + seat);
                    tName.setText("");
                    tSeat.setText("");
                    app.refreshAll();
                } else {
                    resultLbl.setForeground(RED);
                    resultLbl.setText("✘  Booking failed. Flight may be full.");
                }
            });

            revalidate(); repaint();
        }

        private void loadCombo(List<Database.Flight> list) {
            flights = list;
            flightCombo.removeAllItems();
            for (Database.Flight f : list)
                flightCombo.addItem(f.flightNo + " | " + f.origin + " → " + f.destination +
                                    " | " + f.departure + " | " + f.seats + " seats | ₱" +
                                    String.format("%.2f", f.price));
        }

        void refresh() { buildUI(); }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TAB 3 — All Bookings (view + cancel)
    // ══════════════════════════════════════════════════════════════════════
    static class BookingsTab extends JPanel {

        private final AirlineApp  app;
        private DefaultTableModel model;
        private JTable            table;

        BookingsTab(AirlineApp app) {
            this.app = app;
            setLayout(new BorderLayout(8, 8));
            setBackground(BG);
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            String[] cols = {"Booking ID", "Flight No", "Route", "Passenger", "Seat", "Booked At"};
            model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = styledTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.setBackground(BG);

            JButton refreshBtn = btn("↻ Refresh", BLUE);
            JButton cancelBtn  = btn("✘ Cancel Booking", RED);

            refreshBtn.addActionListener(e -> refresh());
            cancelBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { showMsg(app, "Select a booking first.", true); return; }
                int id = (int) model.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(app,
                    "Cancel booking #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    Database.cancelBooking(id);
                    app.refreshAll();
                }
            });

            south.add(refreshBtn);
            south.add(cancelBtn);
            add(south, BorderLayout.SOUTH);

            refresh();
        }

        void refresh() {
            model.setRowCount(0);
            for (Database.Booking b : Database.getAllBookings()) {
                model.addRow(new Object[]{
                    b.id, b.flightNo, b.route, b.passenger, b.seatNo, b.bookedAt
                });
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Shared UI helpers
    // ══════════════════════════════════════════════════════════════════════
    static JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(26);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(NAVY);
        t.getTableHeader().setForeground(WHITE);
        t.setSelectionBackground(BLUE);
        t.setSelectionForeground(WHITE);
        t.setGridColor(new Color(0xDDE3EA));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    static JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(bg.equals(AMBER) ? NAVY : WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return b;
    }

    static JTextField field(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC0CDD8)),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
        return tf;
    }

    static JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(0x34495E));
        return l;
    }

    static void showMsg(Component parent, String msg, boolean error) {
        JOptionPane.showMessageDialog(parent, msg, error ? "Error" : "Success",
            error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            AirlineApp app = new AirlineApp();
            // BookingTab needs an initial build after construction
            app.bookingTab.buildUI();
            app.setVisible(true);
        });
    }
}
