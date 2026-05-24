package AirplaneTicketing.adminapp;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class AdminUI {
    public static final Color BLUE = new Color(0, 102, 204);
    public static final Color BLUE_LIGHT = new Color(230, 241, 255);
    public static final Color BG = new Color(245, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_CLR = new Color(210, 215, 225);
    public static final Color TEXT_MAIN = new Color(30, 30, 40);
    public static final Color TEXT_MUTED = new Color(110, 110, 125);
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color SUCCESS_FG = new Color(22, 128, 72);
    public static final Color ERROR_BG = new Color(254, 242, 242);
    public static final Color ERROR_FG = new Color(185, 28, 28);
    public static final Color ADM_NAV = new Color(55, 35, 100);
    public static final Color ADM_ACCENT = new Color(99, 60, 180);
    public static final Color ADM_LIGHT = new Color(237, 233, 254);

    public static final Font F_PLAIN = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font F_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font F_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font F_H2 = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font F_HERO = new Font("Segoe UI", Font.BOLD, 28);

    public static JPanel page(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);
        JPanel inner = new JPanel();
        inner.setBackground(BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 28, 28, 28));
        inner.add(pageHeader(title, subtitle));
        inner.add(Box.createVerticalStrut(20));
        page.add(inner, BorderLayout.NORTH);
        return page;
    }

    public static JPanel body(JPanel page) {
        return (JPanel) page.getComponent(0);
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

    public static JPanel pageHeader(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(title);
        t.setFont(F_HERO);
        t.setForeground(TEXT_MAIN);
        JLabel s = new JLabel(sub);
        s.setFont(F_PLAIN);
        s.setForeground(TEXT_MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    public static JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_H2);
        l.setForeground(TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JPanel labeledComp(String label, JComponent comp) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(comp);
        return p;
    }

    public static JTextField styledField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(F_PLAIN);
        f.setToolTipText(placeholder);
        f.setForeground(TEXT_MAIN);
        f.setBackground(CARD_BG);
        f.setCaretColor(ADM_ACCENT);
        f.setPreferredSize(new Dimension(0, 36));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(F_PLAIN);
        c.setBackground(CARD_BG);
        c.setForeground(TEXT_MAIN);
        c.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        c.setPreferredSize(new Dimension(0, 36));
        return c;
    }

    public static JButton accentButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(F_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ADM_ACCENT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));
        return btn;
    }

    public static JButton dangerButton(String label) {
        JButton btn = accentButton(label);
        btn.setBackground(ERROR_FG);
        return btn;
    }

    public static JButton ghostButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(F_PLAIN);
        btn.setForeground(ADM_ACCENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel banner() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setVisible(false);
        b.add(new JLabel(""));
        return b;
    }

    public static void showBanner(JPanel banner, boolean success, String text) {
        banner.setBackground(success ? SUCCESS_BG : ERROR_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(success ? new Color(167, 243, 208) : new Color(252, 165, 165), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        JLabel label = (JLabel) banner.getComponent(0);
        label.setFont(F_PLAIN);
        label.setForeground(success ? SUCCESS_FG : ERROR_FG);
        label.setText(text);
        banner.setVisible(true);
        banner.revalidate();
    }

    public static JPanel tableCard(DefaultTableModel model) {
        JTable table = table(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1, true));
        sp.setPreferredSize(new Dimension(0, Math.min(Math.max(table.getRowCount(), 4), 9) * 36 + 44));
        sp.getViewport().setBackground(CARD_BG);

        RoundedPanel wrap = new RoundedPanel(10, CARD_BG);
        wrap.setLayout(new BorderLayout());
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(F_PLAIN);
        table.setRowHeight(36);
        table.setGridColor(new Color(235, 238, 244));
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_MAIN);
        table.setSelectionBackground(ADM_LIGHT);
        table.setSelectionForeground(TEXT_MAIN);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(F_LABEL);
        header.setBackground(new Color(248, 246, 255));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focused, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(selected ? ADM_LIGHT : (row % 2 == 0 ? CARD_BG : new Color(250, 249, 254)));
                String s = value == null ? "" : value.toString();
                if ("confirmed".equalsIgnoreCase(s) || "Available".equalsIgnoreCase(s)) setForeground(SUCCESS_FG);
                else if ("cancelled".equalsIgnoreCase(s) || "Full".equalsIgnoreCase(s)) setForeground(ERROR_FG);
                else setForeground(TEXT_MAIN);
                return this;
            }
        });
        return table;
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;

        public RoundedPanel(int radius, Color bg) {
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
    }
}
