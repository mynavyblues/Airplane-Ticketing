package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import static AirplaneTicketing.clientside.UIComponents.*;

public class DashboardPage {

    private final Database.User currentUser;
    private final CardLayout    cardLayout;
    private final JPanel        pageContainer;

    public DashboardPage(Database.User user, CardLayout cardLayout, JPanel pageContainer) {
        this.currentUser   = user;
        this.cardLayout    = cardLayout;
        this.pageContainer = pageContainer;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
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
        String name = (currentUser != null && currentUser.fullName != null && !currentUser.fullName.isBlank())
                ? currentUser.fullName : (currentUser != null ? currentUser.username : "Guest");
        JLabel heroTitle = new JLabel("Welcome back, " + name + "!");
        heroTitle.setFont(F_HERO); heroTitle.setForeground(Color.WHITE);
        JLabel heroSub = new JLabel("Ready for your next journey?");
        heroSub.setFont(F_PLAIN); heroSub.setForeground(new Color(255, 255, 255, 190));
        heroText.add(heroTitle); heroText.add(Box.createVerticalStrut(6)); heroText.add(heroSub);
        hero.add(heroText, BorderLayout.WEST);

        JButton heroBtn = blueButton("Browse Flights →");
        heroBtn.addActionListener(e -> cardLayout.show(pageContainer, "flights"));
        JPanel heroBtnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        heroBtnP.setOpaque(false); heroBtnP.add(heroBtn);
        hero.add(heroBtnP, BorderLayout.EAST);
        inner.add(hero);
        inner.add(Box.createVerticalStrut(24));

        // Stats from DB
        inner.add(pageTitle("Overview"));
        inner.add(Box.createVerticalStrut(12));
        List<Database.Booking> allB = currentUser != null
                ? Database.getBookingsForUser(currentUser.id) : List.of();
        long confirmed = allB.stream().filter(b -> "confirmed".equals(b.status)).count();
        JPanel stats = new JPanel(new GridLayout(1, 2, 16, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(statCard("My Bookings",      String.valueOf(allB.size()), "🎫"));
        stats.add(statCard("Upcoming Flights",  String.valueOf(confirmed),   "📅"));
        inner.add(stats);
        inner.add(Box.createVerticalStrut(24));

        // Recent bookings table
        inner.add(pageTitle("Recent Bookings"));
        inner.add(Box.createVerticalStrut(12));
        String[] cols = {"#", "Flight", "Route", "Date", "Seat", "Status"};
        List<Database.Booking> recent = allB.size() > 5 ? allB.subList(0, 5) : allB;
        Object[][] rows = new Object[recent.size()][6];
        for (int i = 0; i < recent.size(); i++) {
            Database.Booking b = recent.get(i);
            rows[i] = new Object[]{b.id, b.flightNo, b.route(), b.departureDate(), b.seatNo, b.status};
        }
        inner.add(styledTableCard(cols, rows));
        inner.add(Box.createVerticalStrut(12));

        JButton viewAll = ghostButton("View all bookings →");
        viewAll.addActionListener(e -> cardLayout.show(pageContainer, "bookings"));
        inner.add(viewAll);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }
}