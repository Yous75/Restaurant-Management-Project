package controller;

import model.menu.Datastore;
import model.menu.Menu;
import model.menu.MenuDish;
import model.order.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class OrderController {
    private final Datastore store = Datastore.getInstance();
    private final List<OrderObserver> observers = new ArrayList<>();

    public void register(OrderObserver observer) { /**registering an observer for future orders*/
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public Order create(String type, int referenceId, boolean happyHour) {/**creating a new order*/
        PricingStrategy pricing;
        if (happyHour) {
            pricing = new HappyHourPricing();
        } else {
            pricing = new NormalPricing();
        }
        Order order = new Order(store.nextOrderId(), type, referenceId, pricing);
        for (OrderObserver observer : observers) {/**attach registered observers to the new order*/
            order.addObserver(observer);
        }
        store.save(order);/**saving the order*/
        return order;
    }

    public List<MenuDish> menuItems() {/**returning all menu items*/
        return Menu.getmenu().getalldishes();
    }

    public void addItem(int orderId, int itemNumber, int quantity) { /**adding an item to the order*/
        List<MenuDish> items = menuItems();
        if (itemNumber < 1 || itemNumber > items.size()) {
            throw new IllegalArgumentException("No such dish");
        }
        get(orderId).addItem(items.get(itemNumber - 1), quantity);
    }

    public void removeLine(int orderId, int lineNumber) { /**removing an order line*/
        get(orderId).removeLine(lineNumber - 1);
    }

    public void changeStatus(int orderId, String status) {/**changing the order's status*/
        get(orderId).setStatus(status);
    }

    public Collection<Order> orders() { /**returning all orders*/
        return store.getOrders();
    }

    private Order get(int id) {/**finding an order by its id*/
        Order order = store.find(id);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        return order;
    }
}
