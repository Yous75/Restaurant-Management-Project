package model;
import java.util.List;
public class Total  implements price {

	@Override
    public double calculate_price(List<MenuDish> D) {
        double total = 0;

        for (MenuDish dish : D) {
            total = total + dish.getprice_dish();
        }

        return total;
    }

}
