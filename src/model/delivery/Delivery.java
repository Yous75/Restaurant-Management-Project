
package model.delivery;
import model.customer.Customer;
import model.order.Order;

public class Delivery {
    private int deliveryId;
    private Order order;
    private Customer customer;
    private DeliveryPerson deliveryPerson;
    private DeliveryStatus status;

    public Delivery(int deliveryId, Order order, Customer customer) {
        this.deliveryId = deliveryId;
        this.order = order;
        this.customer = customer;
        this.deliveryPerson = null;
        this.status = DeliveryStatus.PENDING;
    }

    public int getDeliveryId() {
        return deliveryId;
    }

    public Order getOrder() {
        return order;
    }

    public Customer getCustomer() {
        return customer;
    }

    public DeliveryPerson getDeliveryPerson() {
        return deliveryPerson;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setDeliveryPerson(DeliveryPerson deliveryPerson) {
        this.deliveryPerson = deliveryPerson;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }
}
