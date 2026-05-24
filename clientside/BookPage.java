package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.*;
import static AirplaneTicketing.clientside.UIComponents.*;

public class BookPage {

    private final Database.User currentUser;
    private final JFrame        frame;
    private final Runnable      onBookingConfirmed; // callback → refresh bookings page

    public BookPage(Database.User user, JFrame frame, Runnable onBookingConfirmed) {
        this.currentUser       = user;
        this.frame             = frame;
        this.onBookingConfirmed = onBookingConfirmed;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("Book a Ticket", "Select a flight, fill passenger details, and pay"));
        inner.add(Box.createVerticalStrut(20));

        // Step indicator
        JLabel stepLabel = new JLabel("Step 1 of 3 — Select Flight");
        stepLabel.setFont(F_LABEL); stepLabel.setForeground(BLUE);
        stepLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(stepLabel);
        inner.add(Box.createVerticalStrut(14));

        // Shared banner
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        banner.setVisible(false);
        JLabel bannerTxt = new JLabel("");
        bannerTxt.setFont(F_PLAIN);
        banner.add(bannerTxt);
        inner.add(banner);
        inner.add(Box.createVerticalStrut(8));

        // ── STEP 1: Flight selection ──────────────────────────────────────────
        JPanel step1 = new JPanel();
        step1.setOpaque(false);
        step1.setLayout(new BoxLayout(step1, BoxLayout.Y_AXIS));

        List<Database.Flight> allFlights = Database.getAllFlights();
        String[] flightOptions = new String[allFlights.size() + 1];
        flightOptions[0] = "— Select a flight —";
        for (int i = 0; i < allFlights.size(); i++) {
            Database.Flight f = allFlights.get(i);
            flightOptions[i + 1] = f.flightNo + "  |  " + f.origin + " → " + f.destination
                    + "  |  " + f.departure + "  |  " + f.seats + " seats  |  ₱" + String.format("%.2f", f.price);
        }
        JComboBox<String> flightCombo = styledCombo(flightOptions);
        flightCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        flightCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        step1.add(labeledComp("Select Flight", flightCombo));
        step1.add(Box.createVerticalStrut(16));

        RoundedPanel flightInfoCard = new RoundedPanel(10, BLUE_LIGHT);
        flightInfoCard.setLayout(new GridLayout(2, 3, 12, 8));
        flightInfoCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        flightInfoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        flightInfoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        flightInfoCard.setVisible(false);
        JLabel infoFlight = infoCell("Flight No",  "—");
        JLabel infoRoute  = infoCell("Route",      "—");
        JLabel infoDep    = infoCell("Departure",  "—");
        JLabel infoSeats  = infoCell("Seats Left", "—");
        JLabel infoPrice  = infoCell("Price",      "—");
        flightInfoCard.add(infoFlight); flightInfoCard.add(infoRoute);
        flightInfoCard.add(infoDep);    flightInfoCard.add(infoSeats);
        flightInfoCard.add(infoPrice);
        step1.add(flightInfoCard);
        inner.add(step1);

        // ── STEP 2: Passenger details ─────────────────────────────────────────
        JPanel step2 = new JPanel();
        step2.setOpaque(false);
        step2.setLayout(new BoxLayout(step2, BoxLayout.Y_AXIS));
        step2.setVisible(false);

        JTextField nameField = styledField("Full passenger name");
        JTextField seatField = styledField("e.g. 12A");
        JPanel detailsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        detailsRow.setOpaque(false); detailsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsRow.add(labeledComp("Passenger Name", nameField));
        detailsRow.add(labeledComp("Seat Number", seatField));
        step2.add(detailsRow);
        inner.add(Box.createVerticalStrut(16));
        inner.add(step2);

        // ── STEP 3: Payment ───────────────────────────────────────────────────
        JPanel step3 = new JPanel();
        step3.setOpaque(false);
        step3.setLayout(new BoxLayout(step3, BoxLayout.Y_AXIS));
        step3.setVisible(false);

        String[] methods = {"Credit Card", "Debit Card", "GCash", "PayMaya", "Bank Transfer"};
        JComboBox<String> methodCombo = styledCombo(methods);
        methodCombo.setMaximumSize(new Dimension(300, 38));
        methodCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        step3.add(labeledComp("Payment Method", methodCombo));
        step3.add(Box.createVerticalStrut(10));

        RoundedPanel summaryCard = new RoundedPanel(10, CARD_BG);
        summaryCard.setLayout(new GridLayout(4, 2, 8, 8));
        summaryCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        summaryCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        JLabel sumFlight    = summaryRow("—"); JLabel sumRoute     = summaryRow("—");
        JLabel sumPassenger = summaryRow("—"); JLabel sumSeat      = summaryRow("—");
        summaryCard.add(new JLabel("Flight"));      summaryCard.add(sumFlight);
        summaryCard.add(new JLabel("Route"));       summaryCard.add(sumRoute);
        summaryCard.add(new JLabel("Passenger"));   summaryCard.add(sumPassenger);
        summaryCard.add(new JLabel("Seat / Total")); summaryCard.add(sumSeat);
        step3.add(summaryCard);
        inner.add(step3);
        inner.add(Box.createVerticalStrut(20));

        // Nav buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton backBtn   = ghostButton("← Back");
        JButton nextBtn   = blueButton("Next →");
        JButton cancelBtn = ghostButton("Cancel");
        cancelBtn.setForeground(ERROR_FG);
        backBtn.setVisible(false); cancelBtn.setVisible(false);
        btnRow.add(backBtn); btnRow.add(nextBtn); btnRow.add(cancelBtn);
        inner.add(btnRow);

