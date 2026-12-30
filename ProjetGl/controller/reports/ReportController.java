package controller.reports;

import model.reports.IReportStrategy;
import model.reports.ReportData;
import model.reports.ReportManager;
import view.reports.ReportView;

public class ReportController {
    private ReportManager model;
    private ReportView view;

    public ReportController(ReportView view) {
        this.model = ReportManager.getInstance();
        this.view = view;
    }

    public void setStrategy(IReportStrategy strategy) {
        model.setStrategy(strategy);
    }

    public void generateAndDisplayReport() {
        ReportData data = model.generateReport();
        view.displayReport(data);
    }
}