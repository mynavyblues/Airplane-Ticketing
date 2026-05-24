package AirplaneTicketing;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class Clientside {

    // ── Brand colors ──────────────────────────────────────────────────────────
    static final Color BLUE       = new Color(0, 102, 204);
    static final Color BLUE_DARK  = new Color(0,  80, 170);
    static final Color BLUE_LIGHT = new Color(230, 241, 255);
    static final Color BG         = new Color(245, 247, 250);
    static final Color CARD_BG    = Color.WHITE;
    static final Color BORDER_CLR = new Color(210, 215, 225);
    static final Color TEXT_MAIN  = new Color(30,  30,  40);
    static final Color TEXT_MUTED = new Color(110, 110, 125);
    static final Color SUCCESS_BG = new Color(236, 253, 245);
    static final Color SUCCESS_FG = new Color(22, 128, 72);
    static final Color ERROR_BG   = new Color(254, 242, 242);
    static final Color ERROR_FG   = new Color(185, 28,  28);
    static final Color NAV_BG     = new Color(0,  70, 140);
    static final Color NAV_HOVER  = new Color(0,  90, 170);

    static final Font F_PLAIN  = new Font("Segoe UI", Font.PLAIN,  14);
    static final Font F_BOLD   = new Font("Segoe UI", Font.BOLD,   14);
    static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN,  12);
    static final Font F_LABEL  = new Font("Segoe UI", Font.BOLD,   12);
    static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,   22);
    static final Font F_H2     = new Font("Segoe UI", Font.BOLD,   16);
    static final Font F_HERO   = new Font("Segoe UI", Font.BOLD,   30);

    // ── Shared state ──────────────────────────────────────────────────────────
    static String loggedInUser = "John Doe";
    static CardLayout cardLayout;
    static JPanel pageContainer;

    // ── Sample data ───────────────────────────────────────────────────────────
    static final String[][] FLIGHTS = {
        {"FL-101", "Tokyo (HND)", "Seoul (ICN)",    "08:30", "10:45", "¥18,500", "Available"},
        {"FL-202", "Tokyo (NRT)", "Singapore (SIN)","14:00", "19:30", "¥42,000", "Available"},
        {"FL-303", "Tokyo (HND)", "Osaka (ITM)",    "07:00", "07:55", "¥8,200",  "Available"},
        {"FL-404", "Tokyo (NRT)", "New York (JFK)", "11:00", "11:00", "¥98,000", "Full"},
        {"FL-505", "Tokyo (HND)", "Bangkok (BKK)",  "22:30", "03:45", "¥35,000", "Available"},
        {"FL-606", "Tokyo (NRT)", "London (LHR)",   "13:15", "17:20", "¥112,000","Available"},
    };

    static final String[][] BOOKINGS = {
        {"BK-0012", "FL-101", "Tokyo → Seoul",        "2026-06-15", "08:30", "Economy", "Confirmed"},
        {"BK-0034", "FL-505", "Tokyo → Bangkok",      "2026-07-02", "22:30", "Business","Confirmed"},
        {"BK-0051", "FL-303", "Tokyo → Osaka",        "2026-05-20", "07:00", "Economy", "Completed"},
    };

    // Reschedule requests are stored in RebookingData (shared with AdminApp)

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SkyWay Airlines");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 680);
            frame.setMinimumSize(new Dimension(820, 600));

            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(BG);

            // Top nav bar
            root.add(buildNavBar(), BorderLayout.NORTH);

            // Page container (CardLayout)
            cardLayout = new CardLayout();
            pageContainer = new JPanel(cardLayout);
            pageContainer.setBackground(BG);

            pageContainer.add(buildDashboardPage(), "dashboard");
            pageContainer.add(buildSearchPage(),    "search");
            pageContainer.add(buildBookingsPage(),  "bookings");
            pageContainer.add(buildProfilePage(),   "profile");

            root.add(pageContainer, BorderLayout.CENTER);

            // Status bar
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
        nav.setBackground(NAV_BG);
        nav.setPreferredSize(new Dimension(0, 58));
        nav.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Logo
        JLabel logo = new JLabel("✈  SkyWay Airlines");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        nav.add(logo, BorderLayout.WEST);

        // Nav links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setBackground(NAV_BG);
        String[] pages  = {"Dashboard", "Search Flights", "My Bookings", "Profile"};
        String[] keys   = {"dashboard", "search", "bookings", "profile"};
        for (int i = 0; i < pages.length; i++) {
            links.add(navButton(pages[i], keys[i]));
        }
        nav.add(links, BorderLayout.CENTER);

        // User chip
        JLabel user = new JLabel("  " + loggedInUser + "  ▾");
        user.setFont(F_SMALL);
        user.setForeground(new Color(255,255,255,200));
        user.setBorder(BorderFactory.createLineBorder(new Color(255,255,255,60), 1, true));
        user.setOpaque(true);
        user.setBackground(new Color(255,255,255,30));
        nav.add(user, BorderLayout.EAST);

        return nav;
    }

    static JButton navButton(String label, String pageKey) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(NAV_HOVER);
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
        bar.setBackground(new Color(235, 238, 245));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
                new EmptyBorder(4, 16, 4, 16)));
        bar.setPreferredSize(new Dimension(0, 28));
        JLabel info = new JLabel("Logged in as: " + loggedInUser + "   |   SkyWay Airlines Client v1.0");
        info.setFont(F_SMALL);
        info.setForeground(TEXT_MUTED);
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

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        // Hero card
        RoundedPanel hero = new RoundedPanel(14, BLUE);
        hero.setLayout(new BorderLayout());
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel heroTitle = new JLabel("Welcome back, " + loggedInUser + "! ✈");
        heroTitle.setFont(F_HERO);
        heroTitle.setForeground(Color.WHITE);
        JLabel heroSub = new JLabel("Ready for your next journey? Explore flights below.");
        heroSub.setFont(F_PLAIN);
        heroSub.setForeground(new Color(255, 255, 255, 190));
        heroText.add(heroTitle);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(heroSub);
        hero.add(heroText, BorderLayout.WEST);

        JButton heroBtn = blueButton("Search Flights →");
        heroBtn.setBackground(Color.WHITE);
        heroBtn.setForeground(BLUE);
        heroBtn.addActionListener(e -> cardLayout.show(pageContainer, "search"));
        JPanel heroBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        heroBtnPanel.setOpaque(false);
        heroBtnPanel.add(heroBtn);
        hero.add(heroBtnPanel, BorderLayout.EAST);

        inner.add(hero);
        inner.add(Box.createVerticalStrut(24));

        // Stats row
        inner.add(pageTitle("Overview"));
        inner.add(Box.createVerticalStrut(12));

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(statCard("My Bookings", "3", "✈"));
        stats.add(statCard("Upcoming Flights", "2", "📅"));
        stats.add(statCard("Miles Earned", "12,450", "⭐"));
        inner.add(stats);
        inner.add(Box.createVerticalStrut(24));

        // Recent bookings table
        inner.add(pageTitle("Recent Bookings"));
        inner.add(Box.createVerticalStrut(12));

        String[] cols = {"Booking ID", "Flight", "Route", "Date", "Class", "Status"};
        Object[][] rows = new Object[BOOKINGS.length][6];
        for (int i = 0; i < BOOKINGS.length; i++) {
            rows[i] = new Object[]{BOOKINGS[i][0], BOOKINGS[i][1], BOOKINGS[i][2],
                    BOOKINGS[i][3], BOOKINGS[i][5], BOOKINGS[i][6]};
        }
        inner.add(styledTableCard(cols, rows));
        inner.add(Box.createVerticalStrut(16));

        // View all bookings link
        JButton viewAll = ghostButton("View all bookings →");
        viewAll.addActionListener(e -> cardLayout.show(pageContainer, "bookings"));
        inner.add(viewAll);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: SEARCH FLIGHTS
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildSearchPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Search Flights", "Find and book your next flight"));
        inner.add(Box.createVerticalStrut(20));

        // ── Search form card ─────────────────────────────────────────────────
        RoundedPanel formCard = new RoundedPanel(12, CARD_BG);
        formCard.setLayout(new GridBagLayout());
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        // Row 1: 5 equal columns, centered with padding
        JTextField fromField = styledField("From (e.g. Tokyo)");
        JTextField toField   = styledField("To (e.g. Seoul)");
        JTextField dateField = styledField("Date (YYYY-MM-DD)");
        String[] paxOpts   = {"1 Passenger", "2 Passengers", "3 Passengers", "4 Passengers"};
        String[] classOpts = {"Economy", "Business", "First Class"};
        JComboBox<String> paxBox   = styledCombo(paxOpts);
        JComboBox<String> classBox = styledCombo(classOpts);

        JPanel row1 = new JPanel(new GridLayout(1, 5, 12, 0));
        row1.setOpaque(false);
        row1.add(labeledComp("From", fromField));
        row1.add(labeledComp("To", toField));
        row1.add(labeledComp("Date", dateField));
        row1.add(labeledComp("Passengers", paxBox));
        row1.add(labeledComp("Class", classBox));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 20, 12, 20);
        formCard.add(row1, gbc);

        // Row 2: Search button centered
        JButton searchBtn = blueButton("Search Flights");
        searchBtn.setPreferredSize(new Dimension(180, 38));

        gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 20, 20, 20);
        formCard.add(searchBtn, gbc);

        inner.add(formCard);
        inner.add(Box.createVerticalStrut(20));

        // ── Results table ────────────────────────────────────────────────────
        inner.add(pageTitle("Available Flights"));
        inner.add(Box.createVerticalStrut(12));

        String[] cols = {"Flight", "From", "To", "Departs", "Arrives", "Price", "Status"};
        Object[][] rows = new Object[FLIGHTS.length][];
        for (int i = 0; i < FLIGHTS.length; i++) rows[i] = FLIGHTS[i];

        JPanel tableCard = styledTableCard(cols, rows);
        inner.add(tableCard);
        inner.add(Box.createVerticalStrut(16));

        // Banner
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setBackground(BLUE_LIGHT);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 210, 240), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        banner.setVisible(false);

        JLabel bannerTxt = new JLabel("Booking confirmed! Check My Bookings for details.");
        bannerTxt.setFont(F_PLAIN);
        bannerTxt.setForeground(BLUE);
        banner.add(new JLabel("✓ "));
        banner.add(bannerTxt);
        inner.add(banner);

        searchBtn.addActionListener(e -> {
            // Simulate search action (already showing all flights as demo)
            banner.setVisible(false);
        });

        // Book button below table
        JButton bookBtn = blueButton("Book Selected Flight");
        bookBtn.addActionListener(e -> {
            banner.setVisible(true);
            banner.revalidate();
        });
        inner.add(Box.createVerticalStrut(8));
        inner.add(bookBtn);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: MY BOOKINGS
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildBookingsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Bookings", "Manage and view all your flight reservations"));
        inner.add(Box.createVerticalStrut(20));

        // Filter row
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] filters = {"All", "Confirmed", "Completed", "Cancelled"};
        ButtonGroup group = new ButtonGroup();
        for (String f : filters) {
            JToggleButton tb = filterToggle(f, f.equals("All"));
            group.add(tb);
            filterRow.add(tb);
        }
        inner.add(filterRow);
        inner.add(Box.createVerticalStrut(16));

        // Booking cards
        for (String[] b : BOOKINGS) {
            inner.add(bookingCard(b));
            inner.add(Box.createVerticalStrut(12));
        }

        // Cancel confirmation banner
        JPanel cancelBanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cancelBanner.setBackground(ERROR_BG);
        cancelBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(252, 165, 165), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        cancelBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancelBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cancelBanner.setVisible(false);
        JLabel cancelTxt = new JLabel("Booking cancelled. Refund will be processed in 5-7 business days.");
        cancelTxt.setFont(F_PLAIN);
        cancelTxt.setForeground(ERROR_FG);
        cancelBanner.add(cancelTxt);
        inner.add(cancelBanner);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    static JPanel bookingCard(String[] b) {
        // b: {bookingId, flightId, route, date, time, class, status}
        RoundedPanel card = new RoundedPanel(10, CARD_BG);
        card.setLayout(new BorderLayout());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel route = new JLabel(b[2]);
        route.setFont(F_H2);
        route.setForeground(TEXT_MAIN);

        JLabel details = new JLabel(b[1] + "  ·  " + b[3] + "  ·  Dep " + b[4] + "  ·  " + b[5]);
        details.setFont(F_SMALL);
        details.setForeground(TEXT_MUTED);

        JLabel booking = new JLabel("Booking " + b[0]);
        booking.setFont(F_LABEL);
        booking.setForeground(BLUE);

        left.add(booking);
        left.add(Box.createVerticalStrut(4));
        left.add(route);
        left.add(Box.createVerticalStrut(4));
        left.add(details);
        card.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        // Status chip
        boolean confirmed = b[6].equals("Confirmed");
        boolean completed = b[6].equals("Completed");
        JLabel statusChip = new JLabel("  " + b[6] + "  ");
        statusChip.setFont(F_SMALL);
        statusChip.setOpaque(true);
        if (confirmed) {
            statusChip.setBackground(SUCCESS_BG);
            statusChip.setForeground(SUCCESS_FG);
        } else {
            statusChip.setBackground(BLUE_LIGHT);
            statusChip.setForeground(BLUE);
        }
        statusChip.setBorder(BorderFactory.createLineBorder(confirmed
                ? new Color(167, 243, 208) : new Color(180, 210, 240), 1, true));

        right.add(statusChip);

        if (confirmed) {
            JButton cancel = ghostButton("Cancel");
            cancel.setForeground(ERROR_FG);
            right.add(cancel);

            // Reschedule button — opens dialog for client to request new date
            JButton rescheduleBtn = new JButton("Reschedule") {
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
            rescheduleBtn.setFont(F_BOLD);
            rescheduleBtn.setForeground(Color.WHITE);
            rescheduleBtn.setContentAreaFilled(false);
            rescheduleBtn.setBorderPainted(false);
            rescheduleBtn.setFocusPainted(false);
            rescheduleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rescheduleBtn.setMargin(new Insets(6, 14, 6, 14));

            rescheduleBtn.addActionListener(e -> {
                // Check if a pending request already exists for this booking
                if (RebookingData.hasPending(b[0])) {
                    JOptionPane.showMessageDialog(null,
                        "A reschedule request for " + b[0] + " is already pending admin approval.",
                        "Request Pending", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Dialog to collect new date + reason
                JPanel dialogPanel = new JPanel(new GridBagLayout());
                dialogPanel.setPreferredSize(new Dimension(380, 160));
                GridBagConstraints gc = new GridBagConstraints();
                gc.fill = GridBagConstraints.HORIZONTAL;
                gc.insets = new Insets(6, 8, 6, 8);

                JLabel infoLbl = new JLabel("<html><b>" + b[0] + "</b>  ·  " + b[2] + "  ·  Current date: " + b[3] + "</html>");
                infoLbl.setFont(F_SMALL);
                gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
                dialogPanel.add(infoLbl, gc);

                JLabel dateLbl = new JLabel("New Travel Date (YYYY-MM-DD):");
                dateLbl.setFont(F_LABEL);
                gc.gridy = 1; gc.gridwidth = 1; gc.weightx = 0.4;
                dialogPanel.add(dateLbl, gc);

                JTextField dateInput = new JTextField();
                gc.gridx = 1; gc.weightx = 0.6;
                dialogPanel.add(dateInput, gc);

                JLabel reasonLbl = new JLabel("Reason (optional):");
                reasonLbl.setFont(F_LABEL);
                gc.gridx = 0; gc.gridy = 2; gc.weightx = 0.4;
                dialogPanel.add(reasonLbl, gc);

                JTextField reasonInput = new JTextField();
                gc.gridx = 1; gc.weightx = 0.6;
                dialogPanel.add(reasonInput, gc);

                int result = JOptionPane.showConfirmDialog(null, dialogPanel,
                        "Request Reschedule", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    String newDate = dateInput.getText().trim();
                    String reason  = reasonInput.getText().trim();
                    if (newDate.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Please enter a new travel date.",
                                "Date Required", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    RebookingData.submitRequest(
                        b[0], b[1], b[2], b[3], newDate, reason, loggedInUser);
                    JOptionPane.showMessageDialog(null,
                        "<html>Reschedule request submitted for <b>" + b[0] + "</b>.<br>"
                        + "Requested new date: <b>" + newDate + "</b><br>"
                        + "Awaiting admin approval.</html>",
                        "Request Submitted", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            right.add(rescheduleBtn);
        }

        if (!completed) {
            JButton manage = blueButton("Manage");
            right.add(manage);
        }

        card.add(right, BorderLayout.EAST);
        return card;
    }


    // ══════════════════════════════════════════════════════════════════════════
    // PAGE: PROFILE
    // ══════════════════════════════════════════════════════════════════════════
    static JPanel buildProfilePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Profile", "Manage your personal information and preferences"));
        inner.add(Box.createVerticalStrut(20));

        // Avatar + name card
        RoundedPanel avatarCard = new RoundedPanel(12, CARD_BG);
        avatarCard.setLayout(new BorderLayout());
        avatarCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        avatarCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        avatarCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        avatarRow.setOpaque(false);

        // Circle avatar
        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE);
                g2.fillOval(0, 0, 56, 56);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                FontMetrics fm = g2.getFontMetrics();
                String initials = "JD";
                g2.drawString(initials, (56 - fm.stringWidth(initials)) / 2, 36);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(56, 56); }
        };

        JPanel nameCol = new JPanel();
        nameCol.setOpaque(false);
        nameCol.setLayout(new BoxLayout(nameCol, BoxLayout.Y_AXIS));
        JLabel nameL = new JLabel(loggedInUser);
        nameL.setFont(F_H2);
        nameL.setForeground(TEXT_MAIN);
        JLabel emailL = new JLabel("john.doe@email.com");
        emailL.setFont(F_SMALL);
        emailL.setForeground(TEXT_MUTED);
        JLabel tierL = new JLabel("⭐ Gold Member  ·  12,450 miles");
        tierL.setFont(F_SMALL);
        tierL.setForeground(new Color(161, 98, 7));
        nameCol.add(nameL);
        nameCol.add(Box.createVerticalStrut(3));
        nameCol.add(emailL);
        nameCol.add(Box.createVerticalStrut(3));
        nameCol.add(tierL);

        avatarRow.add(avatar);
        avatarRow.add(nameCol);
        avatarCard.add(avatarRow, BorderLayout.WEST);

        JButton editBtn = blueButton("Edit Profile");
        JPanel editWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        editWrap.setOpaque(false);
        editWrap.add(editBtn);
        avatarCard.add(editWrap, BorderLayout.EAST);

        inner.add(avatarCard);
        inner.add(Box.createVerticalStrut(20));

        // Personal details form card
        inner.add(pageTitle("Personal Details"));
        inner.add(Box.createVerticalStrut(12));

        RoundedPanel formCard = new RoundedPanel(12, CARD_BG);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField firstField = styledField("John");
        firstField.setText("John");
        JTextField lastField  = styledField("Doe");
        lastField.setText("Doe");
        row1.add(labeledComp("First name", firstField));
        row1.add(labeledComp("Last name", lastField));
        formCard.add(row1);
        formCard.add(Box.createVerticalStrut(12));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField emailF = styledField("john.doe@email.com");
        emailF.setText("john.doe@email.com");
        JTextField phoneF = styledField("+81 90-1234-5678");
        phoneF.setText("+81 90-1234-5678");
        row2.add(labeledComp("Email", emailF));
        row2.add(labeledComp("Phone", phoneF));
        formCard.add(row2);
        formCard.add(Box.createVerticalStrut(12));

        JPanel row3 = new JPanel(new GridLayout(1, 2, 16, 0));
        row3.setOpaque(false);
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField passportF = styledField("AB1234567");
        passportF.setText("AB1234567");
        JTextField dobF = styledField("1990-04-22");
        dobF.setText("1990-04-22");
        row3.add(labeledComp("Passport number", passportF));
        row3.add(labeledComp("Date of birth", dobF));
        formCard.add(row3);
        formCard.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveBtn = blueButton("Save Changes");
        JPanel saveBanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        saveBanner.setBackground(SUCCESS_BG);
        saveBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        saveBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        saveBanner.setVisible(false);
        JLabel saveTxt = new JLabel("Profile saved successfully!");
        saveTxt.setFont(F_PLAIN);
        saveTxt.setForeground(SUCCESS_FG);
        saveBanner.add(saveTxt);

        saveBtn.addActionListener(e -> {
            saveBanner.setVisible(true);
            saveBanner.revalidate();
        });

        btnRow.add(saveBtn);
        formCard.add(btnRow);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(saveBanner);

        inner.add(formCard);
        inner.add(Box.createVerticalStrut(20));

        // Preferences
        inner.add(pageTitle("Preferences"));
        inner.add(Box.createVerticalStrut(12));

        RoundedPanel prefCard = new RoundedPanel(12, CARD_BG);
        prefCard.setLayout(new BoxLayout(prefCard, BoxLayout.Y_AXIS));
        prefCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        prefCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        prefCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        prefCard.add(checkRow("Receive email notifications for flight updates"));
        prefCard.add(Box.createVerticalStrut(8));
        prefCard.add(checkRow("Receive SMS alerts for check-in reminders"));
        prefCard.add(Box.createVerticalStrut(8));
        prefCard.add(checkRow("Auto-select aisle seat when available"));

        inner.add(prefCard);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // HELPERS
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

    static JPanel statCard(String label, String value, String icon) {
        RoundedPanel card = new RoundedPanel(10, CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(BLUE);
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

    static JPanel styledTableCard(String[] cols, Object[][] rows) {
        DefaultTableModel model = new DefaultTableModel(rows, cols) {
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

        JTableHeader header = table.getTableHeader();
        header.setFont(F_LABEL);
        header.setBackground(new Color(248, 249, 251));
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        header.setPreferredSize(new Dimension(0, 38));

        // Color "Available"/"Full"/"Confirmed" cells
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? BLUE_LIGHT : (row % 2 == 0 ? CARD_BG : new Color(250, 251, 253)));
                String s = val == null ? "" : val.toString();
                if (s.equals("Available") || s.equals("Confirmed"))  setForeground(SUCCESS_FG);
                else if (s.equals("Full") || s.equals("Cancelled"))  setForeground(ERROR_FG);
                else if (s.equals("Completed"))                       setForeground(BLUE);
                else                                                  setForeground(TEXT_MAIN);
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        sp.setPreferredSize(new Dimension(0, table.getRowHeight() * rows.length + 40));
        sp.getViewport().setBackground(CARD_BG);

        RoundedPanel wrap = new RoundedPanel(10, CARD_BG);
        wrap.setLayout(new BorderLayout());
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    static JPanel checkRow(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JCheckBox cb = new JCheckBox(text);
        cb.setFont(F_PLAIN);
        cb.setForeground(TEXT_MAIN);
        cb.setSelected(true);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        row.add(cb);
        return row;
    }

    static JToggleButton filterToggle(String label, boolean selected) {
        JToggleButton tb = new JToggleButton(label, selected) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? BLUE : CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(isSelected() ? BLUE : BORDER_CLR);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tb.setFont(F_SMALL);
        tb.setForeground(selected ? Color.WHITE : TEXT_MAIN);
        tb.setContentAreaFilled(false);
        tb.setBorderPainted(false);
        tb.setFocusPainted(false);
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tb.setMargin(new Insets(6, 14, 6, 14));
        tb.addItemListener(e -> tb.setForeground(tb.isSelected() ? Color.WHITE : TEXT_MAIN));
        return tb;
    }

    // ── Input helpers (reused from Signup style) ──────────────────────────────
    static JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont());
                    g2.drawString(placeholder, 8, getHeight()/2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(f);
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

    static void styleInput(JTextField f) {
        f.setFont(F_PLAIN);
        f.setForeground(TEXT_MAIN);
        f.setBackground(CARD_BG);
        f.setCaretColor(BLUE);
        f.setPreferredSize(new Dimension(0, 36));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BLUE, 1, true),
                        new EmptyBorder(4, 8, 4, 8)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        new EmptyBorder(4, 8, 4, 8)));
            }
        });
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

    static JButton blueButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? BLUE_DARK : BLUE);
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
        btn.setForeground(BLUE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 0, 6, 0));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // ── Rounded panel ─────────────────────────────────────────────────────────
    static class RoundedPanel extends JPanel {
        private final int r;
        private final Color bg;
        RoundedPanel(int r, Color bg) {
            this.r = r; this.bg = bg;
            setOpaque(false);
        }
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