package model.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.menu.MenuDish;

public class Order {

    private final int id;
    private final String type;
    private final int number;
    private final PricingStrategy pricing;
    private final List<OrderLine> lines = new ArrayList<>();
    private final List<OrderObserver> observers = new ArrayList<>();
    private String status = OrderStatus.NEW;

    public Order(int id, String type, int number, PricingStrategy pricing) {  /**constructor*/
        this.id = id;
        this.type = type;
        this.number = number;
        this.pricing = pricing;
    }

    public void addItem(MenuDish item, int qty) {  /**to add a new dish in the list */
        if (!status.equals(OrderStatus.NEW)) {
            throw new IllegalStateException("Order can no longer be changed");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be above 0");
        }
        for (OrderLine line : lines) {  /**if the dish already exists then we just increase the quantity*/
            if (line.getItem() == item) {
                line.increase(qty);
                return;
            }
        }
        lines.add(new OrderLine(item, qty)); /**if it doesn't already exist then we add a new line*/
    }

    public void removeLine(int index) {  /**remove a dish*/
        if (!status.equals(OrderStatus.NEW)) {
            throw new IllegalStateException("Order can no longer be changed");
        }
        if (index < 0 || index >= lines.size()) {
            throw new IllegalArgumentException("No such line");
        }
        lines.remove(index);
    }

    public int getTotal() {  /**calculate the general total */
        double sum = 0.0;
        for (OrderLine line : lines) {
            sum=sum+ line.getSubtotal();
        }
        return pricing.apply((int) Math.round(sum));
    }

    public void addObserver(OrderObserver observer) { /**to add a new observer*/
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void setStatus(String next) {
        if ((next.equals(OrderStatus.ON_THE_WAY) || next.equals(OrderStatus.DELIVERED)) && !type.equals(OrderType.DELIVERY)) { /** Check whether the new status is compatible with the order type*/
            throw new IllegalStateException("This status is only for delivery orders");
        }
        if (next.equals(OrderStatus.SERVED) && type.equals(OrderType.DELIVERY)) {
            throw new IllegalStateException("Delivery orders cannot be served");
        }
        if (!OrderStatus.ShiftState(status, next)) {/** Check whether the transition is allowed*/
            throw new IllegalStateException("Cannot go from " + status + " to " + next);
        }
        if (next.equals(OrderStatus.PREPARING) && lines.isEmpty()) {
            throw new IllegalStateException("The order is empty");
        }
        status = next;
        for (OrderObserver observer : observers) {
            observer.onStatusChanged(this);
        }
    }

    public int getId() { /**get the order's id*/
        return id;
    }
    public String getType() { /**get the order's type */
        return type;
    }
    public int getReferenceId() {/**return the customer's id or table number*/
        return number;
    }
    public String getStatus() { /**return the status of the order*/
        return status;
    }
    public List<OrderLine> getLines() { /**return the dish lines of the order*/
        return Collections.unmodifiableList(lines);
    }
}



