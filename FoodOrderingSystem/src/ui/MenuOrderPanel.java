package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Cart;
import model.MenuItem;
import model.Order;
import model.PromoCode;
import service.CashOnDeliveryProcessor;
import service.MenuService;
import service.OnlinePaymentProcessor;
import service.OrderService;
import service.WalletPaymentProcessor;

// Menu & Order screen (data entry). This class only collects input and shows
// results; all real work (menu storage, checkout, payment) is done by the
// service classes - SRP applied to the UI.
public class MenuOrderPanel extends JPanel {
    private MenuService menuService;
    private OrderService orderService;
    private Cart cart;
    private PromoCode appliedPromo;

    private DefaultTableModel menuTableModel;
    private JTable menuTable;
    private JTextField searchField;
    private JTextField quantityField;
    private JTextArea cartArea;
    private JLabel totalLabel;
    private JTextField promoField;
    private JTextField addressField;
    private JComboBox<String> paymentCombo;
    private OrdersPanel ordersPanel; // refreshed after an order is placed

    public MenuOrderPanel(MenuService menuService, OrderService orderService) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.cart = new Cart("CART-01");
        this.appliedPromo = null;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);

        // ---- Header ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.BACKGROUND);
        header.setBorder(new EmptyBorder(18, 22, 6, 22));
        JPanel lines = new JPanel(new BorderLayout());
        lines.setBackground(UiStyle.BACKGROUND);
        lines.add(UiStyle.label("Menu & Order", UiStyle.TITLE, UiStyle.INK), BorderLayout.NORTH);
        lines.add(UiStyle.label("Browse the menu, build your cart, and check out in seconds.",
                UiStyle.SMALL, UiStyle.MUTED), BorderLayout.SOUTH);
        header.add(lines, BorderLayout.WEST);
        header.add(UiStyle.label("OPEN NOW",
                new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12),
                new java.awt.Color(34, 150, 80)), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(UiStyle.BACKGROUND);
        body.setBorder(new EmptyBorder(10, 22, 18, 22));

        // ---- Left: search + menu card ----
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setBackground(UiStyle.BACKGROUND);
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UiStyle.BACKGROUND);
        searchField = UiStyle.field("", 20);
        searchPanel.add(searchField);
        JButton searchButton = UiStyle.accentButton("Search");
        searchPanel.add(searchButton);
        JButton showAllButton = UiStyle.ghostButton("Show All");
        searchPanel.add(showAllButton);
        left.add(searchPanel, BorderLayout.NORTH);

        JPanel menuCard = UiStyle.card();
        menuCard.setLayout(new BorderLayout());
        String[] columns = {"Item ID", "Name", "Category", "Price (Rs.)", "Available"};
        menuTable = UiStyle.styledTable(columns);
        menuTableModel = (DefaultTableModel) menuTable.getModel();
        menuCard.add(UiStyle.scroll(menuTable), BorderLayout.CENTER);
        left.add(menuCard, BorderLayout.CENTER);
        loadMenuTable(menuService.getMenu(), menuService.getMenuCount());
        body.add(left, BorderLayout.CENTER);

        // ---- Right: cart card ----
        JPanel cartCard = UiStyle.card();
        cartCard.setLayout(new BorderLayout(0, 10));
        cartCard.setPreferredSize(new Dimension(330, 0));

        JPanel cartTop = new JPanel(new BorderLayout());
        cartTop.setBackground(UiStyle.CARD);
        cartTop.add(UiStyle.label("Your cart", UiStyle.HEADING, UiStyle.INK), BorderLayout.WEST);
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        qtyPanel.setBackground(UiStyle.CARD);
        qtyPanel.add(UiStyle.label("Qty", UiStyle.BODY, UiStyle.MUTED));
        quantityField = UiStyle.field("1", 3);
        qtyPanel.add(quantityField);
        cartTop.add(qtyPanel, BorderLayout.EAST);
        cartCard.add(cartTop, BorderLayout.NORTH);

        cartArea = new JTextArea(9, 26);
        cartArea.setEditable(false);
        cartArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        cartArea.setBackground(new java.awt.Color(252, 250, 247));
        cartArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        cartCard.add(UiStyle.scroll(cartArea), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(7, 1, 0, 7));
        form.setBackground(UiStyle.CARD);
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setBackground(UiStyle.CARD);
        totalRow.add(UiStyle.label("Total", new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14),
                UiStyle.INK), BorderLayout.WEST);
        totalLabel = UiStyle.label("Rs. 0.0", new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16),
                UiStyle.ACCENT_DARK);
        totalRow.add(totalLabel, BorderLayout.EAST);
        form.add(totalRow);
        promoField = UiStyle.field("", 16);
        form.add(promoField);
        JButton promoButton = UiStyle.accentButton("Apply Promo");
        form.add(promoButton);
        addressField = UiStyle.field("", 16);
        form.add(addressField);
        paymentCombo = new JComboBox<>(new String[]{"Online", "COD", "Wallet"});
        paymentCombo.setFont(UiStyle.BODY);
        paymentCombo.setBackground(java.awt.Color.WHITE);
        form.add(paymentCombo);
        JButton orderButton = UiStyle.accentButton("Place Order");
        form.add(orderButton);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setBackground(UiStyle.CARD);
        JButton addButton = UiStyle.ghostButton("Add to Cart");
        row.add(addButton);
        JButton clearButton = UiStyle.ghostButton("Clear Cart");
        row.add(clearButton);
        form.add(row);
        cartCard.add(form, BorderLayout.SOUTH);
        body.add(cartCard, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);
        refreshCartArea();

        // ---- Button actions (ActionListener) ----
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = searchField.getText().trim();
                if (keyword.isEmpty()) {
                    loadMenuTable(menuService.getMenu(), menuService.getMenuCount());
                } else {
                    MenuItem[] found = menuService.searchMenu(keyword);
                    loadMenuTable(found, found.length);
                    if (found.length == 0) {
                        JOptionPane.showMessageDialog(MenuOrderPanel.this,
                                "No menu items match '" + keyword + "'.",
                                "Search", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        showAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadMenuTable(menuService.getMenu(), menuService.getMenuCount());
            }
        });

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = menuTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Please select a menu item first.", "Add to Cart",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int quantity;
                try {
                    quantity = Integer.parseInt(quantityField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Quantity must be a whole number.", "Invalid Quantity",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Quantity must be at least 1.", "Invalid Quantity",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String itemID = (String) menuTableModel.getValueAt(row, 0);
                MenuItem item = menuService.findById(itemID);
                int added = cart.addItem(item, quantity);
                if (added == 0) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "This item is unavailable or the cart is full.",
                            "Add to Cart", JOptionPane.WARNING_MESSAGE);
                } else {
                    refreshCartArea();
                }
            }
        });

        promoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String code = promoField.getText().trim();
                if (code.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Enter a promo code first (try SAVE10).", "Promo Code",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (code.equalsIgnoreCase("SAVE10")) {
                    appliedPromo = new PromoCode("SAVE10", 0.10, "31-12-2026");
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Promo applied: 10% discount at checkout.", "Promo Code",
                            JOptionPane.INFORMATION_MESSAGE);
                } else if (code.equalsIgnoreCase("STUDENT20")) {
                    appliedPromo = new PromoCode("STUDENT20", 0.20, "31-12-2026");
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Promo applied: 20% discount at checkout.", "Promo Code",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    appliedPromo = null;
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Invalid promo code: " + code, "Promo Code",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        orderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cart.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Your cart is empty. Add at least one item before placing an order.",
                            "Place Order", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String address = addressField.getText().trim();
                if (address.isEmpty()) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Please enter a delivery address.", "Place Order",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                // Inject the processor that matches the chosen method (DIP):
                // OrderService only ever sees the PaymentProcessor interface.
                String method = (String) paymentCombo.getSelectedItem();
                if (method.equals("Online")) {
                    orderService.setPaymentProcessor(new OnlinePaymentProcessor());
                } else if (method.equals("Wallet")) {
                    orderService.setPaymentProcessor(new WalletPaymentProcessor());
                } else {
                    orderService.setPaymentProcessor(new CashOnDeliveryProcessor());
                }
                Order order = orderService.checkout(cart, appliedPromo, address);
                if (order == null) {
                    JOptionPane.showMessageDialog(MenuOrderPanel.this,
                            "Payment failed. The order was not placed.", "Place Order",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                JOptionPane.showMessageDialog(MenuOrderPanel.this,
                        "Order placed successfully!\nOrder ID: " + order.getOrderID()
                        + "\nFinal amount: Rs. " + order.getTotalAmount()
                        + "\nPayment: " + order.getPayment().getMethod()
                        + " (" + order.getPayment().getStatus() + ")",
                        "Order Placed", JOptionPane.INFORMATION_MESSAGE);
                cart = new Cart("CART-" + (orderService.getOrderCount() + 1));
                appliedPromo = null;
                promoField.setText("");
                addressField.setText("");
                refreshCartArea();
                if (ordersPanel != null) ordersPanel.refreshOrders();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cart.clear();
                refreshCartArea();
            }
        });
    }

    public void setOrdersPanel(OrdersPanel ordersPanel) {
        this.ordersPanel = ordersPanel;
    }

    private void loadMenuTable(MenuItem[] items, int count) {
        menuTableModel.setRowCount(0);
        for (int i = 0; i < count; i++) {
            MenuItem m = items[i];
            if (m != null) {
                menuTableModel.addRow(new Object[]{m.getItemID(), m.getItemName(),
                        m.getCategory(), m.getPrice(), m.checkAvailability() ? "Yes" : "No"});
            }
        }
    }

    private void refreshCartArea() {
        StringBuilder sb = new StringBuilder();
        if (cart.getItemCount() == 0) {
            sb.append("Your cart is empty.");
        } else {
            MenuItem[] items = cart.getItems();
            for (int i = 0; i < cart.getItemCount(); i++) {
                sb.append(i + 1).append(". ").append(items[i].getItemName())
                  .append(" - Rs. ").append(items[i].getPrice()).append("\n");
            }
        }
        cartArea.setText(sb.toString());
        totalLabel.setText("Rs. " + cart.calculateTotal());
    }
}
