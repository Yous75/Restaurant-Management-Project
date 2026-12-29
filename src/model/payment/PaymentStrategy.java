package model.payment;


public interface PaymentStrategy {
    PaymentResult pay(int amount);  
    String getName();         
}
