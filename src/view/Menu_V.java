package view;
import java.util.List;
import model.menu.MenuDish;

public class Menu_V {
	    public void displayMenu(List<MenuDish> dishes) {
	        for (MenuDish d : dishes) {
	            System.out.println(d.displayC("")); } } 
	 
	    public void message(String msg) {
	        System.out.println(msg);
	    }
	}

