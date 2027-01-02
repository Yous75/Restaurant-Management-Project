package model;

import model.menu.*;
import model.order.Order;
import model.payment.Payment;
import java.util.*;

public class Datastore {
    private static final Datastore INSTANCE = new Datastore();/** Singleton instance */
    private final Menu menu = Menu.getmenu();/** Shared menu instance */
    private final Map<Integer, Order> orders = new LinkedHashMap<>();/** Stores all orders */
    private final List<Payment> payments = new ArrayList<>();/** Stores all payments */
    private int nextOrderId = 1;
    private Datastore() {/** Private constructor prevents external instantiation */

        /**Temporary menu data*/
        /** Add categories only if they don't already exist*/

        DishType food = menu.search_type("Food");
        if (food == null) {
            food = new DishType("Food");
            menu.new_type(food);
        }
        DishType drinks = menu.search_type("Drinks");
        if (drinks == null) {
            drinks = new DishType("Drinks");
            menu.new_type(drinks);
        }
        /**Add sample dishes if they don't already exist*/
        if (menu.search_dish(1) == null) {
            menu.new_dish(new MenuDish(1, "Pizza", 800, "Delicious pizza"), "Food");
        }
        if (menu.search_dish(2) == null) {
            menu.new_dish(new MenuDish(2, "Burger", 600, "Fresh burger"), "Food");
        }
        if (menu.search_dish(3) == null) {
            menu.new_dish(new MenuDish(3, "Juice", 250, "Fresh juice"), "Drinks");
        }
    }
    /** Returns the singleton instance */
    public static Datastore getInstance() {
        return INSTANCE;
    }
    /** Returns the shared menu */
    public Menu getMenu() {
        return menu;
    }
    /** Generates the next order ID */
    public int nextOrderId() {
        return nextOrderId++;
    }
    /** Saves an order */
    public void save(Order order) {
        orders.put(order.getId(), order);
    }
    /** Finds an order using its ID */
    public Order find(int id) {
        return orders.get(id);
    }
    /** Returns all orders */
    public Collection<Order> getOrders() {
        return Collections.unmodifiableCollection(orders.values());
    }
    /** Saves a payment */
    public void savePayment(Payment payment) {
        payments.add(payment);
    }
    /** Returns all payments */
    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
