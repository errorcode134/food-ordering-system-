package service;

import interfaces.PaymentProcessor;
import interfaces.Refundable;
import model.Cart;
import model.Order;
import model.Payment;
import model.PromoCode;

// SRP: this class has ONE job - storing orders and running checkout, search,
// cancellation and order statistics. The menu lives in MenuService and the
// payment rules live in the PaymentProcessor classes.
//
// DIP: this high-level class depends on the PaymentProcessor INTERFACE, not on
// a concrete payment class. The processor is injected through the constructor
// (dependency injection) instead of being created with "new" inside checkout,
// which is what Assignment 4 did with its if/else on the method name (OCP).
public class OrderService {
    private Order[] orders;
    private int orderCount;
    private PaymentProcessor paymentProcessor; // interface type, not concrete

    // Dependency injection: the caller decides which payment method is used.
    public OrderService(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
        orders = new Order[100];
        orderCount = 0;
    }

    public PaymentProcessor getPaymentProcessor() { return paymentProcessor; }

    // Lets the GUI switch the injected processor when the user picks a
    // different payment method in the combo box.
    public void setPaymentProcessor(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    // Checkout: validates, applies the promo, creates the order and lets the
    // INJECTED processor handle the payment polymorphically - there is no
    // if/else or switch on the payment method name here any more (OCP).
    // Returns null and sets no state when checkout fails.
    public Order checkout(Cart cart, PromoCode promo, String address) {
        if (cart == null || cart.getItemCount() == 0) return null;
        if (address == null || address.trim().isEmpty()) return null;

        double total = cart.calculateTotal();
        if (promo != null && promo.validateCode()) total = promo.applyDiscount(total);

        String orderID = "ORD-" + (orderCount + 1);
        Payment payment = new Payment("PAY-" + orderID, total, paymentProcessor.getMethodName());
        Order order = new Order(orderID, total, address.trim(), cart.getItemCount(), payment);

        if (!paymentProcessor.processPayment(payment)) return null; // payment failed

        order.confirmOrder();
        if (orderCount < orders.length) {
            orders[orderCount] = order;
            orderCount++;
        }
        return order;
    }

    public Order searchOrder(String orderID) {
        if (orderID == null) return null;
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].getOrderID().equalsIgnoreCase(orderID.trim())) return orders[i];
        }
        return null;
    }

    // Cancels an order. When the payment was already taken and the processor
    // supports refunds (Refundable - ISP), the money is refunded as well.
    public boolean cancelOrder(String orderID) {
        Order order = searchOrder(orderID);
        if (order == null) return false;
        if (!order.cancelOrder()) return false;
        if (paymentProcessor instanceof Refundable) {
            ((Refundable) paymentProcessor).refundPayment(order.getPayment());
        }
        return true;
    }

    public Order[] getOrders() { return orders; }
    public int getOrderCount() { return orderCount; }

    public double calculateTotalSales() {
        double total = 0;
        for (int i = 0; i < orderCount; i++) {
            if (!orders[i].getOrderStatus().equals("Cancelled")) {
                total += orders[i].getTotalAmount();
            }
        }
        return total;
    }

    public double calculateAverageOrderValue() {
        if (orderCount == 0) return 0;
        double total = 0;
        for (int i = 0; i < orderCount; i++) total += orders[i].getTotalAmount();
        return total / orderCount;
    }

    // Preloaded sample orders so the Orders screen is not empty in the demo.
    public void preloadSampleOrders() {
        Payment p1 = new Payment("PAY-ORD-1", 1650, "Online");
        p1.setStatus("Paid");
        Order o1 = new Order("ORD-1", 1650, "Hostel Block A, Room 12", 2, p1);
        o1.setOrderStatus("Delivered");

        Payment p2 = new Payment("PAY-ORD-2", 350, "COD");
        p2.setStatus("Pay on Delivery");
        Order o2 = new Order("ORD-2", 350, "Main Library Gate", 1, p2);
        o2.setOrderStatus("Preparing");

        Payment p3 = new Payment("PAY-ORD-3", 700, "Wallet");
        p3.setStatus("Paid via Wallet");
        Order o3 = new Order("ORD-3", 700, "Engineering Department", 2, p3);
        o3.setOrderStatus("Received");

        orders[0] = o1;
        orders[1] = o2;
        orders[2] = o3;
        orderCount = 3;
    }
}
