package model;

import model.menu.*;
import model.order.Order;

import java.util.*;

public class Datastore {
    /**Singleton instance*/
    private static final Datastore INSTANCE = new Datastore();
    private final MenuCategory menu = new MenuCategory("Menu");
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextOrderId = 1;


    private Datastore() {/**Private constructor prevents external instantiation*/
        MenuCategory food = new MenuCategory("Food"); /**Temporary menu data*/
        food.add(new MenuItem("Pizza", 800));
        food.add(new MenuItem("Burger", 600));
        MenuCategory drinks = new MenuCategory("Drinks");
        drinks.add(new MenuItem("Juice", 250));
        menu.add(food);
        menu.add(drinks);
    }

    public static Datastore getInstance() {/**returns the singleton instance*/
        return INSTANCE;
    }

    public MenuCategory getMenu() { /**getter for menu*/
        return menu;
    }

    public int nextOrderId() { /**method to generate the next order'id*/
        return nextOrderId++;
    }

    public void save(Order order) { /**saving the order in the orders list*/
        orders.put(order.getId(), order);
    }

    public Order find(int id) { /**method to look for an order using its id*/
        return orders.get(id);
    }

    public Collection<Order> getOrders() { /**getting all the orders*/
        return Collections.unmodifiableCollection(orders.values());
    }
    private final java.util.List<model.payment.Payment> payments = new java.util.ArrayList<>();
    public void savePayment(model.payment.Payment payment) { payments.add(payment); }
    public java.util.List<model.payment.Payment> getPayments() { return payments; }
}
