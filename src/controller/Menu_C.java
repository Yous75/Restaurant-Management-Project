package controller;


import model.menu.*;
import model.menu.Menu;
import model.menu.price;
import view.Menu_V;

//the relation between the model and the view
public class Menu_C {
    private Menu m;
    private Menu_V  v;

    public Menu_C() {
        m = Menu.getmenu();// the instance is private that's why we can't create here directly using new Menu()
        v = new Menu_V();
    }
    public void displayMenu() {v.displayMenu(m.getalldishes()); }
    public void calculatePrice(price p) {
       double M = m.calculatePrice(p);
       v.message("The price is : " + M + "DA");
    }
}
