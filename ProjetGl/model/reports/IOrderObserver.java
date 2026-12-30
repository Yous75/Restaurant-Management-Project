package model.reports;

public interface IOrderObserver {
    void onOrderCompleted(double amount);
}