import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class Signup {

    // ── Brand color ──────────────────────────────────────────────────────────
    private static final Color BLUE        = new Color(0, 102, 204);
    private static final Color BLUE_DARK   = new Color(0,  80, 170);
    private static final Color BLUE_LIGHT  = new Color(230, 241, 251);
    private static final Color TEXT_MAIN   = new Color(30,  30,  40);
    private static final Color TEXT_MUTED  = new Color(110, 110, 125);
    private static final Color BG          = new Color(245, 247, 250);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color BORDER_CLR  = new Color(210, 215, 225);
    private static final Color SUCCESS_BG  = new Color(236, 253, 245);
    private static final Color SUCCESS_FG  = new Color(22, 128, 72);
    private static final Color ERROR_BG    = new Color(254, 242, 242);
    private static final Color ERROR_FG    = new Color(185, 28,  28);

    private static final Font FONT_SANS    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUB     = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  12);

    public static void main(String[] args) {
        // Use system look-and-feel as a base, then override everything manually
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Airline Signup");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(520, 700));
            frame.setPreferredSize(new Dimension(560, 780));

            // ── Full-window scrollable background ────────────────────────────
            JPanel root = new JPanel(new BorderLayout());
            root.setBackground(BG);

            // ── Card container (centered) ────────────────────────────────────
            JPanel centered = new JPanel(new GridBagLayout());
            centered.setBackground(BG);
            centered.setBorder(new EmptyBorder(32, 24, 32, 24));

            RoundedPanel card = new RoundedPanel(18, CARD_BG);
            card.setLayout(new BorderLayout());
            card.setPreferredSize(new Dimension(460, 690));

            // ── Header ───────────────────────────────────────────────────────
            JPanel header = buildHeader();
            card.add(header, BorderLayout.NORTH);

            // ── Form body ────────────────────────────────────────────────────
            JPanel body = buildForm();
            card.add(body, BorderLayout.CENTER);

            centered.add(card);
            root.add(centered, BorderLayout.CENTER);

            JScrollPane scroll = new JScrollPane(root);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(12);
            frame.add(scroll);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // ── Header panel ─────────────────────────────────────────────────────────
    private static JPanel buildHeader() {
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Fill only top corners rounded, bottom straight
                g2.setColor(BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 18, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(28, 28, 22, 28));

        // Plane icon (unicode) + title row
        JLabel icon = new JLabel("✈");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setForeground(Color.WHITE);
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(icon);

        header.add(Box.createVerticalStrut(8));

        JLabel title = new JLabel("Airline Signup");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);

        JLabel sub = new JLabel("Create your passenger account");
        sub.setFont(FONT_SUB);
        sub.setForeground(new Color(255, 255, 255, 180));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(sub);

        return header;
    }

    // ── Form body ─────────────────────────────────────────────────────────────
    private static JPanel buildForm() {
        JPanel body = new JPanel();
        body.setBackground(CARD_BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 28, 28, 28));

        // ── Banner (hidden initially) ────────────────────────────────────────
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setBackground(SUCCESS_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        banner.setVisible(false);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bannerIcon = new JLabel("✓");
        bannerIcon.setFont(FONT_BOLD);
        bannerIcon.setForeground(SUCCESS_FG);
        JLabel bannerText = new JLabel("Signup successful!");
        bannerText.setFont(FONT_SANS);
        bannerText.setForeground(SUCCESS_FG);
        banner.add(bannerIcon);
        banner.add(bannerText);
        body.add(banner);
        body.add(Box.createVerticalStrut(16));

        // ── Section: Account ─────────────────────────────────────────────────
        body.add(sectionLabel("Account details"));
        body.add(Box.createVerticalStrut(10));

        JTextField userText     = styledField("e.g. john_doe");
        JPasswordField passText = styledPassword("Create a password");

        body.add(fieldRow("Username", userText));
        body.add(Box.createVerticalStrut(12));
        body.add(fieldRow("Password", passText));
        body.add(Box.createVerticalStrut(20));

        // ── Divider ──────────────────────────────────────────────────────────
        body.add(divider());
        body.add(Box.createVerticalStrut(20));

        // ── Section: Personal info ───────────────────────────────────────────
        body.add(sectionLabel("Personal information"));
        body.add(Box.createVerticalStrut(10));

        JTextField bdText    = styledField("YYYY-MM-DD");
        JTextField addrText  = styledField("Street, city, country");
        JTextField emailText = styledField("you@example.com");

        String[] genderOptions = {"Select…", "Male", "Female", "Other", "Prefer not to say"};
        JComboBox<String> genderCombo = styledCombo(genderOptions);

        // Birthdate + Gender side by side
        JPanel twoCol = new JPanel(new GridLayout(1, 2, 12, 0));
        twoCol.setBackground(CARD_BG);
        twoCol.setAlignmentX(Component.LEFT_ALIGNMENT);
        twoCol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        twoCol.add(labeledField("Birth date", bdText));
        twoCol.add(labeledField("Gender", genderCombo));
        body.add(twoCol);
        body.add(Box.createVerticalStrut(12));

        body.add(fieldRow("Address", addrText));
        body.add(Box.createVerticalStrut(12));
        body.add(fieldRow("Email", emailText));
        body.add(Box.createVerticalStrut(24));

        // ── Divider ──────────────────────────────────────────────────────────
        body.add(divider());
        body.add(Box.createVerticalStrut(20));

        // ── Terms note ───────────────────────────────────────────────────────
        JLabel terms = new JLabel("<html><font color='#6b7280'>By signing up you agree to our</font> "
                + "<font color='#0066cc'>Terms of Service</font> <font color='#6b7280'>and</font> "
                + "<font color='#0066cc'>Privacy Policy</font>.</html>");
        terms.setFont(FONT_SMALL);
        terms.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(terms);
        body.add(Box.createVerticalStrut(14));

        // ── Sign-up button ───────────────────────────────────────────────────
        JButton signupBtn = new JButton("Sign Up") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? BLUE_DARK : BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        signupBtn.setFont(FONT_BOLD);
        signupBtn.setForeground(Color.WHITE);
        signupBtn.setContentAreaFilled(false);
        signupBtn.setBorderPainted(false);
        signupBtn.setFocusPainted(false);
        signupBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        signupBtn.addActionListener(e -> {
            String username = userText.getText().trim();
            String password = new String(passText.getPassword()).trim();
            banner.setVisible(false);

            if (username.isEmpty() || password.isEmpty()) {
                banner.setBackground(ERROR_BG);
                bannerIcon.setForeground(ERROR_FG);
                bannerIcon.setText("✕");
                bannerText.setForeground(ERROR_FG);
                bannerText.setText("Please enter a username and password.");
            } else {
                banner.setBackground(SUCCESS_BG);
                bannerIcon.setForeground(SUCCESS_FG);
                bannerIcon.setText("✓");
                bannerText.setForeground(SUCCESS_FG);
                bannerText.setText("Signup successful for: " + username);
            }
            banner.setVisible(true);
            banner.revalidate();
        });

        body.add(signupBtn);

        // ── Login link ───────────────────────────────────────────────────────
        body.add(Box.createVerticalStrut(14));
        JLabel loginLink = new JLabel("<html><font color='#6b7280'>Already have an account? </font>"
                + "<font color='#0066cc'>Log in</font></html>");
        loginLink.setFont(FONT_SMALL);
        loginLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(loginLink);

        return body;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private static JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.PLAIN));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(f);
        return f;
    }

    private static JPasswordField styledPassword(String placeholder) {
        JPasswordField f = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.PLAIN));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(f);
        return f;
    }

    private static void styleInput(JTextField f) {
        f.setFont(FONT_SANS);
        f.setForeground(TEXT_MAIN);
        f.setBackground(CARD_BG);
        f.setCaretColor(BLUE);
        f.setPreferredSize(new Dimension(0, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(4, 10, 4, 10)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BLUE, 1, true),
                        new EmptyBorder(4, 10, 4, 10)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        new EmptyBorder(4, 10, 4, 10)));
            }
        });
    }

    private static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_SANS);
        c.setForeground(TEXT_MAIN);
        c.setBackground(CARD_BG);
        c.setPreferredSize(new Dimension(0, 40));
        c.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        return c;
    }

    // Field with its label stacked above
    private static JPanel fieldRow(String labelText, JComponent input) {
        return labeledField(labelText, input);
    }

    private static JPanel labeledField(String labelText, JComponent input) {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(5));

        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(input);

        return p;
    }

    // ── Rounded panel helper ──────────────────────────────────────────────────
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius * 2, radius * 2);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER_CLR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
            g2.dispose();
        }
    }
}
