package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.*;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.border.EmptyBorder;
import static AirplaneTicketing.clientside.UIComponents.*;

/**
 * 4-step booking wizard:
 *   Step 1 — Select flight
 *   Step 2 — Passenger details
 *   Step 3 — Pay via QR (select method → generate QR → scan → pay externally)
 *   Step 4 — Enter reference number → submit
 *
 * Requires ZXing core JAR on the classpath:
 *   https://repo1.maven.org/maven2/com/google/zxing/core/3.5.2/core-3.5.2.jar
 *   Place it in your project's lib/ folder and add to build path.
 */
public class BookPage {

    private final Database.User currentUser;
    private final JFrame        frame;
    private final Runnable      onBookingConfirmed;

    // GCash / Maya merchant details — edit these to match your actual account
    private static final String MERCHANT_NAME   = "SkyWay Airlines";
    private static final String MERCHANT_NUMBER = "09171234567"; // replace with real GCash/Maya number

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

        inner.add(pageHeader("Book a Ticket", "Select a flight, fill in details, pay, then submit your reference"));
        inner.add(Box.createVerticalStrut(20));

        JLabel stepLabel = new JLabel("Step 1 of 4 — Select Flight");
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

        // ── STEP 3: QR Payment ────────────────────────────────────────────────
        JPanel step3 = new JPanel();
        step3.setOpaque(false);
        step3.setLayout(new BoxLayout(step3, BoxLayout.Y_AXIS));
        step3.setVisible(false);

        // Payment method selector
        String[] methods = {"GCash", "PayMaya", "Bank Transfer", "Credit Card", "Debit Card"};
        JComboBox<String> methodCombo = styledCombo(methods);
        methodCombo.setMaximumSize(new Dimension(300, 38));
        methodCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        step3.add(labeledComp("Payment Method", methodCombo));
        step3.add(Box.createVerticalStrut(14));

        // QR card — contains amount summary + generate button + instructions
        RoundedPanel qrCard = new RoundedPanel(10, CARD_BG);
        qrCard.setLayout(new BoxLayout(qrCard, BoxLayout.Y_AXIS));
        qrCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        qrCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        qrCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel qrAmountLabel = new JLabel("Amount to pay: —");
        qrAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        qrAmountLabel.setForeground(BLUE);
        qrAmountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel qrMerchant = new JLabel("Send to: " + MERCHANT_NAME + " (" + MERCHANT_NUMBER + ")");
        qrMerchant.setFont(F_SMALL); qrMerchant.setForeground(TEXT_MUTED);
        qrMerchant.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel qrInstructions = new JLabel(
                "<html>1. Click <b>Show Payment QR</b> below.<br>"
                + "2. Scan the QR code with your GCash / Maya app.<br>"
                + "3. Send the exact amount shown above.<br>"
                + "4. Copy the <b>reference number</b> from your receipt.<br>"
                + "5. Close the QR and enter the reference in Step 4.</html>");
        qrInstructions.setFont(F_SMALL); qrInstructions.setForeground(TEXT_MUTED);
        qrInstructions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton showQrBtn = blueButton("Show Payment QR");
        showQrBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        qrCard.add(qrAmountLabel);
        qrCard.add(Box.createVerticalStrut(4));
        qrCard.add(qrMerchant);
        qrCard.add(Box.createVerticalStrut(12));
        qrCard.add(qrInstructions);
        qrCard.add(Box.createVerticalStrut(14));
        qrCard.add(showQrBtn);
        step3.add(qrCard);
        inner.add(step3);

        // ── STEP 4: Reference number entry ────────────────────────────────────
        JPanel step4 = new JPanel();
        step4.setOpaque(false);
        step4.setLayout(new BoxLayout(step4, BoxLayout.Y_AXIS));
        step4.setVisible(false);

        JTextField refField = styledField("Paste your GCash / Maya / bank reference number here");
        refField.setAlignmentX(Component.LEFT_ALIGNMENT);
        refField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel refNote = new JLabel(
                "<html>Enter the <b>reference number</b> exactly as shown in your payment receipt or transaction confirmation.<br>"
                + "The admin will verify this before your booking is confirmed.</html>");
        refNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        refNote.setForeground(TEXT_MUTED);
        refNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Booking summary shown on step 4
        RoundedPanel summaryCard = new RoundedPanel(10, CARD_BG);
        summaryCard.setLayout(new GridLayout(5, 2, 8, 8));
        summaryCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        summaryCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        JLabel sumFlight    = summaryRow("—"); JLabel sumRoute     = summaryRow("—");
        JLabel sumPassenger = summaryRow("—"); JLabel sumSeat      = summaryRow("—");
        JLabel sumMethod    = summaryRow("—");
        summaryCard.add(new JLabel("Flight"));       summaryCard.add(sumFlight);
        summaryCard.add(new JLabel("Route"));        summaryCard.add(sumRoute);
        summaryCard.add(new JLabel("Passenger"));    summaryCard.add(sumPassenger);
        summaryCard.add(new JLabel("Seat / Total")); summaryCard.add(sumSeat);
        summaryCard.add(new JLabel("Pay Method"));   summaryCard.add(sumMethod);

