package controller;

import util.Input;

import model.customer.Customer;
import model.customer.CustomerModel;
import view.CustomerView;


public class CustomerController {
    private CustomerModel model;
    private CustomerView view;

    public CustomerController(CustomerModel model,CustomerView view){
        this.view=view;
        this.model=model;
    }

    public void start() {

        int choice;

        do {

            view.showMenu();

            choice = Input.readInt("");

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
        int id = Input.readInt("");

        System.out.print("Enter customer name: ");
        String name = Input.line();



        System.out.print("Enter customer address: ");
        String address = Input.line();

        System.out.println("Enter customer phone :");
        String phone = Input.line();

        Customer customer = new Customer(id,name,address,phone);

        view.showMessage(model.addCustomer(customer)
                ? "Customer added successfully!" : "A customer with this ID already exists!");

    }

    public void showAllCustomers() {
        System.out.println("<<<<LIST OF CUSTOMERS>>>>");

        view.showAllCustomers(model.getAllCustomers());
    }
    public void searchCustomer() {
        System.out.println("Enter customer id :");
        int id = Input.readInt("");

        Customer customer = model.findCustomerById(id);

        if (customer != null) {

            view.showCustomer(customer);

        } else {

            view.showMessage("customer not found!");
        }
    }

    public void deleteCustomer() {
        System.out.println("Enter customer id :");
        int id = Input.readInt("");

        Customer customer = model.findCustomerById(id);

        if (customer != null) {

            model.deleteCustomer(id);

            view.showMessage("Customer deleted successfully!");

        } else {

            view.showMessage("Customer not found!");
        }
    }
}
