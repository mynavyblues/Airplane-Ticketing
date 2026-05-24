package AirplaneTicketing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class Signup extends JFrame {

    // ── Brand colors ──────────────────────────────────────────────────────────
    private static final Color BLUE       = new Color(0, 102, 204);
    private static final Color BLUE_DARK  = new Color(0,  80, 170);
    static  final Color BLUE_LIGHT        = new Color(230, 241, 251);
    private static final Color TEXT_MAIN  = new Color(30,  30,  40);
    static  final Color TEXT_MUTED        = new Color(110, 110, 125);
    private static final Color BG         = new Color(245, 247, 250);
    static  final Color CARD_BG           = Color.WHITE;
    static  final Color BORDER_CLR        = new Color(210, 215, 225);
    private static final Color SUCCESS_BG = new Color(236, 253, 245);
    private static final Color SUCCESS_FG = new Color(22,  128,  72);
    private static final Color ERROR_BG   = new Color(254, 242, 242);
    private static final Color ERROR_FG   = new Color(185, 28,   28);

    private static final Font FONT_SANS  = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    static  final Font FONT_TITLE        = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUB   = new Font("Segoe UI", Font.PLAIN, 14);
    static  final Font FONT_LABEL        = new Font("Segoe UI", Font.BOLD,  12);

    // Optional reference to the Login window so we can return to it
    private final Login loginWindow;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Signup(Login loginWindow) {
        this.loginWindow = loginWindow;

        setTitle("Airline Signup");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(520, 700));
        setPreferredSize(new Dimension(560, 780));

        // When the user closes signup, bring login back
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (loginWindow != null) loginWindow.setVisible(true);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel centered = new JPanel(new GridBagLayout());
        centered.setBackground(BG);
        centered.setBorder(new EmptyBorder(32, 24, 32, 24));

        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(460, 720));

        card.add(buildHeader(), BorderLayout.NORTH);
        card.add(buildForm(),   BorderLayout.CENTER);

        centered.add(card);
        root.add(centered, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        add(scroll);

        pack();
        setLocationRelativeTo(null);
    }

    // Standalone entry point for testing Signup in isolation
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Signup(null).setVisible(true));
    }

    // ── Header ────────────────────────────────────────────────────────────────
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

        JLabel title = new JLabel("Airline Signup");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Create your passenger account");
        sub.setFont(FONT_SUB);
        sub.setForeground(new Color(255, 255, 255, 180));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        return header;
    }

    // ── Form ──────────────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel body = new JPanel();
        body.setBackground(CARD_BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 28, 28, 28));

        // ── Banner ───────────────────────────────────────────────────────────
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
        JLabel bannerText = new JLabel("");
        bannerText.setFont(FONT_SANS);
        bannerText.setForeground(SUCCESS_FG);
        banner.add(bannerIcon);
        banner.add(bannerText);
        body.add(banner);
        body.add(Box.createVerticalStrut(16));

        // ── Section: Account ─────────────────────────────────────────────────
        body.add(sectionLabel("Account details"));
        body.add(Box.createVerticalStrut(10));

        JTextField userText = styledField("e.g. john_doe");
        JPasswordField passText = styledPassword("Create a password");

        JPanel passwordRow = new JPanel(new BorderLayout());
        passwordRow.setBackground(CARD_BG);
        passwordRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        // Show password button
        
        JButton showPasswordBtn = new JButton("Show");
        showPasswordBtn.setFont(FONT_SMALL);
        showPasswordBtn.setFocusPainted(false);
        showPasswordBtn.setBorderPainted(false);
        showPasswordBtn.setContentAreaFilled(false);
        showPasswordBtn.setForeground(BLUE);
        showPasswordBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPasswordBtn.setPreferredSize(new Dimension(70, 40));

        showPasswordBtn.addActionListener(e -> {
            if (passText.getEchoChar() == (char) 0) {
                passText.setEchoChar('*');
                showPasswordBtn.setText("Show");
            } else {
                passText.setEchoChar((char) 0);
                showPasswordBtn.setText("Hide");
            }
        });

        // Add password field + button
        passwordRow.add(passText, BorderLayout.CENTER);
        passwordRow.add(showPasswordBtn, BorderLayout.EAST);

        body.add(fieldRow("Username", userText));
        body.add(Box.createVerticalStrut(12));
        body.add(fieldRow("Password", passwordRow));
        body.add(Box.createVerticalStrut(20));

        body.add(divider());
        body.add(Box.createVerticalStrut(20));

        // ── Section: Personal info ───────────────────────────────────────────
        body.add(sectionLabel("Personal information"));
        body.add(Box.createVerticalStrut(10));

        JTextField    fullNameText = styledField("Full name (optional)");
        DatePickerField bdText    = new DatePickerField();
        JTextField    addrText    = styledField("Street, city, country (optional)");
        JTextField    emailText   = styledField("you@example.com (optional)");

        String[] genderOptions = {"Select…", "Male", "Female", "Other", "Prefer not to say"};
        JComboBox<String> genderCombo = styledCombo(genderOptions);

        body.add(fieldRow("Full name", fullNameText));
        body.add(Box.createVerticalStrut(12));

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

        body.add(divider());
        body.add(Box.createVerticalStrut(20));

        // ── Terms ────────────────────────────────────────────────────────────
        JLabel terms = new JLabel("<html><font color='#6b7280'>By signing up you agree to our</font> "
                + "<font color='#0066cc'>Terms of Service</font> <font color='#6b7280'>and</font> "
                + "<font color='#0066cc'>Privacy Policy</font>.</html>");
        terms.setFont(FONT_SMALL);
        terms.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(terms);
        body.add(Box.createVerticalStrut(14));

        // ── Signup button ────────────────────────────────────────────────────
        JButton signupBtn = new JButton("Create Account") {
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
            String username  = userText.getText().trim();
            String password  = new String(passText.getPassword()).trim();
            String fullName  = fullNameText.getText().trim();
            String birthdate = bdText.getText().trim();
            String gender    = (String) genderCombo.getSelectedItem();
            String address   = addrText.getText().trim();
            String email     = emailText.getText().trim();

            // Reset banner
            banner.setVisible(false);

            // ── Validation ────────────────────────────────────────────────
            if (username.isEmpty() || password.isEmpty()) {
                showBanner(banner, bannerIcon, bannerText,
                           false, "Username and password are required.");
                return;
            }
            if (password.length() < 6) {
                showBanner(banner, bannerIcon, bannerText,
                           false, "Password must be at least 6 characters.");
                return;
            }

            // ── DB call (off EDT) ─────────────────────────────────────────
            signupBtn.setEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override protected Boolean doInBackground() {
                    return Database.registerUser(username, password,
                                                 fullName, birthdate,
                                                 gender, address, email);
                }
                @Override protected void done() {
                    setCursor(Cursor.getDefaultCursor());
                    signupBtn.setEnabled(true);
                    try {
                        if (get()) {
                            showBanner(banner, bannerIcon, bannerText,
                                       true, "Account created! You can now log in.");
                            // After a short delay, close signup and return to login
                            Timer t = new Timer(1800, ev -> dispose());
                            t.setRepeats(false);
                            t.start();
                        } else {
                            showBanner(banner, bannerIcon, bannerText,
                                       false, "Username already taken. Try another.");
                        }
                    } catch (Exception ex) {
                        showBanner(banner, bannerIcon, bannerText,
                                   false, "Database error. Please try again.");
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        });

        body.add(signupBtn);
        body.add(Box.createVerticalStrut(14));

        // ── Login link ───────────────────────────────────────────────────────
        JLabel loginLink = new JLabel(
                "<html><font color='#6b7280'>Already have an account? </font>"
                + "<font color='#0066cc'><u>Log in</u></font></html>");
        loginLink.setFont(FONT_SMALL);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                dispose(); // triggers windowClosed → loginWindow.setVisible(true)
            }
        });
        body.add(loginLink);

        return body;
    }

    // ── Banner helper ─────────────────────────────────────────────────────────
    private void showBanner(JPanel banner, JLabel icon, JLabel text,
                            boolean success, String message) {
        if (success) {
            banner.setBackground(SUCCESS_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            icon.setText("✓");
            icon.setForeground(SUCCESS_FG);
            text.setForeground(SUCCESS_FG);
        } else {
            banner.setBackground(ERROR_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(252, 165, 165), 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            icon.setText("✕");
            icon.setForeground(ERROR_FG);
            text.setForeground(ERROR_FG);
        }
        text.setText(message);
        banner.setVisible(true);
        banner.revalidate();
    }

    // ── Input helpers ─────────────────────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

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
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        new EmptyBorder(4, 10, 4, 10)));
            }
        });
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_SANS);
        c.setForeground(TEXT_MAIN);
        c.setBackground(CARD_BG);
        c.setPreferredSize(new Dimension(0, 40));
        c.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        return c;
    }

    private JPanel fieldRow(String labelText, JComponent input) {
        return labeledField(labelText, input);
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

    // ── Date picker field ─────────────────────────────────────────────────────
    // 3-step flow: Year → Month → Day
    // Extends JTextField so it drops into labeledField() unchanged.
    class DatePickerField extends JTextField {

        // Step constants
        private static final int STEP_YEAR  = 0;
        private static final int STEP_MONTH = 1;
        private static final int STEP_DAY   = 2;

        private int step = STEP_YEAR;

        private int pickedYear  = -1;
        private int pickedMonth = -1; // 0-based

        // Year range shown in the year grid (scrollable in blocks of 12)
        private int yearRangeStart;

        private JWindow popup;
        private JPanel  popupRoot;

        DatePickerField() {
            super();
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            // Start the year grid so current year is visible; align to block of 12
            yearRangeStart = (currentYear / 12) * 12 - 12;

            setEditable(false);
            setFont(FONT_SANS);
            setForeground(TEXT_MAIN);
            setBackground(CARD_BG);
            setCaretColor(BLUE);
            setPreferredSize(new Dimension(0, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                    new EmptyBorder(4, 10, 4, 10)));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { showPopup(); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BLUE, 1, true),
                            new EmptyBorder(4, 10, 4, 10)));
                }
                @Override public void focusLost(FocusEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                            new EmptyBorder(4, 10, 4, 10)));
                }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEXT_MUTED);
                g2.setFont(getFont().deriveFont(Font.PLAIN));
                g2.drawString("Select birth date", 10, getHeight() / 2 + 5);
                g2.dispose();
            }
            // Calendar icon
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TEXT_MUTED);
            int ix = getWidth() - 26, iy = getHeight() / 2 - 8;
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(ix, iy, 16, 14, 3, 3);
            g2.drawLine(ix + 4, iy - 2, ix + 4, iy + 2);
            g2.drawLine(ix + 12, iy - 2, ix + 12, iy + 2);
            g2.drawLine(ix, iy + 4, ix + 16, iy + 4);
            g2.dispose();
        }

        // ── Show / rebuild popup ──────────────────────────────────────────────
        private void showPopup() {
            if (popup != null && popup.isVisible()) { popup.dispose(); return; }

            step = STEP_YEAR; // always start at year selection

            Window owner = SwingUtilities.getWindowAncestor(this);
            popup = new JWindow(owner);
            popup.setLayout(new BorderLayout());

            popupRoot = buildPopupRoot();
            popup.add(popupRoot);
            popup.pack();

            Point pt = getLocationOnScreen();
            popup.setLocation(pt.x, pt.y + getHeight() + 2);
            popup.setVisible(true);

            popup.addWindowFocusListener(new WindowAdapter() {
                @Override public void windowLostFocus(WindowEvent e) {
                    popup.dispose();
                }
            });
        }

        private JPanel buildPopupRoot() {
            JPanel root = new JPanel(new BorderLayout(0, 0));
            root.setBackground(CARD_BG);
            root.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CLR, 1),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            refreshStep(root);
            return root;
        }

        // ── Swap active step panel ────────────────────────────────────────────
        private void refreshStep(JPanel root) {
            root.removeAll();
            switch (step) {
                case STEP_YEAR  -> root.add(buildYearPanel(root),  BorderLayout.CENTER);
                case STEP_MONTH -> root.add(buildMonthPanel(root), BorderLayout.CENTER);
                case STEP_DAY   -> root.add(buildDayPanel(root),   BorderLayout.CENTER);
            }
            root.revalidate();
            root.repaint();
            if (popup != null) popup.pack();
        }

        // ── STEP 1: Year grid ─────────────────────────────────────────────────
        private JPanel buildYearPanel(JPanel root) {
            JPanel outer = new JPanel(new BorderLayout(0, 6));
            outer.setBackground(CARD_BG);

            // Header
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(CARD_BG);

            JLabel title = new JLabel("Select Year", SwingConstants.CENTER);
            title.setFont(FONT_BOLD);
            title.setForeground(TEXT_MAIN);

            JButton prev = navBtn("‹");
            JButton next = navBtn("›");
            prev.addActionListener(e -> { yearRangeStart -= 12; refreshStep(root); });
            next.addActionListener(e -> { yearRangeStart += 12; refreshStep(root); });

            header.add(prev,  BorderLayout.WEST);
            header.add(title, BorderLayout.CENTER);
            header.add(next,  BorderLayout.EAST);
            outer.add(header, BorderLayout.NORTH);

            // 4×3 year grid
            JPanel grid = new JPanel(new GridLayout(4, 3, 6, 6));
            grid.setBackground(CARD_BG);
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);

            for (int i = 0; i < 12; i++) {
                final int yr = yearRangeStart + i;
                boolean isSelected = (yr == pickedYear);
                boolean isFuture   = (yr > currentYear);

                JButton btn = gridBtn(String.valueOf(yr), isSelected);
                btn.setForeground(isFuture ? TEXT_MUTED : (isSelected ? Color.WHITE : TEXT_MAIN));
                btn.addActionListener(e -> {
                    pickedYear = yr;
                    step = STEP_MONTH;
                    refreshStep(root);
                });
                grid.add(btn);
            }

            outer.add(grid, BorderLayout.CENTER);
            return outer;
        }

        // ── STEP 2: Month grid ────────────────────────────────────────────────
        private JPanel buildMonthPanel(JPanel root) {
            JPanel outer = new JPanel(new BorderLayout(0, 6));
            outer.setBackground(CARD_BG);

            // Header with back button
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(CARD_BG);

            JButton back = navBtn("‹");
            back.addActionListener(e -> { step = STEP_YEAR; refreshStep(root); });

            JLabel title = new JLabel(String.valueOf(pickedYear), SwingConstants.CENTER);
            title.setFont(FONT_BOLD);
            title.setForeground(TEXT_MAIN);

            header.add(back,  BorderLayout.WEST);
            header.add(title, BorderLayout.CENTER);
            outer.add(header, BorderLayout.NORTH);

            // 4×3 month grid
            String[] monthNames = {"Jan","Feb","Mar","Apr","May","Jun",
                                   "Jul","Aug","Sep","Oct","Nov","Dec"};
            JPanel grid = new JPanel(new GridLayout(4, 3, 6, 6));
            grid.setBackground(CARD_BG);

            for (int i = 0; i < 12; i++) {
                final int mo = i;
                boolean isSelected = (mo == pickedMonth && pickedYear == pickedYear);
                JButton btn = gridBtn(monthNames[i], isSelected);
                btn.addActionListener(e -> {
                    pickedMonth = mo;
                    step = STEP_DAY;
                    refreshStep(root);
                });
                grid.add(btn);
            }

            outer.add(grid, BorderLayout.CENTER);
            return outer;
        }

        // ── STEP 3: Day grid ──────────────────────────────────────────────────
        private JPanel buildDayPanel(JPanel root) {
            String[] monthNames = {"January","February","March","April","May","June",
                                   "July","August","September","October","November","December"};

            JPanel outer = new JPanel(new BorderLayout(0, 6));
            outer.setBackground(CARD_BG);

            // Header with back button
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(CARD_BG);

            JButton back = navBtn("‹");
            back.addActionListener(e -> { step = STEP_MONTH; refreshStep(root); });

            JLabel title = new JLabel(monthNames[pickedMonth] + " " + pickedYear,
                                      SwingConstants.CENTER);
            title.setFont(FONT_BOLD);
            title.setForeground(TEXT_MAIN);

            header.add(back,  BorderLayout.WEST);
            header.add(title, BorderLayout.CENTER);
            outer.add(header, BorderLayout.NORTH);

            // Day-of-week row + day buttons
            JPanel grid = new JPanel(new GridLayout(0, 7, 3, 3));
            grid.setBackground(CARD_BG);

            String[] dow = {"Su","Mo","Tu","We","Th","Fr","Sa"};
            for (String d : dow) {
                JLabel h = new JLabel(d, SwingConstants.CENTER);
                h.setFont(new Font("Segoe UI", Font.BOLD, 11));
                h.setForeground(TEXT_MUTED);
                grid.add(h);
            }

            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(pickedYear, pickedMonth, 1);
            int firstDow    = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1;
            int daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);

            for (int i = 0; i < firstDow; i++) grid.add(new JLabel());

            for (int day = 1; day <= daysInMonth; day++) {
                final int d = day;
                JButton btn = new JButton(String.valueOf(d)) {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                            RenderingHints.VALUE_ANTIALIAS_ON);
                        if (getModel().isRollover()) {
                            g2.setColor(new Color(0, 102, 204, 30));
                            g2.fillOval(2, 2, getWidth()-4, getHeight()-4);
                        }
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                btn.setForeground(TEXT_MAIN);
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setHorizontalAlignment(SwingConstants.CENTER);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.setPreferredSize(new Dimension(36, 36));
                btn.getModel().addChangeListener(e -> btn.repaint());
                btn.addActionListener(e -> {
                    setText(String.format("%04d-%02d-%02d", pickedYear, pickedMonth + 1, d));
                    popup.dispose();
                    repaint();
                });
                grid.add(btn);
            }

            outer.add(grid, BorderLayout.CENTER);
            return outer;
        }

        // ── Shared grid button (year + month steps) ───────────────────────────
        private JButton gridBtn(String label, boolean selected) {
            JButton b = new JButton(label) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    if (selected) {
                        g2.setColor(BLUE);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    } else if (getModel().isRollover()) {
                        g2.setColor(new Color(0, 102, 204, 25));
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            b.setForeground(selected ? Color.WHITE : TEXT_MAIN);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setMargin(new Insets(0, 0, 0, 0));
            b.setHorizontalAlignment(SwingConstants.CENTER);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(64, 34));
            b.getModel().addChangeListener(e -> b.repaint());
            return b;
        }

        // ── Nav arrow button ──────────────────────────────────────────────────
        private JButton navBtn(String label) {
            JButton b = new JButton(label);
            b.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            b.setForeground(BLUE);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setMargin(new Insets(0, 0, 0, 0));
            b.setHorizontalAlignment(SwingConstants.CENTER);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(36, 32));
            return b;
        }
    }

    // ── Rounded panel (package-visible so Login can reuse it) ────────────────
    static class RoundedPanel extends JPanel {
        private final int   radius;
        private final Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg     = bg;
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