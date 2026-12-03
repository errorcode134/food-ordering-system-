package ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.User;

// Home screen: welcome header plus the system users in a card. The Role
// column is filled by calling getRole() on User references, so each row
// shows runtime polymorphism (Customer / Chef / DeliveryRider / Admin).
public class HomePanel extends JPanel {
    private DefaultTableModel userTableModel;

    public HomePanel(User[] users) {
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.BACKGROUND);
        header.setBorder(new EmptyBorder(18, 22, 6, 22));
        JPanel lines = new JPanel(new BorderLayout());
        lines.setBackground(UiStyle.BACKGROUND);
        lines.add(UiStyle.label("Welcome back", UiStyle.TITLE, UiStyle.INK), BorderLayout.NORTH);
        lines.add(UiStyle.label("Food Ordering System - fresh, fast, and made to order.",
                UiStyle.SMALL, UiStyle.MUTED), BorderLayout.SOUTH);
        header.add(lines, BorderLayout.WEST);
        JLabel badge = UiStyle.label("OPEN NOW",
                new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12), new java.awt.Color(34, 150, 80));
        header.add(badge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Users card
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiStyle.BACKGROUND);
        body.setBorder(new EmptyBorder(10, 22, 18, 22));
        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 8));
        card.add(UiStyle.label("System users", UiStyle.HEADING, UiStyle.INK), BorderLayout.NORTH);
        String[] columns = {"User ID", "Name", "Role", "Email", "Phone"};
        JTable userTable = UiStyle.styledTable(columns);
        userTableModel = (DefaultTableModel) userTable.getModel();
        card.add(UiStyle.scroll(userTable), BorderLayout.CENTER);
        body.add(card, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        for (int i = 0; i < users.length; i++) {
            User u = users[i];
            userTableModel.addRow(new Object[]{u.getUserID(), u.getName(), u.getRole(),
                    u.getEmail(), u.getPhone()});
        }
    }
}
