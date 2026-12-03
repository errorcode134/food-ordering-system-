package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Order;
import service.OrderService;

// Orders screen (view / search / cancel). Only displays data and forwards
// actions to OrderService - it contains no business logic itself.
public class OrdersPanel extends JPanel {
    private OrderService orderService;
    private DefaultTableModel orderTableModel;
    private JTable orderTable;
    private JTextField searchField;
    private JLabel statsLabel;

    public OrdersPanel(OrderService orderService) {
        this.orderService = orderService;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.BACKGROUND);
        header.setBorder(new EmptyBorder(18, 22, 6, 22));
        JPanel lines = new JPanel(new BorderLayout());
        lines.setBackground(UiStyle.BACKGROUND);
        lines.add(UiStyle.label("Orders", UiStyle.TITLE, UiStyle.INK), BorderLayout.NORTH);
        lines.add(UiStyle.label("Track, manage, and review every order.",
                UiStyle.SMALL, UiStyle.MUTED), BorderLayout.SOUTH);
        header.add(lines, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UiStyle.BACKGROUND);
        body.setBorder(new EmptyBorder(10, 22, 18, 22));

        // Top: track / search an order
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setBackground(UiStyle.BACKGROUND);
        searchField = UiStyle.field("", 16);
        searchField.setText("");
        top.add(searchField);
        JButton trackButton = UiStyle.accentButton("Track Order");
        top.add(trackButton);
        JButton refreshButton = UiStyle.ghostButton("Refresh");
        top.add(refreshButton);
        body.add(top, BorderLayout.NORTH);

        // Centre: all orders in a card
        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout());
        String[] columns = {"Order ID", "Items", "Amount (Rs.)", "Status",
                "Payment Method", "Payment Status", "Delivery Address"};
        orderTable = UiStyle.styledTable(columns);
        orderTableModel = (DefaultTableModel) orderTable.getModel();
        card.add(UiStyle.scroll(orderTable), BorderLayout.CENTER);
        body.add(card, BorderLayout.CENTER);

        // Bottom: cancel + statistics
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UiStyle.BACKGROUND);
        JButton cancelButton = UiStyle.ghostButton("Cancel Selected Order");
        bottom.add(cancelButton, BorderLayout.WEST);
        statsLabel = UiStyle.label("", UiStyle.BOLD, UiStyle.MUTED);
        bottom.add(statsLabel, BorderLayout.EAST);
        body.add(bottom, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        refreshOrders();

        trackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = searchField.getText().trim();
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Enter an order ID to track (for example ORD-1).",
                            "Track Order", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Order order = orderService.searchOrder(id);
                if (order == null) {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Order not found: " + id, "Track Order",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Order: " + order.getOrderID()
                            + "\nStatus: " + order.getOrderStatus()
                            + "\nAmount: Rs. " + order.getTotalAmount()
                            + "\nPayment: " + order.getPayment().getMethod()
                            + " (" + order.getPayment().getStatus() + ")"
                            + "\nDeliver to: " + order.getDeliveryAddress(),
                            "Track Order", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshOrders();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = orderTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Select an order in the table first.", "Cancel Order",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String id = (String) orderTableModel.getValueAt(row, 0);
                if (orderService.cancelOrder(id)) {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Order " + id + " has been cancelled.", "Cancel Order",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(OrdersPanel.this,
                            "Order " + id + " can no longer be cancelled "
                            + "(it is delivered, already cancelled, or being delivered).",
                            "Cancel Order", JOptionPane.ERROR_MESSAGE);
                }
                refreshOrders();
            }
        });
    }

    // Reloads the table and the statistics line from the service.
    public void refreshOrders() {
        orderTableModel.setRowCount(0);
        Order[] orders = orderService.getOrders();
        for (int i = 0; i < orderService.getOrderCount(); i++) {
            Order o = orders[i];
            orderTableModel.addRow(new Object[]{o.getOrderID(), o.getItemCount(),
                    o.getTotalAmount(), o.getOrderStatus(), o.getPayment().getMethod(),
                    o.getPayment().getStatus(), o.getDeliveryAddress()});
        }
        statsLabel.setText("Orders: " + orderService.getOrderCount()
                + "    |    Total sales: Rs. " + orderService.calculateTotalSales()
                + "    |    Average order: Rs. "
                + String.format("%.2f", orderService.calculateAverageOrderValue()));
    }
}