        step4.add(summaryCard);
        step4.add(Box.createVerticalStrut(14));
        step4.add(labeledComp("Payment Reference Number", refField));
        step4.add(Box.createVerticalStrut(4));
        step4.add(refNote);
        inner.add(Box.createVerticalStrut(16));
        inner.add(step4);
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
        // Holds the flight selected in step 1 so step 3 can read the price
        Database.Flight[] chosenFlight = {null};

        Consumer<String> showErr = msg -> showBanner(banner, bannerTxt, false, msg);
        Consumer<String> showOk  = msg -> showBanner(banner, bannerTxt, true,  msg);

        // Update flight info card on selection
        flightCombo.addActionListener(e -> {
            int idx = flightCombo.getSelectedIndex() - 1;
            if (idx < 0) { flightInfoCard.setVisible(false); chosenFlight[0] = null; return; }
            Database.Flight f = allFlights.get(idx);
            chosenFlight[0] = f;
            infoFlight.setText(f.flightNo); infoRoute.setText(f.origin + " → " + f.destination);
            infoDep.setText(f.departure);   infoSeats.setText(f.seats + " seats");
            infoPrice.setText("₱" + String.format("%.2f", f.price));
            flightInfoCard.setVisible(true); banner.setVisible(false);
        });

        // Show QR dialog
        showQrBtn.addActionListener(e -> {
            if (chosenFlight[0] == null) return;
            String method = (String) methodCombo.getSelectedItem();
            showQrDialog(chosenFlight[0], nameField.getText().trim(),
                    seatField.getText().trim().toUpperCase(), method, refField);
        });

