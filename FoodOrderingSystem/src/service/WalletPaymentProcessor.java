package service;

import interfaces.PaymentProcessor;
import interfaces.Refundable;
import model.Payment;

// OCP PROOF: this payment method (mobile wallet, e.g. JazzCash / Easypaisa)
// was added AFTER the refactoring by creating this one new class only.
// OrderService, the GUI checkout code and the other processors were not
// modified at all - the new method works through the PaymentProcessor
// interface (runtime polymorphism).
public class WalletPaymentProcessor implements PaymentProcessor, Refundable {

    @Override
    public boolean processPayment(Payment payment) {
        if (payment.getAmount() > 0) {
            payment.setStatus("Paid via Wallet");
            return true;
        }
        payment.setStatus("Failed");
        return false;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        if (payment.getStatus().equals("Paid via Wallet")) {
            payment.setStatus("Refunded to Wallet");
            return true;
        }
        return false;
    }

    @Override
    public String getMethodName() {
        return "Wallet";
    }
}
