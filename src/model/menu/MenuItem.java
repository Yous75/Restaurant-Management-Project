package model.menu;

/** Composite leaf for a single dish or drink */
public class MenuItem implements MenuComponent {
    private final String name;
    private final int price;

    public MenuItem(String name, int price) {
        this.name = name;
        this.price = price;
    }

    @Override public String getName() { return name; }
    @Override public int getPrice() { return price; }
}
