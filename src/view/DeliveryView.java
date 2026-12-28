package view;
import java.util.List;
import model.delivery.Delivery;
import model.delivery.DeliveryPerson;

public class DeliveryView {

    public void showMenu() {
        System.out.println("\\n===== DELIVERY MANAGEMENT =====");
        System.out.println("1. Show all deliveries");
        System.out.println("2. Search delivery");
        System.out.println("3. Add delivery person");
        System.out.println("4. Show delivery people");
        System.out.println("5. Assign delivery person");
        System.out.println("6. Change delivery status");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showDelivery(Delivery delivery) {
        System.out.println("Delivery ID: " + delivery.getDeliveryId());
        System.out.println("Order ID: " + delivery.getOrder().getId());
        System.out.println("Customer: " + delivery.getCustomer().getName());
        System.out.println("Address: " + delivery.getCustomer().getAddress());
        System.out.println("Status: " + delivery.getStatus());

        if (delivery.getDeliveryPerson() == null) {
            System.out.println("Delivery person: Not assigned");
        } else {
            System.out.println("Delivery person: " + delivery.getDeliveryPerson().getName());
        }
        System.out.println("-----------------------------");
    }

    public void showAllDeliveries(List<Delivery> deliveries) {
        if (deliveries.isEmpty()) {
            showMessage("There are no deliveries yet.");
            return;
        }

        for (Delivery delivery : deliveries) {
            showDelivery(delivery);
        }
    }

    public void showDeliveryPeople(List<DeliveryPerson> people) {
        if (people.isEmpty()) {
            showMessage("There are no delivery people registered.");
            return;
        }

        for (DeliveryPerson person : people) {
            System.out.println("ID: " + person.getId());
            System.out.println("Name: " + person.getName());
            System.out.println("Phone: " + person.getPhone());
            System.out.println("Availability: " +
                    (person.isAvailable() ? "Available" : "Busy"));
            System.out.println("-----------------------------");
        }
    }
}
