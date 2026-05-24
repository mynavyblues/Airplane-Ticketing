package AirplaneTicketing.clientside;

import AirplaneTicketing.Database;
import AirplaneTicketing.Login;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import static AirplaneTicketing.clientside.UIComponents.*;

public class ProfilePage {

    private final Database.User currentUser;
    private final JFrame        frame;

    public ProfilePage(Database.User user, JFrame frame) {
        this.currentUser = user;
        this.frame       = frame;
    }

    public JPanel build() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));

        inner.add(pageHeader("My Profile", "Manage your personal information"));
        inner.add(Box.createVerticalStrut(20));

        // Avatar card
        String name = (currentUser != null && currentUser.fullName != null && !currentUser.fullName.isBlank())
                ? currentUser.fullName : (currentUser != null ? currentUser.username : "Guest");
        String initials = name.length() >= 2 ? name.substring(0, 2).toUpperCase() : "?";

        RoundedPanel avatarCard = new RoundedPanel(12, CARD_BG);
        avatarCard.setLayout(new BorderLayout());
        avatarCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        avatarCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        avatarCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        avatarRow.setOpaque(false);

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE); g2.fillOval(0, 0, 56, 56);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (56 - fm.stringWidth(initials)) / 2, 36);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(56, 56); }
        };

        JPanel nameCol = new JPanel();
        nameCol.setOpaque(false);
        nameCol.setLayout(new BoxLayout(nameCol, BoxLayout.Y_AXIS));
        JLabel nameL  = new JLabel(name);
        nameL.setFont(F_H2); nameL.setForeground(TEXT_MAIN);
        String emailDisplay = (currentUser != null && currentUser.email != null) ? currentUser.email : "—";
        JLabel emailL = new JLabel(emailDisplay);
        emailL.setFont(F_SMALL); emailL.setForeground(TEXT_MUTED);
        nameCol.add(nameL); nameCol.add(Box.createVerticalStrut(3)); nameCol.add(emailL);
        avatarRow.add(avatar); avatarRow.add(nameCol);
        avatarCard.add(avatarRow, BorderLayout.WEST);
        inner.add(avatarCard);
        inner.add(Box.createVerticalStrut(20));

        // Personal details form
        inner.add(pageTitle("Personal Details"));
        inner.add(Box.createVerticalStrut(12));

        RoundedPanel formCard = new RoundedPanel(12, CARD_BG);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        JTextField fullNameF = styledField("Full name");
        JTextField emailF    = styledField("Email");
        JTextField addressF  = styledField("Address");
        JTextField genderF   = styledField("Gender");
        JTextField bdF       = styledField("Birth date (YYYY-MM-DD)");

        if (currentUser != null) {
            if (currentUser.fullName  != null) fullNameF.setText(currentUser.fullName);
            if (currentUser.email     != null) emailF.setText(currentUser.email);
            if (currentUser.address   != null) addressF.setText(currentUser.address);
            if (currentUser.gender    != null) genderF.setText(currentUser.gender);
            if (currentUser.birthdate != null) bdF.setText(currentUser.birthdate);
        }

        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false); row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.add(labeledComp("Full Name", fullNameF));
        row1.add(labeledComp("Email", emailF));
        formCard.add(row1); formCard.add(Box.createVerticalStrut(12));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false); row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.add(labeledComp("Gender", genderF));
        row2.add(labeledComp("Birth Date", bdF));
        formCard.add(row2); formCard.add(Box.createVerticalStrut(12));

        formCard.add(labeledComp("Address", addressF));
        formCard.add(Box.createVerticalStrut(16));

        // Save banner
        JPanel saveBanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        saveBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveBanner.setVisible(false);
        JLabel saveTxt = new JLabel("");
        saveTxt.setFont(F_PLAIN);
        saveBanner.add(saveTxt);

        JButton saveBtn = blueButton("Save Changes");
        saveBtn.addActionListener(e -> {
            if (currentUser == null) return;
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() {
                    return Database.updateUser(currentUser.id,
                            fullNameF.getText().trim(), emailF.getText().trim(),
                            addressF.getText().trim(), genderF.getText().trim(),
                            bdF.getText().trim());
                }	
                @Override protected void done() {
                    frame.setCursor(Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            currentUser.fullName  = fullNameF.getText().trim();
                            currentUser.email     = emailF.getText().trim();
                            currentUser.address   = addressF.getText().trim();
                            currentUser.gender    = genderF.getText().trim();
                            currentUser.birthdate = bdF.getText().trim();
                            showBanner(saveBanner, saveTxt, true, "Profile saved successfully!");
                        } else {
                            showBanner(saveBanner, saveTxt, false, "Save failed. Please try again.");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.add(saveBtn);
        formCard.add(btnRow);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(saveBanner);
        inner.add(formCard);
        inner.add(Box.createVerticalStrut(20));

     // ── Logout Button ─────────────────────────────────────────────
     JPanel logoutRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
     logoutRow.setOpaque(false);
     logoutRow.setAlignmentX(Component.LEFT_ALIGNMENT);

     JButton logoutBtn = blueButton("Log Out");
     logoutBtn.setFont(F_BOLD);
     logoutBtn.setPreferredSize(new Dimension(110, 40));

     logoutBtn.addActionListener(e -> {
         frame.dispose(); // close current client window

         SwingUtilities.invokeLater(() -> {
             new Login().setVisible(true); // go back to login page
         });
     });

     logoutRow.add(logoutBtn);
     inner.add(logoutRow);

     page.add(inner, BorderLayout.NORTH);
     return scrollWrap(page);

    }
}