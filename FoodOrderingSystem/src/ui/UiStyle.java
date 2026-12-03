package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

// Shared visual style for the GUI: a modern theme built only from the
// standard Swing components (colours, fonts, borders and table styling -
// no external libraries). Keeping the style in one class means every
// screen looks consistent and the theme can be changed in one place.
public class UiStyle {
    public static final Color SIDEBAR = new Color(24, 24, 32);
    public static final Color BACKGROUND = new Color(246, 246, 243);
    public static final Color CARD = Color.WHITE;
    public static final Color ACCENT = new Color(255, 107, 44);
    public static final Color ACCENT_DARK = new Color(230, 90, 30);
    public static final Color INK = new Color(28, 28, 34);
    public static final Color MUTED = new Color(120, 120, 130);
    public static final Color CARD_BORDER = new Color(228, 228, 224);
    public static final Color FIELD_BORDER = new Color(205, 205, 200);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // Primary action button (orange).
    public static JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Secondary action button (white with a thin border).
    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(INK);
        b.setFont(BODY);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 215, 210)),
                new EmptyBorder(7, 16, 7, 16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // A white "card" panel with a soft border and padding.
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static JTextField field(String text, int columns) {
        JTextField f = new JTextField(text, columns);
        f.setFont(BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    // A table with the shared modern styling: dark header, tall rows,
    // no gridlines, soft orange selection.
    public static JTable styledTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable t = new JTable(model);
        t.setFont(BODY);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(255, 235, 224));
        t.setSelectionForeground(INK);
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("SansSerif", Font.BOLD, 12));
        h.setBackground(new Color(38, 38, 48));
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 34));
        return t;
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }
}
