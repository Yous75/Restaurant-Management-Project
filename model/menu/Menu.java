package model.menu;
import java.util.List;
import java.util.ArrayList;

//the subject 
public class Menu  {
private static Menu menu;// only 1 instance 
private List<DishType> types= new ArrayList<>();// list of types of dishes 
private List<ObsMenu> obs= new ArrayList<>();// list of observateurs

private Menu() {}

// to get the one instance of the menu
public static Menu getmenu() {
	if (menu == null) {
		menu= new Menu();
	}
	return menu;
}

public void addObs(ObsMenu O) {
	obs.add(O);
	
}
public void removeObs(ObsMenu O) {
	obs.remove(O);
}
private void notify(String msg) {
	for (ObsMenu O: obs) {
		O.notifie(msg);
	}
}

//searching for the type if it's already in the menu or not (so we are searching in the list of types )
public DishType search_type(String name_type) {
    for ( DishType T : types) {
        if (T.getname().equalsIgnoreCase(name_type))//.equalsIgnoreCase(name_type) to compare the names ignoring the upper case and the lower one  
        {  return T; }
    }
 return null;
}
// adding a new type of dishes in the menu, check if it exist or not 
public boolean new_type(DishType T )  {
    if (search_type(T.getname()) != null)
     {return false;}
       types.add(T);
      notify("new type is added:"+ T.getname());
    return true;
}

//searching for the dish in the menu by the id 
public MenuDish search_dish(int id_dish) {
    for (DishType T : types) // this loop  is to go through all the types of list and consulting all the dishes 
    {
    for (MenuC dish : T.getdishes())//this loop  is for seeing all the dishes in one type,here we're checking the dishes in the list of dishes its type is MenuC that's why we used MenuC as a type
    	{
      if (dish instanceof MenuDish)//if the dish we get from the list exist in the class MenuDish ( is it an object?)
      { MenuDish Dish = (MenuDish) dish;//casting 
       if (Dish.getdish_id()==id_dish ) 
       { return Dish;}
       }} }
   return null;//end of method 
}
//adding a new dish in the menu
public boolean new_dish (MenuDish dish,String T) {
 DishType type = search_type(T);// we have to see if the type of the dish we're adding exist in the menu or not 
    if (type == null) {return false;}
    if (search_dish(dish.getdish_id()) != null) //to check if the dish we want to add exist or not 
    { return false;}
    type.add_dish(dish);// to add the dish into the type that belongs to
    notify("new dish: " + dish.getname());
  return true;
}
public boolean sup_dish (MenuDish dish,String T) {
 DishType type = search_type(T);// we have to see if the type of the dish we're removing exist in the menu or not 
    if (type == null) {return false;}
    if (search_dish(dish.getdish_id()) != null) //to check if the dish we want to remove exist or not 
    { type.remove_dish(dish);// to remove the dish
     notify("dish removed : " + dish.getname());}
    else {
    	return false;}
  return true;
}

//Update dish
public boolean update_dish(int id_d, String name_d, double price_d, String des_d) {
    MenuDish dish = search_dish(id_d);
    if (dish == null) //if the dish doesn't exist 
    { return false;}
    //to update these informations 
    dish.setname_dish(name_d);
    dish.setprice_dish(price_d);
    dish.setdes_dish(des_d);
    notify("dish updated: " + name_d);
    return true;}

//get all types only there names
public List<DishType> getalltypes() {
 return types;
}

// get the  dishes we have 
//we can't do the same way as getalltypes because our list is private 
public List<MenuDish> getalldishes() {
    List<MenuDish> D = new ArrayList<>();//where we store all the dishes from the menu 
    for (DishType T : types)//checking the types of the dishes we have one by one 
    { for (MenuC dish : T.getdishes())//the dishes inside one type
    	{ if (dish instanceof MenuDish) {
        D.add((MenuDish) dish );//casting
        }}
    }
   return D;
}
public  double  calculatePrice(price P)//it can be from total or moy_price
{return P.calculate_price(getalldishes());}
}

