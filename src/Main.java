import controller.*;
import controller.reports.ReportController;
import model.customer.Customer;
import model.customer.CustomerModel;
import model.delivery.DeliveryModel;
import model.delivery.DeliveryOrderObserver;
import model.menu.Total;
import model.menu.moy_price;
import model.order.OrderStatus;
import model.order.OrderType;
import model.payment.PaymentModel;
import model.payment.PaymentStatus;
import model.reports.DailyReportStrategy;
import model.reports.ReportManager;
import model.table.TableModel;
import model.table.TableStatus;
import util.Input;
import view.*;
import view.reports.ReportView;

public class Main {

    public static void main(String[] args) {
        // Customers and tables
        CustomerModel customerModel = new CustomerModel();
        CustomerController customers = new CustomerController(customerModel, new CustomerView());

        TableModel tableModel = new TableModel();
        TableView tableView = new TableView();
        tableModel.addObserver(tableView);
        TableController tables = new TableController(tableModel, tableView);

        // Deliveries
        DeliveryModel deliveryModel = new DeliveryModel();
        DeliveryController deliveries = new DeliveryController(deliveryModel, new DeliveryView());

        // Orders (observers must be registered before orders are created)
        OrderController orderController = new OrderController();
        orderController.register(new KitchenView());
        orderController.register(new DeliveryOrderObserver(deliveryModel, customerModel));
        orderController.register(order -> {
            if (order.getType().equals(OrderType.DINE_IN)
                    && order.getStatus().equals(OrderStatus.PREPARING)) {
                tableModel.changeTableStatus(order.getReferenceId(), TableStatus.OCCUPIED);
            }
        });
        OrderView orders = new OrderView(orderController);
        orders.setReferenceCheck((type, ref) -> type.equals(OrderType.DINE_IN)
                ? tableModel.findTableById(ref) != null
                : customerModel.findCustomerById(ref) != null);

        // Reports
        ReportController reports = new ReportController(new ReportView());
        reports.setStrategy(new DailyReportStrategy());

        // Payments
        PaymentModel paymentModel = new PaymentModel();
        paymentModel.addObserver(p -> {
            if (p.getStatus() == PaymentStatus.PAID) {
                ReportManager.getInstance().onOrderCompleted(p.getAmount());
                if (p.getTableId() != 0) {
                    tableModel.changeTableStatus(p.getTableId(), TableStatus.AVAILABLE);
                }
            }
        });
        PaymentController payments = new PaymentController(paymentModel, new PaymentView());
        payments.setCustomerNamer(id -> {
            Customer c = customerModel.findCustomerById(id);
            return (c == null) ? null : c.getName();
        });

        Menu_C menu = new Menu_C();

        int choice;
        do {
            System.out.println("\n------- MAIN MENU -------");
            System.out.println("1. Customers");
            System.out.println("2. Tables");
            System.out.println("3. Orders");
            System.out.println("4. Deliveries");
            System.out.println("5. Payments");
            System.out.println("6. Dishes menu");
            System.out.println("7. Daily report");
            System.out.println("0. Exit");
            choice = Input.readInt("Choice: ");

            switch (choice) {
                case 1: customers.start(); break;
                case 2: tables.start(); break;
                case 3: orders.run(); break;
                case 4: deliveries.start(); break;
                case 5: payments.start(); break;
                case 6:
                    menu.displayMenu();
                    System.out.print("Total of all dishes. ");
                    menu.calculatePrice(new Total());
                    System.out.print("Average dish. ");
                    menu.calculatePrice(new moy_price());
                    break;
                case 7: reports.generateAndDisplayReport(); break;
                case 0: System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }
}
