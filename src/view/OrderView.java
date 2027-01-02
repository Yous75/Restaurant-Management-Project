package view;

import controller.OrderController;
import model.menu.MenuDish;
import model.order.*;
import util.Input;

import java.util.*;
import java.util.function.BiPredicate;

public class OrderView {
    private final OrderController controller;
    private BiPredicate<String, Integer> referenceCheck = (type, ref) -> true;

    public OrderView(OrderController controller) { /**constructor*/
        this.controller = controller;
    }
    public void setReferenceCheck(BiPredicate<String, Integer> check) {
        this.referenceCheck = check;
    }

    public void run() {
        while (true) { /**displays the menu until the user decides to exit */
            System.out.println("Welcome to our restaurant dear client ! \n");
            System.out.println("Please enter the operation you desire to execute : ");
            System.out.println("\n1.New 2.Add dish 3.Remove line 4.Change status 5.List 0.Exit");
            try {
                switch (askInt("Choice")) {
                    case 0:
                        return;
                    case 1:
                        create();
                        break;
                    case 2:
                        add();
                        break;
                    case 3:
                        controller.removeLine(
                                askInt("Order id"),
                                askInt("Line number")
                        );
                        break;
                    case 4:
                        controller.changeStatus(
                                askInt("Order id"),
                                choose(OrderStatus.values())
                        );
                        break;
                    case 5:
                        list();
                        break;
                    default:
                        System.out.println("Unknown choice, please choose a number from the displayed menu earlier.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());

            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void create() {/**creating a new order*/
        String type = choose(OrderType.values());
        int ref;
        if (type.equals(OrderType.DINE_IN)) {
            ref=askInt("Table number");
        } else {
            ref=askInt("Customer id");
        }
        if (!referenceCheck.test(type, ref)) {
            throw new IllegalArgumentException("No such table or customer");
        }
        int answer = askInt("Happy hour? 1=yes 0=no");
        if (answer != 0 && answer != 1) {
            throw new IllegalArgumentException("Enter 1 for yes or 0 for no");
        }
        boolean happy = answer == 1;
        Order order = controller.create(type, ref, happy);
        System.out.println("Created order #" + order.getId()
        );
    }

    private void add() {
        int id = askInt("Order id");
        List<MenuDish> items = controller.menuItems();
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getname() + " " + items.get(i).getprice_dish() + " DZD");
        }
        controller.addItem(id, askInt("Dish"), askInt("Quantity"));
        System.out.println("Item added successfully");
    }

    private void list() {/**displaying all orders*/
        if (controller.orders().isEmpty()) {
            System.out.println("No orders");
            return;
        }
        for (Order o : controller.orders()) {
            System.out.println("#" + o.getId() + " " + o.getType() + " (ref " + o.getReferenceId() + ")" + " " + o.getStatus() + " total " + o.getTotal() + " DZD");
            int n = 1;
            for (OrderLine l : o.getLines()) {
                System.out.println("   " + n++ + ". " + l.getQuantity() + " x " + l.getItem().getname());
            }
        }
    }

    private <T> T choose(T[] values) { /**generic method for choosing an option*/
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i]);
        }
        int n = askInt("Pick");
        if (n < 1 || n > values.length) {
            throw new IllegalArgumentException("Invalid option");
        }
        return values[n - 1];
    }

    private int askInt(String label) {/**reading an integer from the user*/
        System.out.print(label + ": ");
        return Integer.parseInt(Input.line());
    }
}
