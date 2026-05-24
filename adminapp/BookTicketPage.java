package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import static AirplaneTicketing.adminapp.AdminUI.*;

public class BookTicketPage {
    private final JFrame frame;
    private final Runnable refreshAll;

    public BookTicketPage(JFrame frame, Runnable refreshAll) {
        this.frame = frame;
        this.refreshAll = refreshAll;
    }

    public JPanel build() {
        JPanel page = page("Tab 2 - Book Ticket", "Book a flight on behalf of a client");
        JPanel inner = body(page);
        JPanel msg = banner();
        inner.add(msg);
        inner.add(Box.createVerticalStrut(12));

        List<Database.User> clients = Database.getClientUsers();
        List<Database.Flight> flights = Database.getAllFlights();

        JComboBox<String> clientBox = styledCombo(clientOptions(clients));
        JComboBox<String> flightBox = styledCombo(flightOptions(flights));
        JTextField passenger = styledField("Passenger full name");
        JTextField seat = styledField("12A");
        JComboBox<String> payment = styledCombo(new String[]{"Cash", "Credit Card", "Debit Card", "GCash", "Bank Transfer"});

        JPanel form = new JPanel(new GridLayout(3, 2, 14, 12));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(labeledComp("Client Account", clientBox));
        form.add(labeledComp("Flight", flightBox));
        form.add(labeledComp("Passenger Name", passenger));
        form.add(labeledComp("Seat Number", seat));
        form.add(labeledComp("Payment Method", payment));
        inner.add(form);
        inner.add(Box.createVerticalStrut(16));

        JButton bookBtn = accentButton("Confirm Booking");
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(bookBtn);
        inner.add(buttonRow);

        bookBtn.addActionListener(e -> {
            String error = validate(clients, flights, clientBox, flightBox, passenger, seat);
            if (error != null) {
                showBanner(msg, false, error);
                return;
            }

            Database.User user = clients.get(clientBox.getSelectedIndex());
            Database.Flight flight = flights.get(flightBox.getSelectedIndex());
            String seatNo = seat.getText().trim().toUpperCase();
            if (Database.isSeatTaken(flight.id, seatNo)) {
                showBanner(msg, false, "Seat " + seatNo + " is already taken. Try another seat.");
                return;
            }

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            int bookingId = Database.bookFlight(
                    flight.id,
                    user.id,
                    passenger.getText().trim(),
                    seatNo,
                    String.valueOf(payment.getSelectedItem()));
            frame.setCursor(Cursor.getDefaultCursor());

            if (bookingId > 0) {
                passenger.setText("");
                seat.setText("");
                showBanner(msg, true, "Booking #" + bookingId + " saved to database.");
                refreshAll.run();
            } else {
                showBanner(msg, false, "Booking failed. Check seat availability and database connection.");
            }
        });

        return scrollWrap(page);
    }

    private String[] clientOptions(List<Database.User> clients) {
        if (clients.isEmpty()) return new String[]{"No client accounts found"};
        String[] options = new String[clients.size()];
        for (int i = 0; i < clients.size(); i++) {
            Database.User u = clients.get(i);
            String name = u.fullName != null && !u.fullName.isBlank() ? u.fullName : u.username;
            options[i] = u.id + " - " + name + " (" + u.username + ")";
        }
        return options;
    }

    private String[] flightOptions(List<Database.Flight> flights) {
        if (flights.isEmpty()) return new String[]{"No flights available"};
        String[] options = new String[flights.size()];
        for (int i = 0; i < flights.size(); i++) {
            Database.Flight f = flights.get(i);
            options[i] = f.id + " - " + f.flightNo + " | " + f.origin + " to " + f.destination
                    + " | " + f.departure + " | " + f.seats + " seats";
        }
        return options;
    }

    private String validate(List<Database.User> clients, List<Database.Flight> flights,
                            JComboBox<String> clientBox, JComboBox<String> flightBox,
                            JTextField passenger, JTextField seat) {
        if (clients.isEmpty()) return "Create a client account before booking on behalf of a client.";
        if (flights.isEmpty()) return "Add at least one flight before booking.";
        if (clientBox.getSelectedIndex() < 0) return "Please select a client.";
        if (flightBox.getSelectedIndex() < 0) return "Please select a flight.";
        Database.Flight flight = flights.get(flightBox.getSelectedIndex());
        if (flight.seats <= 0) return "Selected flight is full.";
        if (passenger.getText().trim().length() < 3) return "Passenger name must be at least 3 characters.";
        String seatNo = seat.getText().trim().toUpperCase();
        if (!seatNo.matches("[0-9]{1,3}[A-F]")) return "Seat format must be row plus letter, for example 12A.";
        return null;
    }
}
