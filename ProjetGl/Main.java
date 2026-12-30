import controller.reports.ReportController;
import model.reports.DailyReportStrategy;
import model.reports.ReportManager;
import view.reports.ReportView;

public class Main {
    public static void main(String[] args) {
    	
        ReportView view = new ReportView();
        ReportController controller = new ReportController(view);

        
        System.out.println("--- GENERATION DU RAPPORT (STRATEGIE) ---");
        controller.setStrategy(new DailyReportStrategy());
        controller.generateAndDisplayReport();

        
        System.out.println("\n--- SIMULATION DES COMMANDES (OBSERVATEUR) ---");
        ReportManager manager = ReportManager.getInstance();
        manager.onOrderCompleted(2500.0);
        manager.onOrderCompleted(1200.50);

        System.out.println("\nTotaux accumulés par l'Observateur :");
        System.out.println("Revenu total calculé : " + manager.getTotalRevenu() + " DA");
        System.out.println("Commandes enregistrées : " + manager.getTotalCommandes());
    }
}