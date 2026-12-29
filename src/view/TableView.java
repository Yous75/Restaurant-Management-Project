package view;

import model.table.Observer;
import model.table.Table;
import model.table.TableStatus;

import java.util.List;

public class TableView  implements Observer{
    public void showMenu() {

        System.out.println("\n===== TABLES MANAGEMENT =====");
        System.out.println("1. Add Table");
        System.out.println("2. Show All Tables");
        System.out.println("3. Search Table");
        System.out.println("4. Delete Table");
        System.out.println("5. Exit");

        System.out.println("Enter your choice: ");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showTable(Table table) {

        System.out.println("ID: " + table.getTableId());
        System.out.println("LOCATION: " + table.getLocation());
        System.out.println("capacity: " + table.getCapacity());
        System.out.println(("status : " + table.getStatus()));
    }

    public void showAllTables(List<Table> tables) {

        for (Table t : tables) {

            showTable(t);

            System.out.println("-------------");
        }
    }

    @Override
    public void knowStatus(Table table,TableStatus newstatus, TableStatus oldstatus){

        System.out.println("the table :" +table.getTableId()+"status changed!" +
                "old status: " + oldstatus
                 +"new status : " + newstatus);
    }



}
