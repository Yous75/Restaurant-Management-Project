
public class Table {


    private int tableId;
    private int capacity;
    private TableStatus status;
    private String location;


    public Table(int tableId, int capacity, String location) {
        this.tableId = tableId;
        this.capacity = capacity;
        this.location = location;

        //we use AVAILABLE because the new table is available by default when added to the restaurant
        this.status = TableStatus.AVAILABLE;
    }


    public int getTableId() {
        return tableId;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public void setTableId(int tableId){
        this.tableId=tableId;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public void setLocation(String location) {
        this.location = location;
    }


}