        // NEXT button
        nextBtn.addActionListener(e -> {
            banner.setVisible(false);

            if (stepState[0] == 1) {
                int idx = flightCombo.getSelectedIndex() - 1;
                if (idx < 0) { showErr.accept("Please select a flight."); return; }
                if (allFlights.get(idx).seats <= 0) { showErr.accept("This flight is fully booked."); return; }
                stepLabel.setText("Step 2 of 4 — Passenger Details");
                step1.setVisible(false); step2.setVisible(true);
                backBtn.setVisible(true); stepState[0] = 2;

            } else if (stepState[0] == 2) {
                String pName = nameField.getText().trim();
                String seat  = seatField.getText().trim().toUpperCase();
                if (pName.isEmpty())                  { showErr.accept("Passenger name is required."); return; }
                if (pName.length() < 3)               { showErr.accept("Please enter a valid full name."); return; }
                if (seat.isEmpty())                   { showErr.accept("Seat number is required."); return; }
                if (!seat.matches("[1-9][0-9]?[0-9]?[A-F]")) { showErr.accept("Invalid seat format. Use row + letter, e.g. 12A."); return; }
                // Validate row number is within realistic range (1–60)
                int rowNum = Integer.parseInt(seat.replaceAll("[A-F]$", ""));
                if (rowNum < 1 || rowNum > 60) { showErr.accept("Row must be between 1 and 60."); return; }
                Database.Flight f = allFlights.get(flightCombo.getSelectedIndex() - 1);
                if (Database.isSeatTaken(f.id, seat)) { showErr.accept("Seat " + seat + " is already taken. Try another."); return; }
                seatField.setText(seat);
                // Pre-fill amount label for step 3
                qrAmountLabel.setText("Amount to pay: ₱" + String.format("%.2f", f.price));
                stepLabel.setText("Step 3 of 4 — Scan QR & Pay");
                step2.setVisible(false); step3.setVisible(true);
                cancelBtn.setVisible(true); stepState[0] = 3;

            } else if (stepState[0] == 3) {
                // Advance to reference entry step; populate summary
                Database.Flight f  = allFlights.get(flightCombo.getSelectedIndex() - 1);
                String pName       = nameField.getText().trim();
                String seat        = seatField.getText().trim().toUpperCase();
                String method      = (String) methodCombo.getSelectedItem();
                sumFlight.setText(f.flightNo);
                sumRoute.setText(f.origin + " → " + f.destination);
                sumPassenger.setText(pName);
                sumSeat.setText(seat + "   |   ₱" + String.format("%.2f", f.price));
                sumMethod.setText(method);
                stepLabel.setText("Step 4 of 4 — Enter Reference Number");
                step3.setVisible(false); step4.setVisible(true);
                nextBtn.setText("Submit Booking →"); stepState[0] = 4;

            } else if (stepState[0] == 4) {
                String refNo  = refField.getText().trim();
                if (refNo.isEmpty()) {
                    showErr.accept("Reference number is required. Check your payment receipt."); return; }
                Database.Flight f  = allFlights.get(flightCombo.getSelectedIndex() - 1);
                String pName       = nameField.getText().trim();
                String seat        = seatField.getText().trim().toUpperCase();
                String method      = (String) methodCombo.getSelectedItem();
                int userId         = currentUser != null ? currentUser.id : 1;

                nextBtn.setEnabled(false);
                frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                SwingWorker<Integer, Void> w = new SwingWorker<>() {
                    @Override protected Integer doInBackground() {
                        return Database.bookFlight(f.id, userId, pName, seat, method, refNo);
                    }
                    @Override protected void done() {
                        frame.setCursor(Cursor.getDefaultCursor());
                        nextBtn.setEnabled(true);
                        try {
                            int bookingId = get();
                            if (bookingId > 0) {
                                showOk.accept("Booking #" + bookingId + " submitted! "
                                        + "Pending admin payment verification for ref: " + refNo);
                                resetForm(stepState, stepLabel, step2, step3, step4, step1,
                                        backBtn, cancelBtn, nextBtn, flightCombo,
                                        nameField, seatField, refField, flightInfoCard);
                                onBookingConfirmed.run();
                            } else {
                                showErr.accept("Submission failed. No seats left or a database error occurred.");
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
                stepLabel.setText("Step 1 of 4 — Select Flight");
                backBtn.setVisible(false); nextBtn.setText("Next →"); stepState[0] = 1;
            } else if (stepState[0] == 3) {
                step3.setVisible(false); step2.setVisible(true);
                stepLabel.setText("Step 2 of 4 — Passenger Details");
                nextBtn.setText("Next →"); stepState[0] = 2;
            } else if (stepState[0] == 4) {
                step4.setVisible(false); step3.setVisible(true);
                stepLabel.setText("Step 3 of 4 — Scan QR & Pay");
                nextBtn.setText("Next →"); stepState[0] = 3;
            }
        });

        cancelBtn.addActionListener(e -> {
            banner.setVisible(false);
            resetForm(stepState, stepLabel, step2, step3, step4, step1,
                    backBtn, cancelBtn, nextBtn, flightCombo,
                    nameField, seatField, refField, flightInfoCard);
        });

        page.add(inner, BorderLayout.NORTH);
        return scrollWrap(page);
    }

    // ── QR dialog ─────────────────────────────────────────────────────────────
    private void showQrDialog(Database.Flight flight, String passenger,
                              String seat, String paymentMethod, JTextField refField) {
        // Generate a unique reference number for this payment session
        String refNo = "SKY-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 12);

        // QR content includes the reference number so it's captured in the scan
        String qrContent = String.format(
                "SkyWay Airlines Payment\n" +
                "Ref No.  : %s\n" +
                "Merchant : %s\n" +
                "Number   : %s\n" +
                "Amount   : PHP %.2f\n" +
                "Flight   : %s (%s to %s)\n" +
                "Passenger: %s  Seat: %s",
                refNo, MERCHANT_NAME, MERCHANT_NUMBER,
                flight.price,
                flight.flightNo, flight.origin, flight.destination,
                passenger, seat);

        BufferedImage qrImage = generateQr(qrContent, 260);

        JDialog dialog = new JDialog(frame, "Scan to Pay — ₱" + String.format("%.2f", flight.price), true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);

        // Header
        JPanel top = new JPanel();
        top.setBackground(BLUE);
        top.setBorder(new EmptyBorder(14, 20, 14, 20));
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Scan with " + paymentMethod);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel(MERCHANT_NAME + "  ·  " + MERCHANT_NUMBER);
        subtitle.setFont(F_SMALL); subtitle.setForeground(new Color(255, 255, 255, 200));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(title); top.add(Box.createVerticalStrut(4)); top.add(subtitle);
        dialog.add(top, BorderLayout.NORTH);

        // Center
        JPanel center = new JPanel();
        center.setBackground(Color.WHITE);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(18, 28, 10, 28));

        // QR code
        if (qrImage != null) {
            JLabel qrLabel = new JLabel(new ImageIcon(qrImage));
            qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            center.add(qrLabel);
        } else {
            JLabel err = new JLabel("QR generation failed — check ZXing JAR is on classpath.");
            err.setFont(F_SMALL); err.setForeground(ERROR_FG);
            err.setAlignmentX(Component.CENTER_ALIGNMENT);
            center.add(err);
        }

        center.add(Box.createVerticalStrut(12));

        // Amount
        JLabel amountBig = new JLabel("₱" + String.format("%.2f", flight.price));
        amountBig.setFont(new Font("Segoe UI", Font.BOLD, 28));
        amountBig.setForeground(BLUE); amountBig.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(amountBig);

        center.add(Box.createVerticalStrut(4));
        JLabel flightInfo = new JLabel(flight.flightNo + "  ·  " + flight.origin + " → " + flight.destination);
        flightInfo.setFont(F_SMALL); flightInfo.setForeground(TEXT_MUTED);
        flightInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(flightInfo);

        center.add(Box.createVerticalStrut(14));

        // Reference number box — the most important thing to show
        JPanel refBox = new JPanel();
        refBox.setBackground(BLUE_LIGHT);
        refBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        refBox.setLayout(new BoxLayout(refBox, BoxLayout.Y_AXIS));
        refBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        refBox.setMaximumSize(new Dimension(340, 70));

        JLabel refTitle = new JLabel("Your Payment Reference Number");
        refTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        refTitle.setForeground(BLUE); refTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel refLabel = new JLabel(refNo);
        refLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        refLabel.setForeground(TEXT_MAIN); refLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel refHint = new JLabel("This is already filled in for you in Step 4.");
        refHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        refHint.setForeground(TEXT_MUTED); refHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        refBox.add(refTitle); refBox.add(Box.createVerticalStrut(4));
        refBox.add(refLabel); refBox.add(Box.createVerticalStrut(2));
        refBox.add(refHint);
        center.add(refBox);

        center.add(Box.createVerticalStrut(12));

        // Instructions
        String[] steps = {
            "1. Open your " + paymentMethod + " app and tap \"Send\" or \"Scan QR\"",
            "2. Scan the QR code above — amount and details are pre-filled",
            "3. Confirm the payment of ₱" + String.format("%.2f", flight.price),
            "4. Click \"Done\" below — your reference number is already saved"
        };
        for (String s : steps) {
            JLabel l = new JLabel(s);
            l.setFont(F_SMALL); l.setForeground(TEXT_MUTED);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            center.add(l); center.add(Box.createVerticalStrut(2));
        }
        center.add(Box.createVerticalStrut(8));
        dialog.add(center, BorderLayout.CENTER);

        // Bottom — done button auto-fills refField and closes
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(new EmptyBorder(0, 0, 16, 0));
        JButton doneBtn = blueButton("I've Paid — Done");
        doneBtn.addActionListener(e -> {
            refField.setText(refNo); // auto-fill Step 4 reference field
            dialog.dispose();
        });
        bottom.add(doneBtn);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    // ── ZXing QR generation ───────────────────────────────────────────────────
    private BufferedImage generateQr(String content, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < size; x++)
                for (int y = 0; y < size; y++)
                    img.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            return img;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ── Form reset ────────────────────────────────────────────────────────────
    private void resetForm(int[] stepState, JLabel stepLabel,
                           JPanel step2, JPanel step3, JPanel step4, JPanel step1,
                           JButton backBtn, JButton cancelBtn, JButton nextBtn,
                           JComboBox<String> flightCombo,
                           JTextField nameField, JTextField seatField,
                           JTextField refField, JPanel flightInfoCard) {
        stepState[0] = 1;
        stepLabel.setText("Step 1 of 4 — Select Flight");
        step2.setVisible(false); step3.setVisible(false);
        step4.setVisible(false); step1.setVisible(true);
        backBtn.setVisible(false); cancelBtn.setVisible(false);
        nextBtn.setText("Next →");
        flightCombo.setSelectedIndex(0);
        nameField.setText(""); seatField.setText(""); refField.setText("");
        flightInfoCard.setVisible(false);
    }
}