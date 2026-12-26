package model.order;

public interface OrderObserver { /**the method we use to keep track of the status changes*/
    void onStatusChanged(Order order);
}
