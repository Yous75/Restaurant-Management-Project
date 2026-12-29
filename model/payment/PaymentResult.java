package model.payment;


public class PaymentResult {
    private final boolean success;
    private final String message;
    private final int change;

    public PaymentResult(boolean success, String message, int change) { 
        this.success = success;
        this.message = message;
        this.change = change;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getChange() { return change; }
}
