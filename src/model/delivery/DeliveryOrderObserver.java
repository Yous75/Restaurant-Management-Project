package model.delivery;
import model.customer.Customer;
import model.customer.CustomerModel;
import model.order.Order;
import model.order.OrderObserver;
import model.order.OrderStatus;
import model.order.OrderType;

public class DeliveryOrderObserver implements OrderObserver {
    private DeliveryModel deliveryModel;
    private CustomerModel customerModel;

    public DeliveryOrderObserver(DeliveryModel deliveryModel, CustomerModel customerModel) {
        this.deliveryModel = deliveryModel;
        this.customerModel = customerModel;
    }

    @Override
    public void onStatusChanged(Order order) {
        if (order.getType().equals(OrderType.DELIVERY)
                && order.getStatus().equals(OrderStatus.READY)) {

            Customer customer = customerModel.findCustomerById(order.getReferenceId());

            if (customer == null) {
                System.out.println("Delivery could not be created: customer not found.");
                return;
            }

            Delivery delivery = deliveryModel.createDelivery(order, customer);

            if (delivery != null) {
                System.out.println("A delivery has been created for order "
                        + order.getId() + ". Delivery ID: " + delivery.getDeliveryId());
            }
        }
    }
}
