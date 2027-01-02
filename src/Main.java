import controller.OrderController;
import controller.reports.ReportController;
import model.reports.DailyReportStrategy;
import model.reports.ReportManager;
import view.KitchenView;
import view.OrderView;
import view.reports.ReportView;

public class Main {

    public static void main(String[] args) {

        // Orders
        OrderController orderController = new OrderController();
        KitchenView kitchen = new KitchenView();
        orderController.register(kitchen);
        OrderView orderView = new OrderView(orderController);

        // Reports
        ReportView reportView = new ReportView();
        ReportController reportController = new ReportController(reportView);

        System.out.println("--- GENERATION DU RAPPORT (STRATEGIE) ---");
        reportController.setStrategy(new DailyReportStrategy());
        reportController.generateAndDisplayReport();

        System.out.println("\n--- SIMULATION DES COMMANDES (OBSERVATEUR) ---");
        ReportManager manager = ReportManager.getInstance();
        manager.onOrderCompleted(2500.0);
        manager.onOrderCompleted(1200.50);

        System.out.println("\nTotaux accumulés par l'Observateur :");
        System.out.println("Revenu total calculé : " + manager.getTotalRevenu() + " DA");
        System.out.println("Commandes enregistrées : " + manager.getTotalCommandes());

        // Start the application
        orderView.run();
    }
}