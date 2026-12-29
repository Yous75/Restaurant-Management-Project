package model;

import model.menu.*;
import model.order.Order;
import model.payment.Payment;

import java.util.*;

public class Datastore {
    private static final Datastore INSTANCE = new Datastore();
    private final MenuCategory menu = new MenuCategory("Menu");
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextOrderId = 1;
    private final List<Payment> payments = new ArrayList<>();  

    private Datastore() {
        MenuCategory pizza = new MenuCategory("Pizza"); 
        pizza.add(new MenuItem("Pizza Margrita", 500));
        pizza.add(new MenuItem("Pizza Poulet ", 600));
        pizza.add(new MenuItem("Pizza Thon ", 700));
        pizza.add(new MenuItem("Pizza Viande ", 800));
        pizza.add(new MenuItem("Pizza 3 Fromages ", 900));
        
        MenuCategory sandwichs = new MenuCategory("Tacos");
        sandwichs.add(new MenuItem("Tacos Poulet", 550));
        sandwichs.add(new MenuItem("Tacos Viande", 600));
        sandwichs.add(new MenuItem("Pizza Crispy", 650));
        sandwichs.add(new MenuItem("Pizza Mixte", 700));
        
        MenuCategory drinks = new MenuCategory("Drinks");
        drinks.add(new MenuItem("Hamoud Cola", 120));
        drinks.add(new MenuItem("Selecto ", 120));
        drinks.add(new MenuItem("Jus Ifrui Orange", 80));
        drinks.add(new MenuItem("Eau mineral", 70));
        menu.add(pizza);
        menu.add(sandwichs);
        menu.add(drinks);
    }

    public static Datastore getInstance() {
        return INSTANCE;
    }

    public MenuCategory getMenu() { 
        return menu;
    }

    public int nextOrderId() {
        return nextOrderId++;
    }

    public void save(Order order) { 
        orders.put(order.getId(), order);
    }

    public Order find(int id) {
        return orders.get(id);
    }

    public Collection<Order> getOrders() { 
        return Collections.unmodifiableCollection(orders.values());
    }

    public void savePayment(Payment payment) {
        payments.add(payment);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
