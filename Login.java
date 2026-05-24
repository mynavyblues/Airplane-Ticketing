package AirplaneTicketing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame {

    // ── Brand colors (match Signup) ───────────────────────────────────────
    private static final Color BLUE       = new Color(0, 102, 204);
    private static final Color BLUE_DARK  = new Color(0,  80, 170);
    private static final Color TEXT_MAIN  = new Color(30,  30,  40);
    private static final Color TEXT_MUTED = new Color(110, 110, 125);
    private static final Color BG         = new Color(245, 247, 250);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color BORDER_CLR = new Color(210, 215, 225);
    private static final Color ERROR_BG   = new Color(254, 242, 242);
    private static final Color ERROR_FG   = new Color(185, 28,  28);

    private static final Font FONT_SANS  = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUB   = new Font("Segoe UI", Font.PLAIN, 14);

    // ── Fields kept as instance vars so the action listener can reach them ─
    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JLabel        bannerIcon;
    private JLabel        bannerText;
    private JPanel        banner;

    public Login() {
        setTitle("Airline Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 560));
        setPreferredSize(new Dimension(560, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        // ── Outer padding ────────────────────────────────────────────────────
        JPanel centered = new JPanel(new GridBagLayout());
        centered.setBackground(BG);
        centered.setBorder(new EmptyBorder(32, 24, 32, 24));
        
        // ── Card ─────────────────────────────────────────────────────────────
        Signup.RoundedPanel card = new Signup.RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(460, 490));

        // ── Header ───────────────────────────────────────────────────────────
        card.add(buildHeader(), BorderLayout.NORTH);

        // ── Form body ────────────────────────────────────────────────────────
        card.add(buildForm(), BorderLayout.CENTER);

        centered.add(card);
        add(centered, BorderLayout.CENTER);
        pack();
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 18, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(28, 28, 22, 28));

        JLabel title = new JLabel("Airline Login");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Access your account");
        sub.setFont(FONT_SUB);
        sub.setForeground(new Color(255, 255, 255, 180));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        return header;
    }

    // ── Form ─────────────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel body = new JPanel();
        body.setBackground(CARD_BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 28, 28, 28));

        // ── Error / success banner (hidden initially) ────────────────────────
        banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        banner.setBackground(ERROR_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(252, 165, 165), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        banner.setVisible(false);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerIcon = new JLabel("✕");
        bannerIcon.setFont(FONT_BOLD);
        bannerIcon.setForeground(ERROR_FG);
        bannerText = new JLabel("");
        bannerText.setFont(FONT_SANS);
        bannerText.setForeground(ERROR_FG);
        banner.add(bannerIcon);
        banner.add(bannerText);
        body.add(banner);
        body.add(Box.createVerticalStrut(16));

        // ── Username ─────────────────────────────────────────────────────────
        usernameField = styledField("Enter your username");
        body.add(labeledField("Username", usernameField));
        body.add(Box.createVerticalStrut(12));

     // ── Password ─────────────────────────────────────────────────────────
        passwordField = styledPassword("Enter your password");

  
        JPanel passwordRow = new JPanel(new BorderLayout());
        passwordRow.setBackground(CARD_BG);
        passwordRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordRow.setPreferredSize(new Dimension(0, 40));
        
        passwordRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(0, 0, 0, 5)
        ));

     
        passwordField.setBorder(new EmptyBorder(4, 10, 4, 10));

   
        JButton showPasswordBtn = new JButton("Show");
        showPasswordBtn.setFont(FONT_SMALL);
        showPasswordBtn.setFocusPainted(false);
        showPasswordBtn.setBorderPainted(false);
        showPasswordBtn.setContentAreaFilled(false);
        showPasswordBtn.setForeground(BLUE);
        showPasswordBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPasswordBtn.setPreferredSize(new Dimension(70, 40));

        showPasswordBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == (char) 0) {
                passwordField.setEchoChar('*');
                showPasswordBtn.setText("Show");
            } else {
                passwordField.setEchoChar((char) 0);
                showPasswordBtn.setText("Hide");
            }
        });

        passwordRow.add(passwordField, BorderLayout.CENTER);
        passwordRow.add(showPasswordBtn, BorderLayout.EAST);

   
        body.add(labeledField("Password", passwordRow));
        body.add(Box.createVerticalStrut(24));

        // ── Login button ─────────────────────────────────────────────────────
        JButton loginBtn = new JButton("Login") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? BLUE_DARK : BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        loginBtn.setFont(FONT_BOLD);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> attemptLogin());

        // Allow pressing Enter to submit
        getRootPane().setDefaultButton(loginBtn);

        body.add(loginBtn);
        body.add(Box.createVerticalStrut(14));

        // ── Signup link ──────────────────────────────────────────────────────
        JLabel signupLink = new JLabel(
                "<html><font color='#6b7280'>Don't have an account? </font>"
                + "<font color='#0066cc'><u>Sign up</u></font></html>");
        signupLink.setFont(FONT_SMALL);
        signupLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                openSignup();
            }
        });
        body.add(signupLink);

        return body;
    }

    // ── Login logic ───────────────────────────────────────────────────────────
    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Basic client-side validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter your username and password.");
            return;
        }

        // Disable button feedback – show a cursor change while querying
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // Run DB call off the EDT to keep UI responsive
        SwingWorker<Database.User, Void> worker = new SwingWorker<>() {
            @Override protected Database.User doInBackground() {
                return Database.loginUser(username, password);
            }

            @Override protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    Database.User user = get();
                    if (user == null) {
                        showError("Invalid username or password.");
                    } else {
                        onLoginSuccess(user);
                    }
                } catch (Exception ex) {
                    showError("Database error. Please try again.");
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    /** Called after a successful DB authentication. */
    private void onLoginSuccess(Database.User user) {
        dispose(); // close login window

        SwingUtilities.invokeLater(() -> {
            if ("admin".equals(user.role)) {
                 new AdminApp(user).setVisible(true);
            } else {
                 new Clientside(user).setVisible(true);
            }
        });
    }

    // ── Open Signup window ────────────────────────────────────────────────────
    private void openSignup() {
        setVisible(false); // hide login (don't dispose — we return here on cancel)
        Signup signupWindow = new Signup(this); // pass reference so Signup can come back
        signupWindow.setVisible(true);
    }

    // ── Banner helper ─────────────────────────────────────────────────────────
    private void showError(String message) {
        bannerText.setText(message);
        banner.setVisible(true);
        banner.revalidate();
    }

    // ── Input helpers (identical style to Signup) ─────────────────────────────
    private JTextField styledField(String placeholder) {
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

    private JPasswordField styledPassword(String placeholder) {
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
        f.setEchoChar('*');
        return f;
    }

    private void styleInput(JTextField f) {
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
                // hide banner when the user starts typing again
                banner.setVisible(false);
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        new EmptyBorder(4, 10, 4, 10)));
            }
        });
    }

    private JPanel labeledField(String labelText, JComponent input) {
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
}