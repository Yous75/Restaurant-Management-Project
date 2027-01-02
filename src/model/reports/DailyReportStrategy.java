package model.reports;

import java.time.LocalDate;

import model.Datastore;
import model.payment.Payment;
import model.payment.PaymentStatus;

/** Today's revenue and number of paid orders (refunds excluded). */
public class DailyReportStrategy implements IReportStrategy {
    @Override
    public ReportData generateReport() {
        double total = 0;
        int count = 0;
        for (Payment p : Datastore.getInstance().getPayments()) {
            if (p.getStatus() == PaymentStatus.PAID
                    && p.getDate().toLocalDate().equals(LocalDate.now())) {
                total += p.getAmount();
                count++;
            }
        }
        return new ReportData(total, count);
    }
}
