package model.reports;

public class DailyReportStrategy implements IReportStrategy {
    @Override
    public ReportData generateReport() {
        return new ReportData(1500.50, 45);
    }
}