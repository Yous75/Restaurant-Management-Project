package model.menu;

import java.util.List;
import java.util.ArrayList;

public class DishType implements MenuC {
private String type_name;

//a list of our dishes 
private List<MenuC> dishes= new ArrayList<>();

//a constructor used in the creation of the types of dishes  
public DishType(String type_name) {
	this.type_name=type_name;
}
@Override
public String getname() {
	return type_name;
}

public void add_dish(MenuC dish) {
	dishes.add(dish);
}
public void remove_dish(MenuC dish) {
	dishes.remove(dish);
}
// to get all the dishes that belongs to one type 
public List<MenuC> getdishes(){ return dishes ;}

@Override 
// to display the type's name 
public String displayC(String blank) {
	String type =(blank + type_name ); // the type's name 
	// for every dish in our list of dishes(one type ) display its name  
	for (MenuC dish : dishes) {
			type= type+ dish.displayC(blank+"");}// MenuC dish :current dish in the list("dish infos")
	return type;
}	
}
	
	
