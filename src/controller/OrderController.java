package controller;

import model.Datastore;
import model.menu.MenuDish;
import model.order.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class OrderController {
    private final Datastore store = Datastore.getInstance();
    private final List<OrderObserver> observers = new ArrayList<>();
    /** Registering an observer for future orders */
    public void register(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    /** Creating a new order */
    public Order create(String type, int referenceId, boolean happyHour) {
        PricingStrategy pricing;
        if (happyHour) {
            pricing = new HappyHourPricing();
        } else {
            pricing = new NormalPricing();
        }
        Order order = new Order(
                store.nextOrderId(),
                type,
                referenceId,
                pricing
        );
        /**Attach registered observers to the new order*/
        for (OrderObserver observer : observers) {
            order.addObserver(observer);
        }
        /**Save the order in Datastore*/
        store.save(order);
        return order;
    }
    /** Returning all menu dishes */
    public List<MenuDish> menuItems() {
        return store.getMenu().getalldishes();
    }
    /** Adding an item to an order */
    public void addItem(int orderId, int itemNumber, int quantity) {
        List<MenuDish> items = menuItems();
        if (itemNumber < 1 || itemNumber > items.size()) {
            throw new IllegalArgumentException("No such dish");
        }
        get(orderId).addItem(items.get(itemNumber - 1), quantity);
    }
    /** Removing an order line */
    public void removeLine(int orderId, int lineNumber) {
        get(orderId).removeLine(lineNumber - 1);
    }
    /** Changing the order status */
    public void changeStatus(int orderId, String status) {
        if (status.equals(OrderStatus.PAID)) {
            throw new IllegalStateException("Use the payment menu to pay an order");
        }
        if (status.equals(OrderStatus.ON_THE_WAY) || status.equals(OrderStatus.DELIVERED)) {
            throw new IllegalStateException("Use the delivery menu for this status");
        }
        get(orderId).setStatus(status);
    }
    /** Returning all orders */
    public Collection<Order> orders() {
        return store.getOrders();
    }
    /** Finding an order by its ID */
    private Order get(int id) {
        Order order = store.find(id);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        return order;
    }
}