        // ── State machine ─────────────────────────────────────────────────────
        int[] stepState = {1};

        Consumer<String> showErr = msg -> showBanner(banner, bannerTxt, false, msg);
        Consumer<String> showOk  = msg -> showBanner(banner, bannerTxt, true,  msg);

        flightCombo.addActionListener(e -> {
            int idx = flightCombo.getSelectedIndex() - 1;
            if (idx < 0) { flightInfoCard.setVisible(false); return; }
            Database.Flight f = allFlights.get(idx);
            infoFlight.setText(f.flightNo); infoRoute.setText(f.origin + " → " + f.destination);
            infoDep.setText(f.departure); infoSeats.setText(f.seats + " seats");
            infoPrice.setText("₱" + String.format("%.2f", f.price));
            flightInfoCard.setVisible(true); banner.setVisible(false);
        });

        nextBtn.addActionListener(e -> {
            banner.setVisible(false);
            if (stepState[0] == 1) {
                int idx = flightCombo.getSelectedIndex() - 1;
                if (idx < 0) { showErr.accept("Please select a flight."); return; }
                if (allFlights.get(idx).seats <= 0) { showErr.accept("This flight is fully booked."); return; }
                stepLabel.setText("Step 2 of 3 — Passenger Details");
                step1.setVisible(false); step2.setVisible(true);
                backBtn.setVisible(true); stepState[0] = 2;

            } else if (stepState[0] == 2) {
                String pName = nameField.getText().trim();
                String seat  = seatField.getText().trim().toUpperCase();
                if (pName.isEmpty())       { showErr.accept("Passenger name is required."); return; }
                if (pName.length() < 3)    { showErr.accept("Please enter a valid full name."); return; }
                if (seat.isEmpty())        { showErr.accept("Seat number is required."); return; }
                if (!seat.matches("[0-9]{1,3}[A-F]")) { showErr.accept("Invalid seat format. Use row + letter, e.g. 12A."); return; }
                Database.Flight f = allFlights.get(flightCombo.getSelectedIndex() - 1);
                if (Database.isSeatTaken(f.id, seat)) { showErr.accept("Seat " + seat + " is already taken. Try another."); return; }
                seatField.setText(seat);
                sumFlight.setText(f.flightNo); sumRoute.setText(f.origin + " → " + f.destination);
                sumPassenger.setText(pName); sumSeat.setText(seat + "   |   Total: ₱" + String.format("%.2f", f.price));
                stepLabel.setText("Step 3 of 3 — Payment");
                step2.setVisible(false); step3.setVisible(true);
                nextBtn.setText("Confirm & Pay"); cancelBtn.setVisible(true); stepState[0] = 3;

            } else if (stepState[0] == 3) {
                Database.Flight f = allFlights.get(flightCombo.getSelectedIndex() - 1);
                String pName  = nameField.getText().trim();
                String seat   = seatField.getText().trim().toUpperCase();
                String method = (String) methodCombo.getSelectedItem();
                int userId    = currentUser != null ? currentUser.id : 1;
                nextBtn.setEnabled(false);
                frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                SwingWorker<Integer, Void> w = new SwingWorker<>() {
                    @Override protected Integer doInBackground() {
                        return Database.bookFlight(f.id, userId, pName, seat, method);
                    }
                    @Override protected void done() {
                        frame.setCursor(Cursor.getDefaultCursor());
                        nextBtn.setEnabled(true);
                        try {
                            int bookingId = get();
                            if (bookingId > 0) {
                                showOk.accept("Booking confirmed! ID: #" + bookingId + " — Payment via " + method + " processed.");
                                stepState[0] = 1; stepLabel.setText("Step 1 of 3 — Select Flight");
                                step2.setVisible(false); step3.setVisible(false); step1.setVisible(true);
                                backBtn.setVisible(false); cancelBtn.setVisible(false);
                                nextBtn.setText("Next →"); flightCombo.setSelectedIndex(0);
                                nameField.setText(""); seatField.setText(""); flightInfoCard.setVisible(false);
                                onBookingConfirmed.run();
                            } else {
                                showErr.accept("Payment failed or no seats left. Please try again.");
                            }
                        } catch (Exception ex) { showErr.accept("An error occurred."); ex.printStackTrace(); }
                    }
                };
                w.execute();
            }
        });

        backBtn.addActionListener(e -> {
            banner.setVisible(false);
            if (stepState[0] == 2) {
                step2.setVisible(false); step1.setVisible(true);
                stepLabel.setText("Step 1 of 3 — Select Flight");
                backBtn.setVisible(false); nextBtn.setText("Next →"); stepState[0] = 1;
            } else if (stepState[0] == 3) {
                step3.setVisible(false); step2.setVisible(true);
                stepLabel.setText("Step 2 of 3 — Passenger Details");
                cancelBtn.setVisible(false); nextBtn.setText("Next →"); stepState[0] = 2;
            }
        });

        cancelBtn.addActionListener(e -> {
            banner.setVisible(false); stepState[0] = 1;
            stepLabel.setText("Step 1 of 3 — Select Flight");
            step2.setVisible(false); step3.setVisible(false); step1.setVisible(true);
            backBtn.setVisible(false); cancelBtn.setVisible(false); nextBtn.setText("Next →");
            flightCombo.setSelectedIndex(0); nameField.setText(""); seatField.setText("");
            flightInfoCard.setVisible(false);
        });

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }
}