package controller;

import model.customer.Customer;
import model.customer.CustomerModel;
import view.CustomerView;

import java.util.Scanner;

public class CustomerController {
    private CustomerModel model;
    private CustomerView view;
    Scanner sc = new Scanner(System.in);

    public CustomerController(CustomerModel model,CustomerView view){
        this.view=view;
        this.model=model;
    }

    public void start() {

        int choice;

        do {

            view.showMenu();

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addCustomer();
                    break;

                case 2:
                    showAllCustomers();
                    break;

                case 3:
                    searchCustomer();
                    break;

                case 4:
                    deleteCustomer();
                    break;

                case 5:
                    view.showMessage("Goodbye!");
                    break;

                default:
                    view.showMessage("Invalid choice!");
            }

        } while (choice != 5);


    }

    public void addCustomer(){
        System.out.print("Enter customer ID: ");
        int id = sc.nextInt();

        sc.nextLine();
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();



        System.out.print("Enter customer address: ");
        String address = sc.nextLine();

        System.out.println("Enter customer phone :");
        int phone = sc.nextInt();

        Customer customer = new Customer(id,name,address,phone);

        model.addCustomer(customer);
        view.showMessage("Customer added successfully!");

    }

    public void showAllCustomers() {
        System.out.println("<<<<LIST OF CUSTOMERS>>>>");

        view.showAllCustomers(model.getAllCustomers());
    }
    public void searchCustomer() {
        System.out.println("Enter customer id :");
        int id = sc.nextInt();

        Customer customer = model.findCustomerById(id);

        if (customer != null) {

            view.showCustomer(customer);

        } else {

            view.showMessage("customer not found!");
        }
    }

    public void deleteCustomer() {
        System.out.println("Enter customer id :");
        int id = sc.nextInt();

        Customer customer = model.findCustomerById(id);

        if (customer != null) {

            model.deleteCustomer(id);

            view.showMessage("Customer deleted successfully!");

        } else {

            view.showMessage("Customer not found!");
        }
    }
}
