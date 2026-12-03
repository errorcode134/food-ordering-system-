package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import model.User;
import service.MenuService;
import service.OrderService;

// The single main window. It owns no business logic: it only assembles the
// three screens and the menu bar. The tabs sit on the left like a modern
// sidebar; colours and fonts come from UiStyle / UIManager defaults.
public class MainFrame extends JFrame {

    public MainFrame(MenuService menuService, OrderService orderService, User[] users) {
        super("Food Ordering System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 620);
        setLocationRelativeTo(null);

        // Sidebar-style tab colours (standard Swing styling only).
        UIManager.put("TabbedPane.background", UiStyle.SIDEBAR);
        UIManager.put("TabbedPane.foreground", new Color(205, 205, 212));
        UIManager.put("TabbedPane.selected", UiStyle.BACKGROUND);
        UIManager.put("TabbedPane.contentAreaColor", UiStyle.BACKGROUND);
        UIManager.put("TabbedPane.focus", UiStyle.BACKGROUND);

        // ---- Menu bar ----
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Food Ordering System\nFinal Project - SOLID Refactoring & Java Swing GUI\n"
                        + "Use the tabs to browse the menu, place orders and track or cancel them.",
                        "About", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);


        // ---- Three screens as tabs (left sidebar style) ----
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.setBackground(UiStyle.SIDEBAR);
        tabs.setForeground(new Color(205, 205, 212));

        OrdersPanel ordersPanel = new OrdersPanel(orderService);
        MenuOrderPanel menuOrderPanel = new MenuOrderPanel(menuService, orderService);
        menuOrderPanel.setOrdersPanel(ordersPanel);

        tabs.addTab("   Home   ", new HomePanel(users));
        tabs.addTab("   Menu & Order   ", menuOrderPanel);
        tabs.addTab("   Orders   ", ordersPanel);

        // The selected tab is painted light, so its text must be dark; the
        // unselected tabs sit on the dark sidebar and keep light text.
        tabs.addChangeListener(e -> updateTabColors(tabs));
        updateTabColors(tabs);
        add(tabs);
    }

    private void updateTabColors(JTabbedPane tabs) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (i == tabs.getSelectedIndex()) {
                tabs.setForegroundAt(i, UiStyle.INK);
            } else {
                tabs.setForegroundAt(i, new Color(205, 205, 212));
            }
        }
    }
}
