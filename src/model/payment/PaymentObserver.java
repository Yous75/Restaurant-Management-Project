package model.payment;

public interface PaymentObserver {
    void paymentChanged(Payment payment);
}
