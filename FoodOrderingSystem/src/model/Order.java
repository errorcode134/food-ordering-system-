package model;

import interfaces.StatusUpdatable;

public class Order implements StatusUpdatable {
    private String orderID;
    private String orderStatus;
    private double totalAmount;
    private String deliveryAddress;
    private int itemCount;
    private Payment payment; // composition: an Order has a Payment

    // DIP (model level): the Payment is passed in by the caller instead of the
    // Order hard-coding how a payment is created and processed internally.
    public Order(String orderID, double totalAmount, String deliveryAddress,
                 int itemCount, Payment payment) {
        this.orderID = orderID;
        this.totalAmount = totalAmount;
        this.deliveryAddress = deliveryAddress;
        this.itemCount = itemCount;
        this.orderStatus = "Received";
        this.payment = payment;
    }

    public String getOrderID() { return orderID; }
    public void setOrderID(String orderID) { this.orderID = orderID; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }

    public void confirmOrder() {
        orderStatus = "Confirmed";
    }

    // Returns true when the cancellation was allowed, so the GUI can show the
    // correct message (Assignment 4 only printed to the console).
    public boolean cancelOrder() {
        if (orderStatus.equals("Received") || orderStatus.equals("Confirmed")) {
            orderStatus = "Cancelled";
            return true;
        }
        return false;
    }

    @Override
    public void updateStatus(String status) {
        orderStatus = status;
    }
}
