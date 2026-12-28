package controller;
import java.util.Scanner;
import model.delivery.*;
import view.DeliveryView;

public class DeliveryController {
    private DeliveryModel model;
    private DeliveryView view;
    private Scanner sc;

    public DeliveryController(DeliveryModel model, DeliveryView view) {
        this.model = model;
        this.view = view;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        int choice;

        do {
            view.showMenu();
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    view.showAllDeliveries(model.getAllDeliveries());
                    break;
                case 2:
                    searchDelivery();
                    break;
                case 3:
                    addDeliveryPerson();
                    break;
                case 4:
                    view.showDeliveryPeople(model.getAllDeliveryPeople());
                    break;
                case 5:
                    assignDeliveryPerson();
                    break;
                case 6:
                    changeDeliveryStatus();
                    break;
                case 7:
                    view.showMessage("Leaving Delivery Management.");
                    break;
                default:
                    view.showMessage("Invalid choice!");
            }
        } while (choice != 7);
    }

    private void searchDelivery() {
        System.out.print("Enter delivery ID: ");
        int id = sc.nextInt();

        Delivery delivery = model.findDeliveryById(id);

        if (delivery == null) {
            view.showMessage("Delivery not found!");
        } else {
            view.showDelivery(delivery);
        }
    }

    private void addDeliveryPerson() {
        System.out.print("Enter delivery person ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter phone: ");
        String phone = sc.nextLine();

        DeliveryPerson person = new DeliveryPerson(id, name, phone);

        if (model.addDeliveryPerson(person)) {
            view.showMessage("Delivery person added successfully!");
        } else {
            view.showMessage("Could not add delivery person. Check the ID.");
        }
    }

    private void assignDeliveryPerson() {
        System.out.print("Enter delivery ID: ");
        int deliveryId = sc.nextInt();

        System.out.print("Enter delivery person ID: ");
        int personId = sc.nextInt();

        if (model.assignDeliveryPerson(deliveryId, personId)) {
            view.showMessage("Delivery person assigned successfully!");
        } else {
            view.showMessage("Assignment failed. Check the IDs, delivery status and availability.");
        }
    }

    private void changeDeliveryStatus() {
        System.out.print("Enter delivery ID: ");
        int deliveryId = sc.nextInt();

        System.out.println("Choose the new status:");
        System.out.println("1. Picked up");
        System.out.println("2. On the way");
        System.out.println("3. Delivered");
        System.out.println("4. Cancelled");
        System.out.print("Your choice: ");

        int choice = sc.nextInt();
        DeliveryStatus newStatus;

        switch (choice) {
            case 1:
                newStatus = DeliveryStatus.PICKED_UP;
                break;
            case 2:
                newStatus = DeliveryStatus.ON_THE_WAY;
                break;
            case 3:
                newStatus = DeliveryStatus.DELIVERED;
                break;
            case 4:
                newStatus = DeliveryStatus.CANCELLED;
                break;
            default:
                view.showMessage("Invalid status choice!");
                return;
        }

        if (model.changeDeliveryStatus(deliveryId, newStatus)) {
            view.showMessage("Delivery status updated successfully!");
        } else {
            view.showMessage("Status change not allowed. Check the current delivery status.");
        }
    }
}
