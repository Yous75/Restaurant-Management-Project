package model.delivery;
import  model.customer.Customer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.order.Order;
import model.order.OrderStatus;

public class DeliveryModel {
    private List<Delivery> deliveries = new ArrayList<>();
    private List<DeliveryPerson> deliveryPeople = new ArrayList<>();
    private int nextDeliveryId = 1;

    public Delivery createDelivery(Order order, Customer customer) {
        if (order == null || customer == null) {
            return null;
        }

        if (findDeliveryByOrderId(order.getId()) != null) {
            return findDeliveryByOrderId(order.getId());
        }

        Delivery delivery = new Delivery(nextDeliveryId, order, customer);
        nextDeliveryId++;
        deliveries.add(delivery);
        return delivery;
    }

    public Delivery findDeliveryById(int id) {
        for (Delivery delivery : deliveries) {
            if (delivery.getDeliveryId() == id) {
                return delivery;
            }
        }
        return null;
    }

    public Delivery findDeliveryByOrderId(int orderId) {
        for (Delivery delivery : deliveries) {
            if (delivery.getOrder().getId() == orderId) {
                return delivery;
            }
        }
        return null;
    }

    public List<Delivery> getAllDeliveries() {
        return Collections.unmodifiableList(deliveries);
    }

    public boolean addDeliveryPerson(DeliveryPerson person) {
        if (person == null || findDeliveryPersonById(person.getId()) != null) {
            return false;
        }
        deliveryPeople.add(person);
        return true;
    }

    public DeliveryPerson findDeliveryPersonById(int id) {
        for (DeliveryPerson person : deliveryPeople) {
            if (person.getId() == id) {
                return person;
            }
        }
        return null;
    }

    public List<DeliveryPerson> getAllDeliveryPeople() {
        return Collections.unmodifiableList(deliveryPeople);
    }

    public boolean assignDeliveryPerson(int deliveryId, int personId) {
        Delivery delivery = findDeliveryById(deliveryId);
        DeliveryPerson person = findDeliveryPersonById(personId);

        if (delivery == null || person == null) {
            return false;
        }

        if (delivery.getStatus() != DeliveryStatus.PENDING || !person.isAvailable()) {
            return false;
        }

        delivery.setDeliveryPerson(person);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        person.setAvailable(false);
        return true;
    }

    public boolean changeDeliveryStatus(int deliveryId, DeliveryStatus newStatus) {
        Delivery delivery = findDeliveryById(deliveryId);

        if (delivery == null || newStatus == null) {
            return false;
        }

        DeliveryStatus oldStatus = delivery.getStatus();
        boolean allowed = false;

        if (oldStatus == DeliveryStatus.ASSIGNED &&
                (newStatus == DeliveryStatus.PICKED_UP || newStatus == DeliveryStatus.CANCELLED)) {
            allowed = true;
        } else if (oldStatus == DeliveryStatus.PICKED_UP &&
                newStatus == DeliveryStatus.ON_THE_WAY) {
            allowed = true;
        } else if (oldStatus == DeliveryStatus.ON_THE_WAY &&
                newStatus == DeliveryStatus.DELIVERED) {
            allowed = true;
        }

        if (!allowed) {
            return false;
        }

        delivery.setStatus(newStatus);

        if (newStatus == DeliveryStatus.ON_THE_WAY) {
            delivery.getOrder().setStatus(OrderStatus.ON_THE_WAY);
        } else if (newStatus == DeliveryStatus.DELIVERED) {
            delivery.getOrder().setStatus(OrderStatus.DELIVERED);
        }

        if (newStatus == DeliveryStatus.DELIVERED || newStatus == DeliveryStatus.CANCELLED) {
            if (delivery.getDeliveryPerson() != null) {
                delivery.getDeliveryPerson().setAvailable(true);
            }
        }

        return true;
    }
}
