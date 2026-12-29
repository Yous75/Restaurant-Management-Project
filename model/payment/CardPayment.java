package model.payment;

public class CardPayment implements PaymentStrategy {
    private final String number;

    public CardPayment(String number) {
        this.number = number.replaceAll("\\s", "");
    }

    private boolean luhnOk() {  // not necessary in our version, but I wanted to make it as realistic as possible 
        int sum = 0;
        boolean doubleIt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int d = number.charAt(i) - '0';
            if (doubleIt) {
                d = d * 2;
                if (d > 9) d = d - 9;
            }
            sum = sum + d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    @Override
    public PaymentResult pay(int amount) {
        if (!number.matches("\\d{16}") || !luhnOk()) {
            return new PaymentResult(false, "Invalid card number!", 0);
        }
        return new PaymentResult(true, "Card ****" + number.substring(12) + " charged.", 0);
    }

    @Override
    public String getName() { return "CARD"; }
}
