package view;

import java.util.List;
import model.payment.Payment;


public class PaymentView {

    public void showMenu() {

        System.out.println("\n------ PAYMENT MANAGEMENT ------");
        System.out.println("1. Pay an order");
        System.out.println("2. Refund a payment");
        System.out.println("3. Show all payments");
        System.out.println("4. Search payment by order");
        System.out.println("5. Total revenue");
        System.out.println("6. Exit");

        System.out.println("Enter your choice: ");
    }

    public void showMethods() {
        System.out.println("Payment method: 1. Cash  2. Card ");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showPayment(Payment payment) {

        System.out.println("Payment ID: " + payment.getPaymentId());
        System.out.println("Order ID: " + payment.getOrderId());
        System.out.println("Amount: " + payment.getAmount() + " DZD");
        System.out.println("Method: " + payment.getMethod());
        System.out.println("Status: " + payment.getStatus());
        System.out.println("Date: " + payment.getDate().withNano(0));
    }

    public void showAllPayments(List<Payment> payments) {

        if (payments.isEmpty()) {
            System.out.println("No payments");
            return;
        }

        for (Payment p : payments) {

            showPayment(p);

            System.out.println("-------------");
        }
    }

    public void showReceipt(Payment payment, String client, int change) {

        System.out.println("\n------ RECEIPT ------");
        System.out.println("Payment ID : " + payment.getPaymentId());
        System.out.println("Order ID   : " + payment.getOrderId() + " (" + payment.getOrderType() + ")");
        System.out.println("Client     : " + client);
        System.out.println("Method     : " + payment.getMethod());
        System.out.println("Total      : " + payment.getAmount() + " DZD");
        if (change > 0) {
            System.out.println("Change     : " + change + " DZD");
        }
        System.out.println("Date       : " + payment.getDate().withNano(0));
        System.out.println("-----------------------------");
    }
}
