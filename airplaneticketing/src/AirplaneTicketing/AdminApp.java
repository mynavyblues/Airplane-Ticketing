package AirplaneTicketing;

import AirplaneTicketing.adminapp.AllBookingsPage;
import AirplaneTicketing.adminapp.BookTicketPage;
import AirplaneTicketing.adminapp.DashboardPage;
import AirplaneTicketing.adminapp.FlightsPage;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static AirplaneTicketing.adminapp.AdminUI.*;

public class AdminApp {

    private final Database.User adminUser;
    private final JFrame frame;
    private final CardLayout cardLayout;
    private final JPanel pageContainer;

    public AdminApp(Database.User user) {
        this.adminUser = user;

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        frame = new JFrame("SkyWay Admin Portal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1050, 720);
        frame.setMinimumSize(new Dimension(900, 620));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildNavBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pageContainer = new JPanel(cardLayout);
        pageContainer.setBackground(BG);
        refreshPages();

        root.add(pageContainer, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        frame.add(root);
        frame.setLocationRelativeTo(null);
    }

    public void setVisible(boolean visible) {
        frame.setVisible(visible);
    }

    private void refreshPages() {
        pageContainer.removeAll();
        pageContainer.add(new DashboardPage(cardLayout, pageContainer).build(), "dashboard");
        pageContainer.add(new FlightsPage(frame, this::refreshPages).build(), "flights");
        pageContainer.add(new BookTicketPage(frame, this::refreshPages).build(), "bookticket");
        pageContainer.add(new AllBookingsPage(frame, this::refreshPages).build(), "allbookings");
        pageContainer.revalidate();
        pageContainer.repaint();
    }

    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(ADM_NAV);
        nav.setPreferredSize(new Dimension(0, 58));
        nav.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("SkyWay Admin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        nav.add(logo, BorderLayout.WEST);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setBackground(ADM_NAV);
        links.add(navButton("Dashboard", "dashboard"));
        links.add(navButton("Tab 1 - Flights", "flights"));
        links.add(navButton("Tab 2 - Book Ticket", "bookticket"));
        links.add(navButton("Tab 3 - All Bookings", "allbookings"));
        nav.add(links, BorderLayout.CENTER);

        String name = adminUser != null && adminUser.username != null ? adminUser.username : "Admin";

        JPanel eastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        eastPanel.setBackground(ADM_NAV);

        JLabel userChip = new JLabel("  " + name + "  ");
        userChip.setFont(F_SMALL);
        userChip.setForeground(new Color(255, 255, 255, 210));
        userChip.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true));

        JButton logoutBtn = new JButton("Logout") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()
                        ? new Color(180, 30, 30) : new Color(220, 50, 50));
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
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to log out?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
            frame.dispose();
            SwingUtilities.invokeLater(() -> new Login().setVisible(true));
        });

        eastPanel.add(userChip);
        eastPanel.add(logoutBtn);
        nav.add(eastPanel, BorderLayout.EAST);

        return nav;
    }

    private JButton navButton(String label, String key) {
        JButton btn = new JButton(label);
        btn.setFont(F_SMALL);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 12, 6, 12));
        btn.addActionListener(e -> cardLayout.show(pageContainer, key));
        return btn;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(235, 238, 245));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
                new EmptyBorder(4, 16, 4, 16)));
        bar.setPreferredSize(new Dimension(0, 28));
        JLabel info = new JLabel("Admin Portal | Database-backed flights and bookings");
        info.setFont(F_SMALL);
        info.setForeground(TEXT_MUTED);
        bar.add(info, BorderLayout.WEST);
        JLabel date = new JLabel(new java.text.SimpleDateFormat("MMM d, yyyy").format(new java.util.Date()));
        date.setFont(F_SMALL);
        date.setForeground(TEXT_MUTED);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminApp(null).setVisible(true));
    }
}