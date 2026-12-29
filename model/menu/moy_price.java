package model.menu;
import java.util.List;

public class moy_price  implements price {
	
@Override
public double calculate_price(List<MenuDish> D) {
        if (D.isEmpty()) {return 0; }
          double price_moy = 0;
        for (MenuDish  dish : D) {
            price_moy = price_moy + dish.getprice_dish();}
        return price_moy / D.size();
    }
} 


