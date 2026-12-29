package model.payment;

import java.time.LocalDateTime;
import model.order.OrderType;


public class Payment {
    private static int counter = 1;
    private final int paymentId;
    private final int orderId;
    private final String orderType;   
    private final int referenceId;    
    private final int amount;
    private final String method;
    private PaymentStatus status;
    private final LocalDateTime date;

    public Payment(int orderId, String orderType, int referenceId, int amount, String method) { 
        this.paymentId = counter++;
        this.orderId = orderId;
        this.orderType = orderType;
        this.referenceId = referenceId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PAID;
        this.date = LocalDateTime.now();
    }

    public int getPaymentId() { return paymentId; }
    public int getOrderId() { return orderId; }
    public String getOrderType() { return orderType; }
    public int getAmount() { return amount; }
    public String getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getDate() { return date; }
    public void setStatus(PaymentStatus status) { this.status = status; }
   
    public int getTableId() {
        return orderType.equals(OrderType.DINE_IN) ? referenceId : 0;
    }
    
    public int getCustomerid() {
        return orderType.equals(OrderType.DINE_IN) ? 0 : referenceId;
    }
}
