package model.menu;

import model.order.Order;
import model.payment.Payment;

import java.util.*;


public class Datastore {
    private static final Datastore INSTANCE = new Datastore();
    private final DishType menu = new DishType("Menu");
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private int nextOrderId = 1;
    private final List<Payment> payments = new ArrayList<>();  


    private Datastore() {
        DishType pizza = new DishType("Pizza");
        pizza.add_dish(new MenuDish(1, "Pizza Margherita", 500, "Sauce tomate, mozzarella, olives, origan"));
        pizza.add_dish(new MenuDish(2, "Pizza Poulet", 600, "Sauce tomate, poulet, fromage, champignons, olives"));
        pizza.add_dish(new MenuDish(3, "Pizza Thon", 700, "Sauce tomate, thon, fromage, olives, oignons"));
        pizza.add_dish(new MenuDish(4, "Pizza Viande", 800, "Sauce tomate, viande hachee, fromage, poivrons, olives"));
        pizza.add_dish(new MenuDish(5, "Pizza 3 Fromages", 900, "Sauce tomate, mozzarella, cheddar, camembert, olives"));

        DishType sandwichs = new DishType("Tacos");
        sandwichs.add_dish(new MenuDish(6, "Tacos Poulet", 550, "Poulet, cheddar, sauce fromagere, frites"));
        sandwichs.add_dish(new MenuDish(7, "Tacos Viande", 600, "Viande hachee, cheddar, sauce fromagere, frites"));
        sandwichs.add_dish(new MenuDish(8, "Tacos Crispy", 650, "Poulet crispy, cheddar, camembert, sauce fromagere, frites"));
        sandwichs.add_dish(new MenuDish(9, "Tacos Mixte", 700, "Poulet, viande hachee, cheddar, camembert, sauce fromagere, frites"));

        DishType drinks = new DishType("Drinks");
        drinks.add_dish(new MenuDish(10, "Hamoud ", 120, " Cola "));
        drinks.add_dish(new MenuDish(11, "Selecto", 120, " "));
        drinks.add_dish(new MenuDish(12, "Jus Ifrui", 80, " Orange "));
        drinks.add_dish(new MenuDish(13, "Eau mineral", 70, " Ifri "));

        menu.add_dish(pizza);
        menu.add_dish(sandwichs);
        menu.add_dish(drinks);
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
