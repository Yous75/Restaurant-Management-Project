package model.reports;

public class ReportData {
    private double chiffreAffairesTotal;
    private int nombreCommandes;
    public ReportData(double chiffreAffairesTotal, int nombreCommandes)
    { this.chiffreAffairesTotal = chiffreAffairesTotal; this.nombreCommandes = nombreCommandes; }

    public double getChiffreAffairesTotal()
    { return chiffreAffairesTotal; }

    public int getNombreCommandes() { return nombreCommandes; }

}