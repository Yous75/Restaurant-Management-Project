
import java.util.ArrayList;
import java.util.List;



public class CustomerModel {

    List<Customer> customers = new ArrayList<>();

    public boolean addCustomer(Customer customer){
        if (findCustomerById(customer.getCustomerid()) != null) {
            return false;
        }

        customers.add(customer);
        return true;

    }

    public Customer findCustomerById(int id) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getCustomerid() == id) {
                return customers.get(i);
            }
        }

        return null;

    }

    public boolean deleteCustomer(int id) {
        Customer customer = findCustomerById(id);

        if (customer== null) {
            return false;
        }

        customers.remove(customer);
        return true;
    }
    public boolean updateCustomer(int id, int newId, int phone,
                                  String name, String address) {

        Customer customer = findCustomerById(id);

        if (customer== null) {
            return false;
        }
        // is the new id equals the old id of the same table ? and is the new id already exists ?
        if (newId != id && findCustomerById(newId) != null) {
            return false;
        }

        customer.setCustomerid(newId);
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setName(name);

        return true;
    }


    public List<Customer>  getAllCustomers() {
        return customers;
    }


}
