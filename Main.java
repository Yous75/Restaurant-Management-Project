import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Customer MVC
        CustomerModel customerModel = new CustomerModel();
        CustomerView customerView = new CustomerView();
        CustomerController customerController = new CustomerController(customerModel, customerView);

        TableModel tableModel = new TableModel();
        TableView tableView = new TableView();

        tableModel.addObserver(tableView);

        TableController tableController = new TableController(tableModel, tableView);

        int choice;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Customer Management");
            System.out.println("2. Table Management");
            System.out.println("3. Exit");
            System.out.println("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    customerController.start();
                    break;

                case 2:
                    tableController.start();
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 3);
    }
}
