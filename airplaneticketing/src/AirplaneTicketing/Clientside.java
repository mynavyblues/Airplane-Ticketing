package AirplaneTicketing;

import AirplaneTicketing.clientside.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import static AirplaneTicketing.clientside.UIComponents.*;

/**
 * Main client window — frame setup, nav bar, status bar, and page wiring.
 * All page content lives in AirplaneTicketing.clientside.*
 */
public class Clientside {

    Database.User currentUser;
    JFrame        frame;
    CardLayout    cardLayout;
    JPanel        pageContainer;

    // Held so refreshBookingsPage() can swap it out
    JPanel bookingsPanel;

    public Clientside(Database.User user) {
        this.currentUser = user;

        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        frame = new JFrame("SkyWay Airlines");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(980, 700);
        frame.setMinimumSize(new Dimension(860, 620));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildNavBar(), BorderLayout.NORTH);

        cardLayout    = new CardLayout();
        pageContainer = new JPanel(cardLayout);
        pageContainer.setBackground(BG);

        // Wire pages — pass cardLayout + pageContainer so pages can navigate,
        // and frame so pages can show wait cursor / dialogs.
        pageContainer.add(new DashboardPage(user, cardLayout, pageContainer).build(), "dashboard");
        pageContainer.add(new FlightsPage(cardLayout, pageContainer).build(),         "flights");
        pageContainer.add(new BookPage(user, frame, this::refreshBookingsPage).build(),"book");

        bookingsPanel = new BookingsPage(user, frame, this::refreshBookingsPage).build();
        pageContainer.add(bookingsPanel, "bookings");

        pageContainer.add(new ProfilePage(user, frame).build(), "profile");

        root.add(pageContainer, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        frame.add(root);
        frame.setLocationRelativeTo(null);
    }

    public void setVisible(boolean v) { frame.setVisible(v); }

    // ── Nav bar ───────────────────────────────────────────────────────────────
    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(NAV_BG);
        nav.setPreferredSize(new Dimension(0, 58));
        nav.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("SkyWay Airlines");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        nav.add(logo, BorderLayout.WEST);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setBorder(new EmptyBorder(12, 0, 0, 0));
        links.setBackground(NAV_BG);
        String[] labels = {"Dashboard", "Flights", "Book Ticket", "My Bookings", "Profile"};
        String[] keys   = {"dashboard", "flights", "book",        "bookings",    "profile"};
        for (int i = 0; i < labels.length; i++) links.add(navButton(labels[i], keys[i]));
        nav.add(links, BorderLayout.CENTER);

        String displayName = (currentUser != null && currentUser.fullName != null && !currentUser.fullName.isBlank())
                ? currentUser.fullName : (currentUser != null ? currentUser.username : "Guest");
        JLabel userChip = new JLabel("  " + displayName + "  ");
        userChip.setFont(F_SMALL);
        userChip.setForeground(new Color(255, 255, 255, 200));
        userChip.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true));
        nav.add(userChip, BorderLayout.EAST);
        return nav;
    }

    private JButton navButton(String label, String key) {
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
        btn.setFont(F_SMALL); btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 14, 6, 14));
        btn.addActionListener(e -> cardLayout.show(pageContainer, key));
        return btn;
    }

    // ── Status bar ────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(235, 238, 245));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
                new EmptyBorder(4, 16, 4, 16)));
        bar.setPreferredSize(new Dimension(0, 28));
        String displayName = currentUser != null ? currentUser.username : "Guest";
        JLabel info = new JLabel("Logged in as: " + displayName + "   |   SkyWay Airlines v1.0");
        info.setFont(F_SMALL); info.setForeground(TEXT_MUTED);
        bar.add(info, BorderLayout.WEST);
        JLabel date = new JLabel(new java.text.SimpleDateFormat("MMM d, yyyy").format(new java.util.Date()));
        date.setFont(F_SMALL); date.setForeground(TEXT_MUTED);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    // ── Refresh bookings page (called by BookPage and BookingsPage) ────────────
    void refreshBookingsPage() {
        bookingsPanel = new BookingsPage(currentUser, frame, this::refreshBookingsPage).build();
        // CardLayout identifies panels by name; remove old and re-add at same slot
        pageContainer.remove(3);
        pageContainer.add(bookingsPanel, "bookings", 3);
        pageContainer.revalidate();
        cardLayout.show(pageContainer, "bookings");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Clientside(null).setVisible(true));
    }
}