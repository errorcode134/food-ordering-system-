package interfaces;

import model.Payment;

// ISP: only payment methods that can actually return money (online, wallet)
// implement this interface. Cash on Delivery is NOT forced to implement a
// refund method it cannot perform.
public interface Refundable {
    boolean refundPayment(Payment payment);
}
