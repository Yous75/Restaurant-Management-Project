package model.order;

public interface PricingStrategy { /**the method to calculate the subtotal*/
    int apply(int subtotal);

}
