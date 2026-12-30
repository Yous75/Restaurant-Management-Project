package view.reports;

import model.reports.ReportData;

public class ReportView {
    public void displayReport(ReportData data) {
        System.out.println("==========================================");
        System.out.println("          RAPPORT DU RESTAURANT           ");
        System.out.println("==========================================");
        System.out.println("Chiffre d'Affaires Total : " + data.getChiffreAffairesTotal() + " DA");
        System.out.println("Nombre de Commandes      : " + data.getNombreCommandes());
        System.out.println("==========================================");
    }
}