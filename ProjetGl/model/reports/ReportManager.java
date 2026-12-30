package model.reports;

public class ReportManager implements IOrderObserver {
    private static ReportManager instance;
    private IReportStrategy strategy;
    
    private double totalRevenu = 0.0;
    private int totalCommandes = 0;
    
    private ReportManager() {}
    
    public static ReportManager getInstance() {
        if (instance == null) {
            instance = new ReportManager();
        }
        return instance;
    }
    
    public void setStrategy(IReportStrategy strategy) {
        this.strategy = strategy;
    }
    
    public ReportData generateReport() {
        if (strategy == null) {
            throw new IllegalStateException("Aucune stratégie définie !");
        }
        return strategy.generateReport();
    }
    
    @Override
    public void onOrderCompleted(double amount) {
        this.totalRevenu += amount;
        this.totalCommandes++;
        System.out.println("[OBSERVATEUR] Rapport notifié : Nouvelle commande de " + amount + " DA");
    }
    
    public double getTotalRevenu() {
        return totalRevenu;
    }
    
    public int getTotalCommandes() {
        return totalCommandes;
    }
}