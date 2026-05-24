package AirplaneTicketing.adminapp;

import AirplaneTicketing.Database;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static AirplaneTicketing.adminapp.AdminUI.*;

public class FlightsPage {
    private static final DateTimeFormatter DB_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JFrame frame;
    private final Runnable refreshAll;

    public FlightsPage(JFrame frame, Runnable refreshAll) {
        this.frame = frame;
        this.refreshAll = refreshAll;
    }

    public JPanel build() {
        JPanel page = page("Tab 1 - Flights", "Add flights, delete flights, and review seat availability");
        JPanel inner = body(page);
        JPanel msg = banner();
        inner.add(msg);
        inner.add(Box.createVerticalStrut(12));

        JTextField flightNo = styledField("AIR-100");
        JTextField origin = styledField("Manila");
        JTextField destination = styledField("Cebu");
        JTextField departure = styledField("2026-06-30 08:00:00");
        JTextField seats = styledField("50");
        JTextField price = styledField("1500.00");

        JPanel form = new JPanel(new GridLayout(2, 3, 14, 12));
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(labeledComp("Flight No", flightNo));
        form.add(labeledComp("Origin", origin));
        form.add(labeledComp("Destination", destination));
        form.add(labeledComp("Departure", departure));
        form.add(labeledComp("Seats", seats));
        form.add(labeledComp("Price", price));
        inner.add(form);
        inner.add(Box.createVerticalStrut(14));

        JButton addBtn = accentButton("Add Flight");
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        addRow.setOpaque(false);
        addRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        addRow.add(addBtn);
        inner.add(addRow);
        inner.add(Box.createVerticalStrut(24));

        String[] cols = {"ID", "Flight No", "Origin", "Destination", "Departure", "Seats", "Price", "Status"};
        DefaultTableModel model = new DefaultTableModel(flightRows(), cols) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = table(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 300));
        JPanel tableWrap = new RoundedPanel(10, CARD_BG);
        tableWrap.setLayout(new BorderLayout());
        tableWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableWrap.add(scroll, BorderLayout.CENTER);
        inner.add(pageTitle("Database Flights"));
        inner.add(Box.createVerticalStrut(12));
        inner.add(tableWrap);
        inner.add(Box.createVerticalStrut(14));

        JButton deleteBtn = dangerButton("Delete Selected Flight");
        JPanel deleteRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        deleteRow.setOpaque(false);
        deleteRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteRow.add(deleteBtn);
        inner.add(deleteRow);

        addBtn.addActionListener(e -> {
            String error = validateFlight(flightNo, origin, destination, departure, seats, price);
            if (error != null) {
                showBanner(msg, false, error);
                return;
            }

            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            boolean saved = Database.addFlight(
                    flightNo.getText().trim(),
                    origin.getText().trim(),
                    destination.getText().trim(),
                    departure.getText().trim(),
                    Integer.parseInt(seats.getText().trim()),
                    Double.parseDouble(price.getText().trim()));
            frame.setCursor(Cursor.getDefaultCursor());

            if (saved) {
                clear(flightNo, origin, destination, departure, seats, price);
                model.setDataVector(flightRows(), cols);
                showBanner(msg, true, "Flight saved to database.");
                refreshAll.run();
            } else {
                showBanner(msg, false, "Could not save flight. Check duplicate data or database connection.");
            }
        });

        deleteBtn.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
                showBanner(msg, false, "Please select a flight to delete.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selected);
            int flightId = (Integer) model.getValueAt(modelRow, 0);
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Delete flight #" + flightId + "? Existing bookings may prevent deletion.",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            boolean deleted = Database.deleteFlight(flightId);
            if (deleted) {
                model.setDataVector(flightRows(), cols);
                showBanner(msg, true, "Flight deleted from database.");
                refreshAll.run();
            } else {
                showBanner(msg, false, "Could not delete flight. It may already have bookings.");
            }
        });

        return scrollWrap(page);
    }

    private Object[][] flightRows() {
        List<Database.Flight> flights = Database.getAllFlights();
        Object[][] rows = new Object[flights.size()][8];
        for (int i = 0; i < flights.size(); i++) {
            Database.Flight f = flights.get(i);
            rows[i] = new Object[]{f.id, f.flightNo, f.origin, f.destination, f.departure,
                    f.seats, String.format("%.2f", f.price), f.seats > 0 ? "Available" : "Full"};
        }
        return rows;
    }

    private String validateFlight(JTextField flightNo, JTextField origin, JTextField destination,
                                  JTextField departure, JTextField seats, JTextField price) {
        if (flightNo.getText().trim().isEmpty()) return "Flight number is required.";
        if (origin.getText().trim().isEmpty()) return "Origin is required.";
        if (destination.getText().trim().isEmpty()) return "Destination is required.";
        try {
            LocalDateTime.parse(departure.getText().trim(), DB_DATE);
        } catch (DateTimeParseException ex) {
            return "Departure must use yyyy-MM-dd HH:mm:ss.";
        }
        try {
            if (Integer.parseInt(seats.getText().trim()) < 0) return "Seats cannot be negative.";
        } catch (NumberFormatException ex) {
            return "Seats must be a whole number.";
        }
        try {
            if (Double.parseDouble(price.getText().trim()) <= 0) return "Price must be greater than zero.";
        } catch (NumberFormatException ex) {
            return "Price must be a valid number.";
        }
        return null;
    }

    private void clear(JTextField... fields) {
        for (JTextField field : fields) field.setText("");
    }
}
