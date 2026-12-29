package model.menu;
import java.util.List;

public class Total  implements price {

	@Override
    public double calculate_price(List<MenuDish> D) {
		 if (D.isEmpty())// we have to check first if we have any dishe or not 
			 {return 0; }
        double total_price= 0;// we didn't started calculating yet 
        for (MenuDish dish : D)//for each element in our list
        { total_price = total_price  + dish.getprice_dish(); }
      return total_price;
	}}


