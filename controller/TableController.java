package controller;

import model.table.Table;
import model.table.TableModel;
import model.table.TableStatus;
import view.TableView;

import java.util.Scanner;

public class TableController {
    private TableModel model;
    private TableView view;

    Scanner sc = new Scanner(System.in);

    public TableController(TableModel model, TableView view) {
        this.model = model;
        this.view = view;
    }

    public void start() {

        int choice;

        do {

            view.showMenu();

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addTable();
                    break;

                case 2:
                    showAllTables();
                    break;

                case 3:
                    searchTable();
                    break;

                case 4:
                    deleteTable();
                    break;

                case 5:
                    view.showMessage("Goodbye!");
                    break;

                default:
                    view.showMessage("Invalid choice!");
            }

        } while (choice != 5);
    }

    public void addTable() {
        System.out.print("Enter Table ID: ");
        int id = sc.nextInt();

        sc.nextLine();
        System.out.print("Enter Table location : ");
        String location = sc.nextLine();


        System.out.print("Enter table capacity: ");
        int capacity = sc.nextInt();


        Table table = new Table(id, capacity, location);

        model.addTable(table);
        view.showMessage("Table added successfully!");

    }

    public void showAllTables() {

        view.showAllTables(model.getAllTables());
    }

    public void searchTable() {
        System.out.println("Enter table id :");
        int id = sc.nextInt();
        Table table = model.findTableById(id);

        if (table != null) {

            view.showTable(table);

        } else {

            view.showMessage("table not found!");
        }
    }

    public void deleteTable() {
        System.out.println("Enter table id :");
        int id = sc.nextInt();

        Table table = model.findTableById(id);

        if (table != null) {

            model.deleteTable(id);

            view.showMessage("Table deleted successfully!");

        } else {

            view.showMessage("Table not found!");
        }
    }

    public void changeTableStatus(int id, TableStatus newstatus) {
        model.changeTableStatus(id, newstatus);
    }

}
