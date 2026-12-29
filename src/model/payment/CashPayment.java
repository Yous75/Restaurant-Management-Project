package model.payment;

public class CashPayment implements PaymentStrategy {
    private final int given;

    public CashPayment(int given) {
        this.given = given;
    }

    @Override
    public PaymentResult pay(int amount) {
        if (given < amount) {
            return new PaymentResult(false, "Not enough cash!", 0);
        }
        return new PaymentResult(true, "Cash accepted.", given - amount);
    }

    @Override
    public String getName() { return "CASH"; }
}
