package AirplaneTicketing.clientside;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/** Shared colors, fonts, and UI helper methods used by every page. */
public class UIComponents {

    // ── Colors ────────────────────────────────────────────────────────────────
    public static final Color BLUE       = new Color(0, 102, 204);
    public static final Color BLUE_DARK  = new Color(0,  80, 170);
    public static final Color BLUE_LIGHT = new Color(230, 241, 255);
    public static final Color BG         = new Color(245, 247, 250);
    public static final Color CARD_BG    = Color.WHITE;
    public static final Color BORDER_CLR = new Color(210, 215, 225);
    public static final Color TEXT_MAIN  = new Color(30,  30,  40);
    public static final Color TEXT_MUTED = new Color(110, 110, 125);
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color SUCCESS_FG = new Color(22, 128, 72);
    public static final Color ERROR_BG   = new Color(254, 242, 242);
    public static final Color ERROR_FG   = new Color(185, 28,  28);
    public static final Color NAV_BG     = new Color(0,  70, 140);
    public static final Color NAV_HOVER  = new Color(0,  90, 170);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font F_PLAIN = new Font("Segoe UI", Font.PLAIN,  14);
    public static final Font F_BOLD  = new Font("Segoe UI", Font.BOLD,   14);
    public static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN,  12);
    public static final Font F_LABEL = new Font("Segoe UI", Font.BOLD,   12);
    public static final Font F_H2    = new Font("Segoe UI", Font.BOLD,   16);
    public static final Font F_HERO  = new Font("Segoe UI", Font.BOLD,   30);

    // ── Buttons ───────────────────────────────────────────────────────────────
    public static JButton blueButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? BLUE_DARK : BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(F_BOLD); btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    public static JButton ghostButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(F_PLAIN); btn.setForeground(BLUE);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(6, 0, 6, 0));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // ── Inputs ────────────────────────────────────────────────────────────────
    public static JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED); g2.setFont(getFont());
                    g2.drawString(placeholder, 8, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(f);
        return f;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(F_PLAIN); c.setBackground(CARD_BG); c.setForeground(TEXT_MAIN);
        c.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        c.setPreferredSize(new Dimension(0, 36));
        return c;
    }

    public static void styleInput(JTextField f) {
        f.setFont(F_PLAIN); f.setForeground(TEXT_MAIN);
        f.setBackground(CARD_BG); f.setCaretColor(BLUE);
        f.setPreferredSize(new Dimension(0, 36));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BLUE, 1, true), new EmptyBorder(4, 8, 4, 8)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true), new EmptyBorder(4, 8, 4, 8)));
            }
        });
    }

    // ── Layout helpers ────────────────────────────────────────────────────────
    public static JPanel labeledComp(String label, JComponent comp) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_LABEL); lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl); p.add(Box.createVerticalStrut(4)); p.add(comp);
        return p;
    }

    public static JPanel pageHeader(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(title); t.setFont(F_HERO); t.setForeground(TEXT_MAIN);
        JLabel s = new JLabel(sub);   s.setFont(F_PLAIN); s.setForeground(TEXT_MUTED);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }

    public static JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_H2); l.setForeground(TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JPanel scrollWrap(JPanel page) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    public static void showBanner(JPanel banner, JLabel txt, boolean success, String msg) {
        if (success) {
            banner.setBackground(SUCCESS_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            txt.setForeground(SUCCESS_FG);
            txt.setText("✓  " + msg);
        } else {
            banner.setBackground(ERROR_BG);
            banner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(252, 165, 165), 1, true),
                    new EmptyBorder(8, 12, 8, 12)));
            txt.setForeground(ERROR_FG);
            txt.setText("✕  " + msg);
        }
        banner.setVisible(true);
        banner.revalidate();
    }

    public static JPanel statCard(String label, String value, String icon) {
        RoundedPanel card = new RoundedPanel(10, CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel ico = new JLabel(icon); ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel val = new JLabel(value); val.setFont(new Font("Segoe UI", Font.BOLD, 26)); val.setForeground(BLUE);
        JLabel lbl = new JLabel(label); lbl.setFont(F_SMALL); lbl.setForeground(TEXT_MUTED);
        card.add(ico); card.add(Box.createVerticalStrut(6));
        card.add(val); card.add(Box.createVerticalStrut(2)); card.add(lbl);
        return card;
    }

    public static JPanel styledTableCard(String[] cols, Object[][] rows) {
        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(F_PLAIN); table.setRowHeight(36);
        table.setGridColor(new Color(235, 238, 244)); table.setBackground(CARD_BG);
        table.setForeground(TEXT_MAIN); table.setSelectionBackground(BLUE_LIGHT);
        table.setSelectionForeground(TEXT_MAIN); table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        JTableHeader header = table.getTableHeader();
        header.setFont(F_LABEL); header.setBackground(new Color(248, 249, 251));
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        header.setPreferredSize(new Dimension(0, 38));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? BLUE_LIGHT : (row % 2 == 0 ? CARD_BG : new Color(250, 251, 253)));
                String s = val == null ? "" : val.toString();
                if (s.equals("confirmed") || s.equals("Available")) setForeground(SUCCESS_FG);
                else if (s.equals("cancelled") || s.equals("Full")) setForeground(ERROR_FG);
                else if (s.equals("completed"))                      setForeground(BLUE);
                else                                                 setForeground(TEXT_MAIN);
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        sp.setPreferredSize(new Dimension(0, Math.min(rows.length * 36 + 46, 300)));
        sp.getViewport().setBackground(CARD_BG);
        RoundedPanel wrap = new RoundedPanel(10, CARD_BG);
        wrap.setLayout(new BorderLayout());
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    public static JLabel infoCell(String label, String value) {
        JLabel l = new JLabel("<html><small style='color:#6b7280'>" + label + "</small><br><b>" + value + "</b></html>");
        l.setFont(F_SMALL);
        return l;
    }

    public static JLabel summaryRow(String value) {
        JLabel l = new JLabel(value);
        l.setFont(F_PLAIN); l.setForeground(TEXT_MAIN);
        return l;
    }

    // ── Rounded panel ─────────────────────────────────────────────────────────
    public static class RoundedPanel extends JPanel {
        private final int r; private final Color bg;
        public RoundedPanel(int r, Color bg) { this.r = r; this.bg = bg; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), r*2, r*2);
            g2.dispose(); super.paintComponent(g);
        }
        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER_CLR); g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, r*2, r*2);
            g2.dispose();
        }
    }
}