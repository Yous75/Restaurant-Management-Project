import controller.CustomerController;
import controller.PaymentController;
import controller.TableController;

import model.customer.Customer;
import model.customer.CustomerModel;
import model.table.TableModel;
import model.table.TableStatus;
import model.payment.PaymentModel;
import model.payment.PaymentStatus;

import view.CustomerView;
import view.PaymentView;
import view.TableView;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        CustomerModel customerModel = new CustomerModel();
        CustomerView customerView = new CustomerView();
        CustomerController customerController = new CustomerController(customerModel, customerView);

        TableModel tableModel = new TableModel();
        TableView tableView = new TableView();

        tableModel.addObserver(tableView);

        TableController tableController = new TableController(tableModel, tableView);

        PaymentModel paymentModel = new PaymentModel();
        PaymentView paymentView = new PaymentView();
        
        paymentModel.addObserver(p -> {
            if (p.getStatus() == PaymentStatus.PAID && p.getTableId() != 0) {
                tableModel.changeTableStatus(p.getTableId(), TableStatus.AVAILABLE);
            }
        });
        
        PaymentController paymentController = new PaymentController(paymentModel, paymentView);
        
        paymentController.setCustomerNamer(id -> {
            Customer c = customerModel.findCustomerById(id);
            return (c == null) ? null : c.getName();
        });
                
        int choice;

        do {
            System.out.println("\n------- MAIN MENU -------");
            System.out.println("1. Customer Management");
            System.out.println("2. Table Management");
            System.out.println("3. Payment Management"); 
            System.out.println("4. Exit");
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
                    paymentController.start();
                    break;

                    
                case 4:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);
    }
}
