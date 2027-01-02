package model.order;

import model.menu.MenuDish;

public class OrderLine {
    private final MenuDish item;
    private int quantity;

    public OrderLine(MenuDish item, int quantity) { /**constructor*/
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be above 0");
        }
        this.item = item;
        this.quantity = quantity;
    }

    public MenuDish getItem() { /**getter for attribute item*/
        return item;
    }

    public int getQuantity() { /**getter for quantity*/
        return quantity;
    }

    public int increase(int extra) { /**methode to increase the quantity*/
        if (extra <= 0) {
            throw new IllegalArgumentException("Quantity must be above 0");
        }
        quantity=quantity+extra;
        return quantity;
    }

    public double getSubtotal() { /**methode to calculate the subtotal of the dish line */
        return item.getprice_dish() * quantity;
    }
}
