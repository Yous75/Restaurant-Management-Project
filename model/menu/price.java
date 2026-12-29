package model.menu;
import java.util.List;


public interface price {
	//we want to do some different operations to calculate the price of all our dishes so we need a list  
	double  calculate_price(List<MenuDish> D );
	}


