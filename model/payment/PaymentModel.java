package model.payment;

import java.util.ArrayList;
import java.util.List;

import model.menu.Datastore;
import model.order.Order;
import model.order.OrderStatus;


public class PaymentModel {
    private final Datastore store = Datastore.getInstance();
    private final List<PaymentObserver> observers = new ArrayList<>();
    private PaymentStrategy strategy;     
    private Payment lastPayment;


    public void setStrategy(PaymentStrategy strategy) { 
        this.strategy = strategy;
    }
    
    public String checkPayable(Order order) {
        if (order == null) {
            return "Order not found!";
        }
        String status = order.getStatus();
        if (status.equals(OrderStatus.PAID)) {
            return "This order is already paid!";
        }
        if (status.equals(OrderStatus.CANCELLED)) {
            return "This order is cancelled!";
        }
        if (!status.equals(OrderStatus.SERVED)) {      // the Orders module only allows SERVED -> PAID
            return "The order must be served before payment (status: " + status + ")!";
        }
        if (order.getTotal() <= 0) {
            return "Total is 0!";
        }
        return null;
    }

    public PaymentResult pay(Order order) {
        if (strategy == null) {
            return new PaymentResult(false, "No payment method chosen!", 0);
        }
        String problem = checkPayable(order);
        if (problem != null) {
            return new PaymentResult(false, problem, 0);
        }
        int total = order.getTotal();            

        PaymentResult result = strategy.pay(total);

        if (result.isSuccess()) {
            Payment payment = new Payment(order.getId(), order.getType(),
                    order.getReferenceId(), total, strategy.getName());
            store.savePayment(payment);
            lastPayment = payment;
            order.setStatus(OrderStatus.PAID);       
            notifyObservers(payment);
        }
        return result;
    }

    public Payment refund(int paymentId) {
        Payment payment = findPaymentById(paymentId);
        if (payment == null || payment.getStatus() != PaymentStatus.PAID) {
            return null;
        }
        payment.setStatus(PaymentStatus.REFUNDED);
        notifyObservers(payment);
        return payment;
    }

   
    public Order findOrder(int id) { 
        return store.find(id);
    }

    public Payment findPaymentById(int id) {
        for (Payment p : store.getPayments()) {
            if (p.getPaymentId() == id) {
                return p;
            }
        }
        return null;
    }

    public Payment findPaymentByOrder(int orderId) {
        for (Payment p : store.getPayments()) {
            if (p.getOrderId() == orderId && p.getStatus() == PaymentStatus.PAID) {
                return p;
            }
        }
        return null;
    }

    public List<Payment> getAllPayments() { return store.getPayments(); }

    public Payment getLastPayment() { return lastPayment; }

   
    public int totalRevenue() {
        int sum = 0;
        for (Payment p : store.getPayments()) {
            if (p.getStatus() == PaymentStatus.PAID) {
                sum = sum + p.getAmount();
            }
        }
        return sum;
    }

    public void addObserver(PaymentObserver o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    public void deleteObserver(PaymentObserver o) {
        observers.remove(o);
    }

    public void notifyObservers(Payment payment) {
        for (PaymentObserver o : observers) {
            o.paymentChanged(payment);
        }
    }

    public List<Order> getServedOrders() {
        List<Order> result = new ArrayList<>();
        for (Order o : store.getOrders()) {
            if (o.getStatus().equals(OrderStatus.SERVED)) result.add(o);
    }
    return result;
}
}
