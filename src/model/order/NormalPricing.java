package model.order;

public class NormalPricing implements PricingStrategy {
    @Override
    public int apply(int subtotal) {/**ther's no discount so we return the normal subtotal*/
        return subtotal;
    }
}
