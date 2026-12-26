package view;

import model.order.*;

public class KitchenView implements OrderObserver {
    @Override
    public void onStatusChanged(Order order) {
        if (order.getStatus().equals(OrderStatus.PREPARING)) {
            System.out.println("[Kitchen] is preparing the  order #" + order.getId());
        }else if (order.getStatus().equals(OrderStatus.READY)) {
            System.out.println("[Waiter] Order #" + order.getId() + " is ready come get it");
        }else if (order.getStatus().equals(OrderStatus.CANCELLED)) {
            System.out.println("[Kitchen] the order #" + order.getId() + " is cancelled"
            );
        }
    }
}
