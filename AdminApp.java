package AirplaneTicketing;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class AdminApp {

    // ── Brand colors (same as client) ─────────────────────────────────────────
    static final Color BLUE        = new Color(0, 102, 204);
    static final Color BLUE_DARK   = new Color(0,  80, 170);
    static final Color BLUE_LIGHT  = new Color(230, 241, 255);
    static final Color BG          = new Color(245, 247, 250);
    static final Color CARD_BG     = Color.WHITE;
    static final Color BORDER_CLR  = new Color(210, 215, 225);
    static final Color TEXT_MAIN   = new Color(30,  30,  40);
    static final Color TEXT_MUTED  = new Color(110, 110, 125);
    static final Color SUCCESS_BG  = new Color(236, 253, 245);
    static final Color SUCCESS_FG  = new Color(22, 128,  72);
    static final Color ERROR_BG    = new Color(254, 242, 242);
    static final Color ERROR_FG    = new Color(185,  28,  28);
    static final Color WARN_BG     = new Color(255, 251, 235);
    static final Color WARN_FG     = new Color(146,  64,  14);

    // Admin accent — deep purple to differentiate from client blue
    static final Color ADM_NAV     = new Color(55,  35, 100);
    static final Color ADM_HOVER   = new Color(75,  50, 130);
    static final Color ADM_ACCENT  = new Color(99,  60, 180);
    static final Color ADM_LIGHT   = new Color(237, 233, 254);

    static final Font F_PLAIN  = new Font("Segoe UI", Font.PLAIN,  14);
    static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,   14);
    static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN,  12);
    static final Font F_LABEL  = new Font("Segoe UI", Font.BOLD,   12);
    static final Font F_H2     = new Font("Segoe UI", Font.BOLD,   16);
    static final Font F_HERO   = new Font("Segoe UI", Font.BOLD,   28);
	private static final String RebookingData = null;

    // ── Shared state ──────────────────────────────────────────────────────────
    static String adminName = "Admin — Maria Santos";
    static CardLayout cardLayout;
    static JPanel pageContainer;

    // ── Mutable flight data ───────────────────────────────────────────────────
    static ArrayList<String[]> flights = new ArrayList<>();
    static ArrayList<String[]> bookings = new ArrayList<>();

    static {
        flights.add(new String[]{"FL-101", "Tokyo (HND)",  "Seoul (ICN)",     "08:30", "10:45", "¥18,500", "42", "Available"});
        flights.add(new String[]{"FL-202", "Tokyo (NRT)",  "Singapore (SIN)", "14:00", "19:30", "¥42,000", "15", "Available"});
        flights.add(new String[]{"FL-303", "Tokyo (HND)",  "Osaka (ITM)",     "07:00", "07:55", "¥8,200",  "80", "Available"});
        flights.add(new String[]{"FL-404", "Tokyo (NRT)",  "New York (JFK)",  "11:00", "11:00", "¥98,000", "0",  "Full"});
        flights.add(new String[]{"FL-505", "Tokyo (HND)",  "Bangkok (BKK)",   "22:30", "03:45", "¥35,000", "28", "Available"});
        flights.add(new String[]{"FL-606", "Tokyo (NRT)",  "London (LHR)",    "13:15", "17:20", "¥112,000","5",  "Available"});

        bookings.add(new String[]{"BK-0012", "FL-101", "Tanaka Kenji",   "Tokyo → Seoul",     "2026-06-15", "Economy",  "Confirmed"});
        bookings.add(new String[]{"BK-0034", "FL-505", "Reyes Maria",    "Tokyo → Bangkok",   "2026-07-02", "Business", "Confirmed"});
        bookings.add(new String[]{"BK-0051", "FL-303", "Kim Soo-jin",    "Tokyo → Osaka",     "2026-05-20", "Economy",  "Completed"});
        bookings.add(new String[]{"BK-0078", "FL-202", "Santos Luis",    "Tokyo → Singapore", "2026-08-10", "Business", "Confirmed"});
        bookings.add(new String[]{"BK-0091", "FL-606", "Chen Wei",       "Tokyo → London",    "2026-09-01", "First",    "Confirmed"});
    }

    // Table models (live-updated)
    static DefaultTableModel flightTableModel;
    static DefaultTableModel bookingTableModel;

    // ══════════════════════════════════════════════════════════════════════════
    // MAIN
    // ══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SkyWay Admin Portal");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1050, 720);
            frame.setMinimumSize(new Dimension(900, 620));

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(BG);

            root.add(buildNavBar(), BorderLayout.NORTH);

            cardLayout = new CardLayout();
            pageContainer = new JPanel(cardLayout);
            pageContainer.setBackground(BG);

            pageContainer.add(buildDashboardPage(),      "dashboard");
            pageContainer.add(buildFlightsPage(),         "flights");
            pageContainer.add(buildBookTicketPage(),      "bookticket");
            pageContainer.add(buildAllBookingsPage(),     "allbookings");
            pageContainer.add(buildReschedulePage(),      "reschedule");

            root.add(pageContainer, BorderLayout.CENTER);
            root.add(buildStatusBar(), BorderLayout.SOUTH);

            frame.add(root);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    // NAV BAR
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(ADM_NAV);
        nav.setPreferredSize(new Dimension(0, 58));
        nav.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Logo + admin badge
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);
        JLabel logo = new JLabel("✈  SkyWay Admin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        JLabel badge = new JLabel("  ADMIN  ");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(ADM_ACCENT);
        badge.setOpaque(true);
        badge.setBackground(new Color(220, 210, 255));
        badge.setBorder(new EmptyBorder(2, 6, 2, 6));
        logoPanel.add(logo);
        logoPanel.add(badge);
        nav.add(logoPanel, BorderLayout.WEST);

        // Nav links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setBackground(ADM_NAV);
        String[] labels = {"Dashboard", "Tab 1 — Flights", "Tab 2 — Book Ticket", "Tab 3 — All Bookings", "Reschedule Requests"};
        String[] keys   = {"dashboard", "flights", "bookticket", "allbookings", "reschedule"};
        for (int i = 0; i < labels.length; i++) {
            links.add(navButton(labels[i], keys[i]));
        }
        nav.add(links, BorderLayout.CENTER);

        // Admin chip + logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);
        JLabel user = new JLabel("  " + adminName + "  ");
        user.setFont(F_SMALL);
        user.setForeground(new Color(255, 255, 255, 200));
        user.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true));
        JButton logoutBtn = new JButton("Logout") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(200, 50, 50));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoutBtn.setFont(F_SMALL);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setMargin(new Insets(4, 12, 4, 12));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null,
                "Clear session and return to login?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION)
                JOptionPane.showMessageDialog(null, "Session cleared. Returning to login screen.");
        });
        rightPanel.add(user);
        rightPanel.add(logoutBtn);
        nav.add(rightPanel, BorderLayout.EAST);

        return nav;
    }

    static JButton navButton(String label, String pageKey) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(ADM_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(F_SMALL);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 14, 6, 14));
        btn.addActionListener(e -> cardLayout.show(pageContainer, pageKey));
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STATUS BAR
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(235, 230, 250));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 190, 230)),
                new EmptyBorder(4, 16, 4, 16)));
        bar.setPreferredSize(new Dimension(0, 28));
        JLabel info = new JLabel("Logged in as: " + adminName + "   |   Level 2 — Admin   |   SkyWay Admin Portal v1.0");
        info.setFont(F_SMALL);
        info.setForeground(new Color(90, 60, 140));
        bar.add(info, BorderLayout.WEST);
        JLabel date = new JLabel("May 12, 2026");
        date.setFont(F_SMALL);
        date.setForeground(TEXT_MUTED);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: DASHBOARD
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        // Hero card
        RoundedPanel hero = new RoundedPanel(14, ADM_ACCENT);
        hero.setLayout(new BorderLayout());
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel heroTitle = new JLabel("Welcome, " + adminName + " ✈");
        heroTitle.setFont(F_HERO);
        heroTitle.setForeground(Color.WHITE);
        JLabel heroSub = new JLabel("You have full admin access. Manage flights, bookings, and clients.");
        heroSub.setFont(F_PLAIN);
        heroSub.setForeground(new Color(255, 255, 255, 190));
        heroText.add(heroTitle);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(heroSub);
        hero.add(heroText, BorderLayout.WEST);

        JPanel heroBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        heroBtns.setOpaque(false);
        JButton hBtn1 = whiteOutlineButton("Manage Flights");
        JButton hBtn2 = whiteOutlineButton("All Bookings");
        hBtn1.addActionListener(e -> cardLayout.show(pageContainer, "flights"));
        hBtn2.addActionListener(e -> cardLayout.show(pageContainer, "allbookings"));
        heroBtns.add(hBtn1);
        heroBtns.add(hBtn2);
        hero.add(heroBtns, BorderLayout.EAST);

        inner.add(hero);
        inner.add(Box.createVerticalStrut(24));

        // Stat cards
        inner.add(pageTitle("System Overview"));
        inner.add(Box.createVerticalStrut(12));

        JPanel stats = new JPanel(new GridLayout(1, 5, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(statCard("Total Flights",      String.valueOf(flights.size()),          "✈",  ADM_LIGHT,  ADM_ACCENT));
        stats.add(statCard("Total Bookings",     String.valueOf(bookings.size()),          "📋", BLUE_LIGHT, BLUE));
        stats.add(statCard("Confirmed",          countStatus("Confirmed"),                "✅", SUCCESS_BG, SUCCESS_FG));
        stats.add(statCard("Full Flights",       countFull(),                             "🚫", ERROR_BG,   ERROR_FG));
        Component component = stats.add(statCard("Pending Reschedules",String.valueOf(RebookingData()),"🕐", WARN_BG,    WARN_FG));
        inner.add(stats);
        inner.add(Box.createVerticalStrut(24));

        // Recent activity table
        inner.add(pageTitle("Recent Bookings"));
        inner.add(Box.createVerticalStrut(12));

        String[] cols = {"Booking ID", "Flight", "Passenger", "Route", "Date", "Class", "Status"};
        Object[][] rows = bookingsToRows();
        inner.add(styledTableCard(cols, rows, true));

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    private static char[] RebookingData() {
		// TODO Auto-generated method stub
		return null;
	}

	// ══════════════════════════════════════════════════════════════════════════
    // PAGE: TAB 1 — FLIGHTS (Add / Delete)
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildFlightsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Tab 1 — Flights", "Add new flights or remove existing ones from the system"));
        inner.add(Box.createVerticalStrut(20));

        // ── ADD FLIGHT CARD ──────────────────────────────────────────────────
        inner.add(sectionLabel("Add New Flight"));
        inner.add(Box.createVerticalStrut(10));

        RoundedPanel addCard = new RoundedPanel(12, CARD_BG);
        addCard.setLayout(new GridBagLayout());
        addCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        addCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JTextField fIdField    = styledField("e.g. FL-707");
        JTextField fFromField  = styledField("e.g. Tokyo (HND)");
        JTextField fToField    = styledField("e.g. Paris (CDG)");
        JTextField fDepField   = styledField("HH:MM");
        JTextField fArrField   = styledField("HH:MM");
        JTextField fPriceField = styledField("e.g. ¥55,000");
        JTextField fSeatsField = styledField("e.g. 180");

        JPanel addRow1 = new JPanel(new GridLayout(1, 4, 12, 0));
        addRow1.setOpaque(false);
        addRow1.add(labeledComp("Flight ID",  fIdField));
        addRow1.add(labeledComp("From",       fFromField));
        addRow1.add(labeledComp("To",         fToField));
        addRow1.add(labeledComp("Price",      fPriceField));

        JPanel addRow2 = new JPanel(new GridLayout(1, 3, 12, 0));
        addRow2.setOpaque(false);
        addRow2.add(labeledComp("Departure",  fDepField));
        addRow2.add(labeledComp("Arrival",    fArrField));
        addRow2.add(labeledComp("Seats",      fSeatsField));

        // Banner for add feedback
        JPanel addBanner = makeBanner();

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.gridx = 0; gc.gridy = 0;
        gc.insets = new Insets(18, 18, 8, 18);
        addCard.add(addRow1, gc);

        gc.gridy = 1;
        gc.insets = new Insets(0, 18, 8, 18);
        addCard.add(addRow2, gc);

        JButton addBtn = accentButton("+ Add Flight");
        gc.gridy = 2;
        gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(4, 18, 4, 18);
        addCard.add(addBtn, gc);

        gc.gridy = 3;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 18, 14, 18);
        addCard.add(addBanner, gc);

        inner.add(addCard);
        inner.add(Box.createVerticalStrut(22));

        // ── FLIGHTS TABLE ────────────────────────────────────────────────────
        inner.add(sectionLabel("Existing Flights"));
        inner.add(Box.createVerticalStrut(10));

        String[] cols = {"Flight ID", "From", "To", "Departs", "Arrives", "Price", "Seats Left", "Status"};
        flightTableModel = new DefaultTableModel(flightsToRows(), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable flightTable = buildTable(flightTableModel);
        JPanel tableCard = tableWrap(flightTable);
        inner.add(tableCard);
        inner.add(Box.createVerticalStrut(12));

        // Delete selected row
        JPanel delRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        delRow.setOpaque(false);
        delRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton delBtn = dangerButton("🗑  Delete Selected Flight");
        JPanel delBanner = makeBanner();
        delBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        delBtn.addActionListener(e -> {
            int row = flightTable.getSelectedRow();
            if (row < 0) {
                showBanner(delBanner, false, "Please select a flight row to delete.");
                return;
            }
            String fid = (String) flightTableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(null,
                "Delete flight " + fid + "? This cannot be undone.", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                flights.removeIf(f -> f[0].equals(fid));
                refreshFlightTable();
                showBanner(delBanner, true, "Flight " + fid + " deleted successfully.");
            }
        });
        delRow.add(delBtn);
        inner.add(delRow);
        inner.add(Box.createVerticalStrut(6));
        inner.add(delBanner);

        // Add flight action
        addBtn.addActionListener(e -> {
            String id    = fIdField.getText().trim();
            String from  = fFromField.getText().trim();
            String to    = fToField.getText().trim();
            String dep   = fDepField.getText().trim();
            String arr   = fArrField.getText().trim();
            String price = fPriceField.getText().trim();
            String seats = fSeatsField.getText().trim();

            if (id.isEmpty() || from.isEmpty() || to.isEmpty() || dep.isEmpty() || arr.isEmpty()) {
                showBanner(addBanner, false, "Please fill in all required fields.");
                return;
            }
            // Admin check: duplicate ID?
            for (String[] f : flights) {
                if (f[0].equalsIgnoreCase(id)) {
                    showBanner(addBanner, false, "Flight ID already exists. Use a unique ID.");
                    return;
                }
            }
            flights.add(new String[]{id, from, to, dep, arr, price.isEmpty() ? "—" : price,
                    seats.isEmpty() ? "—" : seats, "Available"});
            refreshFlightTable();
            clearFields(fIdField, fFromField, fToField, fDepField, fArrField, fPriceField, fSeatsField);
            showBanner(addBanner, true, "Flight " + id + " added successfully.");
        });

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: TAB 2 — BOOK TICKET (on behalf of client)
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildBookTicketPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Tab 2 — Book Ticket", "Book a flight on behalf of a client — admin checks applied"));
        inner.add(Box.createVerticalStrut(20));

        // ── Booking form card ────────────────────────────────────────────────
        RoundedPanel formCard = new RoundedPanel(12, CARD_BG);
        formCard.setLayout(new GridBagLayout());
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        // Client details
        JTextField clientNameField  = styledField("Full name (e.g. Tanaka Kenji)");
        JTextField clientEmailField = styledField("Client email address");
        JTextField clientIdField    = styledField("Client ID / Passport no.");

        JPanel clientRow = new JPanel(new GridLayout(1, 3, 12, 0));
        clientRow.setOpaque(false);
        clientRow.add(labeledComp("Client Name *",  clientNameField));
        clientRow.add(labeledComp("Client Email",   clientEmailField));
        clientRow.add(labeledComp("Client ID *",    clientIdField));

        // Flight selection
        String[] flightIds = buildFlightIdList();
        JComboBox<String> flightBox = styledCombo(flightIds);

        String[] classOpts = {"Economy", "Business", "First Class"};
        JComboBox<String> classBox = styledCombo(classOpts);

        JTextField dateField  = styledField("YYYY-MM-DD");
        JTextField seatField  = styledField("e.g. 14A (optional)");

        JPanel flightRow = new JPanel(new GridLayout(1, 4, 12, 0));
        flightRow.setOpaque(false);
        flightRow.add(labeledComp("Select Flight *", flightBox));
        flightRow.add(labeledComp("Travel Date *",   dateField));
        flightRow.add(labeledComp("Class *",         classBox));
        flightRow.add(labeledComp("Seat Preference", seatField));

        // Admin notes
        JTextField notesField = styledField("Special requests, notes for this booking…");
        JPanel notesRow = new JPanel(new GridLayout(1, 1));
        notesRow.setOpaque(false);
        notesRow.add(labeledComp("Admin Notes", notesField));

        // Validate info box
        RoundedPanel infoBox = new RoundedPanel(8, WARN_BG);
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 211, 77), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel infoLbl = new JLabel("⚠  Admin validation: seat availability and client ID will be checked before saving.");
        infoLbl.setFont(F_SMALL);
        infoLbl.setForeground(WARN_FG);
        infoBox.add(infoLbl, BorderLayout.CENTER);

        JPanel bookBanner = makeBanner();

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(18, 18, 10, 18);
        formCard.add(clientRow, gc);
        gc.gridy = 1; gc.insets = new Insets(0, 18, 10, 18);
        formCard.add(flightRow, gc);
        gc.gridy = 2; gc.insets = new Insets(0, 18, 10, 18);
        formCard.add(notesRow, gc);
        gc.gridy = 3; gc.insets = new Insets(0, 18, 10, 18);
        formCard.add(infoBox, gc);

        JButton bookBtn = accentButton("✔  Confirm Booking");
        gc.gridy = 4; gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.CENTER;
        gc.insets = new Insets(4, 18, 4, 18);
        formCard.add(bookBtn, gc);

        gc.gridy = 5; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 18, 14, 18);
        formCard.add(bookBanner, gc);

        bookBtn.addActionListener(e -> {
            String client   = clientNameField.getText().trim();
            String clientId = clientIdField.getText().trim();
            String flight   = (String) flightBox.getSelectedItem();
            String date     = dateField.getText().trim();
            String cls      = (String) classBox.getSelectedItem();

            // Validate: required fields
            if (client.isEmpty() || clientId.isEmpty() || date.isEmpty()
                    || flight == null || flight.equals("— No flights available —")) {
                showBanner(bookBanner, false, "Validation failed: Please fill in all required (*) fields.");
                return;
            }
            // Validate: flight not full (admin check)
            String flightCode = flight.split(" ")[0];
            boolean isFull = flights.stream()
                    .anyMatch(f -> f[0].equals(flightCode) && f[7].equals("Full"));
            if (isFull) {
                showBanner(bookBanner, false, "Admin check failed: Flight " + flightCode + " is full. Cannot book.");
                return;
            }
            // Save booking
            String newId = "BK-" + String.format("%04d", (int)(Math.random() * 9000) + 1000);
            String routeDisplay = flight.contains("→") ? flight : flightCode;
            bookings.add(new String[]{newId, flightCode, client, routeDisplay, date, cls, "Confirmed"});
            refreshBookingTable();
            clearFields(clientNameField, clientEmailField, clientIdField, dateField, seatField, notesField);
            showBanner(bookBanner, true, "Booking " + newId + " confirmed for " + client + " on " + flightCode + ".");
        });

        inner.add(formCard);
        inner.add(Box.createVerticalStrut(22));

        // Recent bookings summary
        inner.add(sectionLabel("Recently Booked"));
        inner.add(Box.createVerticalStrut(10));
        String[] cols = {"Booking ID", "Flight", "Passenger", "Route", "Date", "Class", "Status"};
        bookingTableModel = new DefaultTableModel(bookingsToRows(), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        inner.add(tableWrap(buildTable(bookingTableModel)));

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: TAB 3 — ALL BOOKINGS (View all, cancel any)
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildAllBookingsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Tab 3 — All Bookings", "View, search, and cancel any booking across all clients"));
        inner.add(Box.createVerticalStrut(20));

        // ── Search / filter bar ──────────────────────────────────────────────
        RoundedPanel filterCard = new RoundedPanel(10, CARD_BG);
        filterCard.setLayout(new GridBagLayout());
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JTextField searchField = styledField("Search by passenger name, booking ID, or flight…");
        String[] statusOpts = {"All Statuses", "Confirmed", "Completed", "Cancelled"};
        JComboBox<String> statusBox = styledCombo(statusOpts);
        JButton filterBtn = accentButton("Filter");

        JPanel filterRow = new JPanel(new GridLayout(1, 3, 12, 0));
        filterRow.setOpaque(false);
        filterRow.add(labeledComp("Search", searchField));
        filterRow.add(labeledComp("Status", statusBox));
        JPanel filterBtnWrap = new JPanel(new BorderLayout());
        filterBtnWrap.setOpaque(false);
        JLabel spacer = new JLabel(" "); spacer.setFont(F_LABEL);
        filterBtnWrap.add(spacer, BorderLayout.NORTH);
        filterBtnWrap.add(filterBtn, BorderLayout.CENTER);
        filterRow.add(filterBtnWrap);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(14, 16, 14, 16);
        filterCard.add(filterRow, gc);

        inner.add(filterCard);
        inner.add(Box.createVerticalStrut(16));

        // ── Bookings table ───────────────────────────────────────────────────
        String[] cols = {"Booking ID", "Flight", "Passenger", "Route", "Date", "Class", "Status"};
        DefaultTableModel allModel = new DefaultTableModel(bookingsToRows(), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable allTable = buildTable(allModel);
        inner.add(tableWrap(allTable));
        inner.add(Box.createVerticalStrut(12));

        // Action row
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelBtn  = dangerButton("✕  Cancel Selected Booking");
        JButton refreshBtn = ghostButton("↻  Refresh");
        JPanel actionBanner = makeBanner();

        cancelBtn.addActionListener(e -> {
            int row = allTable.getSelectedRow();
            if (row < 0) {
                showBanner(actionBanner, false, "Please select a booking to cancel.");
                return;
            }
            String bid    = (String) allModel.getValueAt(row, 0);
            String status = (String) allModel.getValueAt(row, 6);
            if (status.equals("Cancelled")) {
                showBanner(actionBanner, false, "Booking " + bid + " is already cancelled.");
                return;
            }
            if (status.equals("Completed")) {
                showBanner(actionBanner, false, "Cannot cancel a completed booking.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(null,
                "Cancel booking " + bid + "? This action cannot be undone.", "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                bookings.stream().filter(b -> b[0].equals(bid)).findFirst().ifPresent(b -> b[6] = "Cancelled");
                allModel.setValueAt("Cancelled", row, 6);
                showBanner(actionBanner, true, "Booking " + bid + " has been cancelled.");
            }
        });

        refreshBtn.addActionListener(e -> {
            allModel.setDataVector(bookingsToRows(), cols);
            showBanner(actionBanner, true, "Booking list refreshed.");
        });

        // Filter action
        filterBtn.addActionListener(e -> {
            String query      = searchField.getText().trim().toLowerCase();
            String statusFilt = (String) statusBox.getSelectedItem();
            ArrayList<String[]> filtered = new ArrayList<>();
            for (String[] b : bookings) {
                boolean matchQ = query.isEmpty()
                        || b[0].toLowerCase().contains(query)
                        || b[2].toLowerCase().contains(query)
                        || b[1].toLowerCase().contains(query);
                boolean matchS = statusFilt.equals("All Statuses") || b[6].equals(statusFilt);
                if (matchQ && matchS) filtered.add(b);
            }
            Object[][] rows = new Object[filtered.size()][];
            for (int i = 0; i < filtered.size(); i++) rows[i] = filtered.get(i);
            allModel.setDataVector(rows, cols);
        });

        actionRow.add(cancelBtn);
        actionRow.add(refreshBtn);
        inner.add(actionRow);
        inner.add(Box.createVerticalStrut(6));
        inner.add(actionBanner);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: RESCHEDULE REQUESTS
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildReschedulePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Reschedule Requests",
                "Review, approve or reject reschedule requests submitted by clients"));
        inner.add(Box.createVerticalStrut(20));

        // ── Summary chips ────────────────────────────────────────────────────
        JPanel chips = new JPanel(new GridLayout(1, 3, 16, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        chips.add(statCard("Pending",  String.valueOf(RebookingData()),  "🕐", WARN_BG,    WARN_FG));
        chips.add(statCard("Approved", String.valueOf(RebookingData()), "✅", SUCCESS_BG, SUCCESS_FG));
        chips.add(statCard("Rejected", String.valueOf(RebookingData()), "✕",  ERROR_BG,   ERROR_FG));
        inner.add(chips);
        inner.add(Box.createVerticalStrut(22));

        // ── Warning note ─────────────────────────────────────────────────────
        RoundedPanel infoBox = new RoundedPanel(8, WARN_BG);
        infoBox.setLayout(new BorderLayout());
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 211, 77), 1, true),
                new EmptyBorder(9, 14, 9, 14)));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JLabel infoLbl = new JLabel(
            "⚠  Approving a request will update the booking date in the client record. Rejection retains the original date.");
        infoLbl.setFont(F_SMALL);
        infoLbl.setForeground(WARN_FG);
        infoBox.add(infoLbl, BorderLayout.CENTER);
        inner.add(infoBox);
        inner.add(Box.createVerticalStrut(14));

        // ── Requests table ───────────────────────────────────────────────────
        String[] rCols = {"Booking ID", "Flight", "Route", "Original Date",
                          "Requested Date", "Reason", "Passenger", "Status"};

        DefaultTableModel rescheduleModel = new DefaultTableModel(rescheduleRows(rCols.length), rCols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable rescheduleTable = buildTable(rescheduleModel);
        inner.add(tableWrap(rescheduleTable));
        inner.add(Box.createVerticalStrut(12));

        // ── Action row ───────────────────────────────────────────────────────
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actRow.setOpaque(false);
        actRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton approveBtn  = accentButton("✔  Approve");
        JButton rejectBtn   = dangerButton("✕  Reject");
        JButton refreshBtn  = ghostButton("↻  Refresh");
        JPanel  rBanner     = makeBanner();
        rBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        approveBtn.addActionListener(e -> {
            int row = rescheduleTable.getSelectedRow();
            if (row < 0) { showBanner(rBanner, false, "Select a request row first."); return; }
            String status = (String) rescheduleModel.getValueAt(row, 7);
            if (!status.equals("Pending")) { showBanner(rBanner, false, "Only Pending requests can be actioned."); return; }

            // Prompt for optional admin note
            String note = JOptionPane.showInputDialog(null,
                "Optional note to client (leave blank for default):", "Approve — Admin Note",
                JOptionPane.PLAIN_MESSAGE);
            if (note == null) return; // cancelled

            String bid     = (String) rescheduleModel.getValueAt(row, 0);
            String newDate = (String) rescheduleModel.getValueAt(row, 4);

            // Approve in shared store
            for (int i = 0; i < RebookingData.requests.size(); i++) {
                String[] r = RebookingData.requests.get(i);
                if (r[0].equals(bid) && r[6].equals("Pending")) {
                    RebookingData();
                    break;
                }
            }
            // Update booking date in client-side BOOKINGS array
            final String AirlineApp = null; {
            	Object[] bk;
            	if (bk[0].equals(bid)) { bk[3] = newDate; break; }
            	}
            // Refresh table + chips
            rescheduleModel.setDataVector(rescheduleRows(rCols.length), rCols);
            refreshChips(chips);
            showBanner(rBanner, true, "✔  Approved: " + bid + " — new date set to " + newDate);
        });

        rejectBtn.addActionListener(e -> {
            int row = rescheduleTable.getSelectedRow();
            if (row < 0) { showBanner(rBanner, false, "Select a request row first."); return; }
            String status = (String) rescheduleModel.getValueAt(row, 7);
            if (!status.equals("Pending")) { showBanner(rBanner, false, "Only Pending requests can be actioned."); return; }

            String note = JOptionPane.showInputDialog(null,
                "Reason for rejection (shown to client):", "Reject — Admin Note",
                JOptionPane.PLAIN_MESSAGE);
            if (note == null) return;

            String bid = (String) rescheduleModel.getValueAt(row, 0);
            for (int i = 0; i < RebookingData.requests.size(); i++) {
                String[] r = RebookingData.requests.get(i);
                if (r[0].equals(bid) && r[6].equals("Pending")) {
                    RebookingData.reject(i, note);
                    break;
                }
            }
            rescheduleModel.setDataVector(rescheduleRows(rCols.length), rCols);
            refreshChips(chips);
            showBanner(rBanner, false, "✕  Rejected: " + bid + " — original date retained.");
        });

        refreshBtn.addActionListener(e -> {
            rescheduleModel.setDataVector(rescheduleRows(rCols.length), rCols);
            refreshChips(chips);
            showBanner(rBanner, true, "List refreshed — " + RebookingData() + " pending.");
        });

        actRow.add(approveBtn);
        actRow.add(rejectBtn);
        actRow.add(refreshBtn);
        inner.add(actRow);
        inner.add(Box.createVerticalStrut(6));
        inner.add(rBanner);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DATA HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Build table rows from RebookingData.requests — cols: BID, FID, Route, OldDate, NewDate, Reason, Passenger, Status */
    static Object[][] rescheduleRows(int colCount) {
        java.util.List<String[]> reqs = RebookingData;
        if (reqs.isEmpty()) return new Object[0][colCount];
        Object[][] rows = new Object[reqs.size()][colCount];
        for (int i = 0; i < reqs.size(); i++) {
            String[] r = reqs.get(i);
            // r: [0]bid [1]fid [2]route [3]origDate [4]reqDate [5]reason [6]status [7]adminNote [8]passenger
            rows[i] = new Object[]{ r[0], r[1], r[2], r[3], r[4], r[5], r[8], r[6] };
        }
        return rows;
    }

    /** Refresh the 3 summary chip labels after an approve/reject action */
    static void refreshChips(JPanel chips) {
        // chips has 3 RoundedPanel children — each has val label at index 1
        Component[] panels = chips.getComponents();
        if (panels.length < 3) return;
        long[] counts = { RebookingData.countPending(), RebookingData.countApproved(), RebookingData.countRejected() };
        for (int i = 0; i < 3; i++) {
            if (panels[i] instanceof JPanel) {
                Component[] kids = ((JPanel) panels[i]).getComponents();
                // statCard layout: [icon, strut, val, strut, label]
                if (kids.length >= 3 && kids[2] instanceof JLabel) {
                    ((JLabel) kids[2]).setText(String.valueOf(counts[i]));
                }
            }
        }
        chips.revalidate();
        chips.repaint();
    }

    static Object[][] flightsToRows() {
        Object[][] rows = new Object[flights.size()][];
        for (int i = 0; i < flights.size(); i++) rows[i] = flights.get(i);
        return rows;
    }

    static Object[][] bookingsToRows() {
        Object[][] rows = new Object[bookings.size()][];
        for (int i = 0; i < bookings.size(); i++) rows[i] = bookings.get(i);
        return rows;
    }

    static String[] buildFlightIdList() {
        if (flights.isEmpty()) return new String[]{"— No flights available —"};
        String[] ids = new String[flights.size()];
        for (int i = 0; i < flights.size(); i++)
            ids[i] = flights.get(i)[0] + "  " + flights.get(i)[1] + " → " + flights.get(i)[2];
        return ids;
    }

    static void refreshFlightTable() {
        if (flightTableModel != null)
            flightTableModel.setDataVector(flightsToRows(),
                new Object[]{"Flight ID","From","To","Departs","Arrives","Price","Seats Left","Status"});
    }

    static void refreshBookingTable() {
        if (bookingTableModel != null)
            bookingTableModel.setDataVector(bookingsToRows(),
                new Object[]{"Booking ID","Flight","Passenger","Route","Date","Class","Status"});
    }

    static String countStatus(String status) {
        long c = bookings.stream().filter(b -> b[6].equals(status)).count();
        return String.valueOf(c);
    }

    static String countFull() {
        long c = flights.stream().filter(f -> f[7].equals("Full")).count();
        return String.valueOf(c);
    }

    static void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI COMPONENT HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel scrollWrap(JPanel page) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    static JPanel pageHeader(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(title);
        t.setFont(F_HERO);
        t.setForeground(TEXT_MAIN);
        JLabel s = new JLabel(sub);
        s.setFont(F_PLAIN);
        s.setForeground(TEXT_MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    static JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_H2);
        l.setForeground(TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JPanel statCard(String label, String value, String icon, Color bg, Color fg) {
        RoundedPanel card = new RoundedPanel(10, bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(fg);
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_SMALL);
        lbl.setForeground(TEXT_MUTED);
        card.add(ico);
        card.add(Box.createVerticalStrut(6));
        card.add(val);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);
        return card;
    }

    static JPanel styledTableCard(String[] cols, Object[][] rows, boolean useModel) {
        DefaultTableModel m = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        return tableWrap(buildTable(m));
    }

    static JTable buildTable(DefaultTableModel model) {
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
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? ADM_LIGHT : (row % 2 == 0 ? CARD_BG : new Color(250, 249, 254)));
                String s = val == null ? "" : val.toString();
                if (s.equals("Available") || s.equals("Confirmed"))  setForeground(SUCCESS_FG);
                else if (s.equals("Full") || s.equals("Cancelled"))  setForeground(ERROR_FG);
                else if (s.equals("Completed"))                       setForeground(BLUE);
                else                                                  setForeground(TEXT_MAIN);
                return this;
            }
        });
        return table;
    }

    static JPanel tableWrap(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        sp.setPreferredSize(new Dimension(0, Math.min(table.getRowCount(), 8) * table.getRowHeight() + 42));
        sp.getViewport().setBackground(CARD_BG);
        RoundedPanel wrap = new RoundedPanel(10, CARD_BG);
        wrap.setLayout(new BorderLayout());
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    static JPanel makeBanner() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        b.setBackground(SUCCESS_BG);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setVisible(false);
        b.add(new JLabel(""));  // icon
        b.add(new JLabel(""));  // text
        return b;
    }

    static void showBanner(JPanel banner, boolean success, String msg) {
        banner.setBackground(success ? SUCCESS_BG : ERROR_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        success ? new Color(167, 243, 208) : new Color(252, 165, 165), 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        Component[] comps = banner.getComponents();
        if (comps.length >= 2) {
            ((JLabel) comps[0]).setText(success ? "✓ " : "✕ ");
            ((JLabel) comps[0]).setForeground(success ? SUCCESS_FG : ERROR_FG);
            ((JLabel) comps[1]).setText(msg);
            ((JLabel) comps[1]).setFont(F_PLAIN);
            ((JLabel) comps[1]).setForeground(success ? SUCCESS_FG : ERROR_FG);
        }
        banner.setVisible(true);
        banner.revalidate();
    }

    // ── Input helpers ─────────────────────────────────────────────────────────
    static JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont());
                    g2.drawString(placeholder, 8, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        f.setFont(F_PLAIN);
        f.setForeground(TEXT_MAIN);
        f.setBackground(CARD_BG);
        f.setCaretColor(ADM_ACCENT);
        f.setPreferredSize(new Dimension(0, 36));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ADM_ACCENT, 1, true),
                        new EmptyBorder(4, 8, 4, 8)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        new EmptyBorder(4, 8, 4, 8)));
            }
        });
        return f;
    }

    static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(F_PLAIN);
        c.setBackground(CARD_BG);
        c.setForeground(TEXT_MAIN);
        c.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        c.setPreferredSize(new Dimension(0, 36));
        return c;
    }

    static JPanel labeledComp(String label, JComponent comp) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(comp);
        return p;
    }

    // ── Button variants ───────────────────────────────────────────────────────
    static JButton accentButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? ADM_NAV : ADM_ACCENT);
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
        btn.setMargin(new Insets(8, 18, 8, 18));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    static JButton dangerButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(160, 20, 20) : ERROR_FG);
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
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    static JButton ghostButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(F_PLAIN);
        btn.setForeground(ADM_ACCENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 6, 8, 6));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    static JButton whiteOutlineButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, getModel().isRollover() ? 50 : 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(255, 255, 255, 140));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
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

    // ── Rounded panel ─────────────────────────────────────────────────────────
    static class RoundedPanel extends JPanel {
        private final int r;
        private final Color bg;
        RoundedPanel(int r, Color bg) { this.r = r; this.bg = bg; setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), r*2, r*2);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER_CLR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, r*2, r*2);
            g2.dispose();
        }
    }
}