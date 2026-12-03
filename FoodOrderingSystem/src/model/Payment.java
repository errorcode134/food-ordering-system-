package model;

// SRP: in Assignment 4 this class stored payment data AND processed payments
// (processOnlinePayment / processCOD / refundPayment). Processing now lives in
// the service-layer PaymentProcessor classes; Payment is only the data record.
public class Payment {
    private String paymentID;
    private double amount;
    private String method;
    private String status;

    public Payment(String paymentID, double amount, String method) {
        this.paymentID = paymentID;
        this.amount = amount;
        this.method = method;
        this.status = "Pending";
    }

    public String getPaymentID() { return paymentID; }
    public void setPaymentID(String paymentID) { this.paymentID = paymentID; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
