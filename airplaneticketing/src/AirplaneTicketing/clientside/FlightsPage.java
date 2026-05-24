package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import static AirplaneTicketing.clientside.UIComponents.*;

public class FlightsPage {

    private final CardLayout cardLayout;
    private final JPanel     pageContainer;

    public FlightsPage(CardLayout cardLayout, JPanel pageContainer) {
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

        inner.add(pageHeader("Browse Flights", "View all available flights"));
        inner.add(Box.createVerticalStrut(20));

        // Search filter card
        RoundedPanel filterCard = new RoundedPanel(12, CARD_BG);
        filterCard.setLayout(new GridBagLayout());
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JTextField fromF = styledField("From (e.g. Manila)");
        JTextField toF   = styledField("To (e.g. Cebu)");
        JPanel row1 = new JPanel(new GridLayout(1, 2, 12, 0));
        row1.setOpaque(false);
        row1.add(labeledComp("Origin", fromF));
        row1.add(labeledComp("Destination", toF));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(16, 20, 8, 20);
        filterCard.add(row1, gbc);

        JButton searchBtn = blueButton("Search");
        searchBtn.setPreferredSize(new Dimension(140, 36));
        gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 20, 16, 20);
        filterCard.add(searchBtn, gbc);
        inner.add(filterCard);
        inner.add(Box.createVerticalStrut(20));

        // Results table
        inner.add(pageTitle("Available Flights"));
        inner.add(Box.createVerticalStrut(12));

        String[] cols = {"ID", "Flight No", "Origin", "Destination", "Departure", "Seats Left", "Price (₱)"};
        JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.setOpaque(false);
        tableHolder.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable loadFlights = () -> {
            String orig = fromF.getText().trim();
            String dest = toF.getText().trim();
            List<Database.Flight> flights = (orig.isEmpty() && dest.isEmpty())
                    ? Database.getAllFlights()
                    : Database.searchFlights(orig, dest);
            Object[][] rows = new Object[flights.size()][7];
            for (int i = 0; i < flights.size(); i++) {
                Database.Flight f = flights.get(i);
                rows[i] = new Object[]{f.id, f.flightNo, f.origin, f.destination,
                                       f.departure, f.seats, String.format("%.2f", f.price)};
            }
            tableHolder.removeAll();
            tableHolder.add(styledTableCard(cols, rows), BorderLayout.CENTER);
            tableHolder.revalidate();
            tableHolder.repaint();
        };
        loadFlights.run();
        searchBtn.addActionListener(e -> loadFlights.run());

        inner.add(tableHolder);
        inner.add(Box.createVerticalStrut(16));

        JButton bookBtn = blueButton("Go to Book Ticket →");
        bookBtn.addActionListener(e -> cardLayout.show(pageContainer, "book"));
        inner.add(bookBtn);

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }
}