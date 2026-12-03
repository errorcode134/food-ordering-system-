package service;

import interfaces.PaymentProcessor;
import interfaces.Refundable;
import model.Payment;

// Implements two small interfaces (ISP): it can process a payment and it can
// refund one, because an online payment can genuinely be reversed.
public class OnlinePaymentProcessor implements PaymentProcessor, Refundable {

    @Override
    public boolean processPayment(Payment payment) {
        if (payment.getAmount() > 0) {
            payment.setStatus("Paid");
            return true;
        }
        payment.setStatus("Failed");
        return false;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        if (payment.getStatus().equals("Paid")) {
            payment.setStatus("Refunded");
            return true;
        }
        return false;
    }

    @Override
    public String getMethodName() {
        return "Online";
    }
}
