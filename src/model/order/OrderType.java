package model.order;

public class OrderType {

    public static final String DINE_IN = "Dine_In";
    public static final String TAKEAWAY = "Take_Away";
    public static final String DELIVERY = "Delivery";

    public static String[] values() {
        return new String[] {DINE_IN, TAKEAWAY, DELIVERY};
    }
}

