import controller.OrderController;
import view.KitchenView;
import view.OrderView;

public class Main {

    public static void main(String[] args) {

        // 1. Create the controller
        OrderController controller = new OrderController();

        // 2. Create and register the kitchen observer
        KitchenView kitchen = new KitchenView();
        controller.register(kitchen);

        // 3. Create the console view
        OrderView view = new OrderView(controller);

        // 4. Start the application
        view.run();
    }
}