package interfaces;

import model.Payment;

// OCP + DIP: checkout code depends on this interface, never on a concrete
// payment class. A new payment method is added by writing a new class that
// implements this interface - no existing class has to change.
// ISP: this interface contains only the one operation every payment method
// supports. Refunds live in the separate Refundable interface.
public interface PaymentProcessor {
    boolean processPayment(Payment payment);
    String getMethodName();
}
