package model.table;

public interface Observer {

    public void knowStatus(Table table,TableStatus newStatus, TableStatus oldStatus);
    }
