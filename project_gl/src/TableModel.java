
import java.util.ArrayList;
import java.util.List;




public class TableModel {
    List<Table> tables = new ArrayList<>();
    List<Observer> observers = new ArrayList<>();

    public boolean addTable(Table table) {
        if (findTableById(table.getTableId()) != null) {
            return false;
        }

        tables.add(table);
        return true;
    }

    public Table findTableById(int id) {
        for (int i = 0; i < tables.size(); i++) {
            if (tables.get(i).getTableId() == id) {
                return tables.get(i);
            }
        }

        return null;
    }

    public boolean deleteTable(int id) {
        Table table = findTableById(id);

        if (table == null) {
            return false;
        }

        tables.remove(table);
        return true;
    }

    public boolean updateTable(int id, int newId, int capacity,
                               String location, TableStatus status) {

        Table table = findTableById(id);

        if (table == null) {
            return false;
        }
        // is the new id equals the old id of the same table ? and is the new id already exists ?
        if (newId != id && findTableById(newId) != null) {
            return false;
        }

        table.setTableId(newId);
        table.setCapacity(capacity);
        table.setLocation(location);
        table.setStatus(status);

        return true;
    }


    public List<Table> getAllTables() {
        return tables;
    }

    public List<Table> getAvailableTables() {
        List<Table> availableTables = new ArrayList<>();

        for (int i = 0; i < tables.size(); i++) {
            if (tables.get(i).getStatus() == TableStatus.AVAILABLE) {
                availableTables.add(tables.get(i));
            }
        }

        return availableTables;
    }

    public void addObserver(Observer o){
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    public void deleteObserver(Observer o){
        observers.remove(o);



    }

    public void notifyObservers(Table table,TableStatus newStatus, TableStatus oldStatus){
        for (int i = 0; i < observers.size(); i++) {
            observers.get(i).knowStatus(table, newStatus, oldStatus);
        }


    }
    public void changeTableStatus(int id , TableStatus newStatus){
        Table table = findTableById(id);

        if (table == null || newStatus == null) {
            return;
        }

        TableStatus oldStatus = table.getStatus();

        if (oldStatus == newStatus) {
            return;
        }

        table.setStatus(newStatus);

        notifyObservers(table, newStatus, oldStatus);
    }
}

