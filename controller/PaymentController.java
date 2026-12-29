package controller;

import java.util.Scanner;
import java.util.function.Function;
import model.order.Order;
import model.payment.*;
import view.PaymentView;

public class PaymentController {
    private PaymentModel model;
    private PaymentView view;
    private Function<Integer, String> customerNamer = id -> null; 

    Scanner sc = new Scanner(System.in);

    public PaymentController(PaymentModel model, PaymentView view) {
        this.model = model;
        this.view = view;
    }

    public void setCustomerNamer(Function<Integer, String> namer) { 
        this.customerNamer = namer;
    }

    public void start() {

        int choice;

        do {
            view.showMenu();
            choice = readInt("");
            
            switch (choice) {

                case 1:
                    payOrder();
                    break;

                case 2:
                    refundPayment();
                    break;

                case 3:
                    view.showAllPayments(model.getAllPayments());
                    break;

                case 4:
                    searchPayment();
                    break;

                case 5:
                    view.showMessage("Total revenue: " + model.totalRevenue() + " DZD");
                    break;

                case 6:
                    view.showMessage("Goodbye!");
                    break;

                default:
                    view.showMessage("Invalid choice!");
            }

        } while (choice != 6);
    }

    public void payOrder() {
        Order order = model.findOrder(readInt("Enter order id: "));

        String problem = model.checkPayable(order);  
        if (problem != null) {
            view.showMessage(problem);
            return;
        }

        view.showMessage("Status: " + order.getStatus());
        view.showMessage("Total to pay: " + order.getTotal() + " DZD");
        view.showMethods();

        switch (readInt("Enter payment method: ")) {
            case 1:
                model.setStrategy(new CashPayment(readInt("Cash : ")));
                break;
            case 2:
                System.out.print("Enter card number : ");
                model.setStrategy(new CardPayment(sc.nextLine()));
                break;
            default:
                view.showMessage("Invalid method!");
                return;
        }

        PaymentResult result = model.pay(order);
        view.showMessage(result.getMessage());

        if (result.isSuccess()) {
            Payment payment = model.getLastPayment();
            view.showReceipt(payment, whoPaid(payment), result.getChange());
        }
    }

    public void refundPayment() {
        Payment payment = model.refund(readInt("Enter payment id: "));

        if (payment != null) {
            view.showMessage("Payment refunded successfully.");
        } else {
            view.showMessage("Payment not found or already refunded !");
        }
    }

    public void searchPayment() {
        Payment payment = model.findPaymentByOrder(readInt("Enter order ID: "));

        if (payment != null) {
            view.showPayment(payment);
        } else {
            view.showMessage("No payment found for this order!");
        }
    }
    
    public String whoPaid(Payment p) {
        if (p.getTableId() != 0) {
            return "Table " + p.getTableId();
        }
        String name = customerNamer.apply(p.getCustomerid());
        return (name == null) ? "Customer " + p.getCustomerid() : name;
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
