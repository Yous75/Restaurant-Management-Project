package view;

import model.customer.Customer;

import java.util.ArrayList;
import java.util.List;


public class CustomerView {

    public void showMenu() {

        System.out.println("\n===== CUSTOMER MANAGEMENT =====");
        System.out.println("1. Add Customer");
        System.out.println("2. Show All Customers");
        System.out.println("3. Search Customer");
        System.out.println("4. Delete Customer");
        System.out.println("5. Exit");

        System.out.println("Enter your choice: ");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showCustomer(Customer customer) {

        System.out.println("ID: " + customer.getCustomerid());
        System.out.println("Name: " + customer.getName());
        System.out.println("Phone: " + customer.getphone());
        System.out.println(("Address : " + customer.getAddress()));
    }

    public void showAllCustomers(List<Customer> customers) {

        for (Customer c : customers) {

            showCustomer(c);

            System.out.println("-------------");
        }
    }

}
