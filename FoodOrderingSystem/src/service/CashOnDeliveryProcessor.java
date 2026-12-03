package service;

import interfaces.PaymentProcessor;
import model.Payment;

// Implements only PaymentProcessor (ISP): there is nothing to refund before
// delivery, so this class is not forced to implement Refundable.
public class CashOnDeliveryProcessor implements PaymentProcessor {

    @Override
    public boolean processPayment(Payment payment) {
        payment.setStatus("Pay on Delivery");
        return true;
    }

    @Override
    public String getMethodName() {
        return "COD";
    }
}
