package model.menu;

import java.util.ArrayList;
import java.util.List;

/** Composite node: holds items or other categories. */
public class MenuCategory implements MenuComponent {
    private final String name;
    private final List<MenuComponent> children = new ArrayList<>();

    public MenuCategory(String name) { this.name = name; }

    public void add(MenuComponent child) { children.add(child); }

    /** All dishes under this category, at any depth. */
    public List<MenuItem> items() {
        List<MenuItem> result = new ArrayList<>();
        for (MenuComponent c : children) {
            if (c instanceof MenuCategory) result.addAll(((MenuCategory) c).items());
            else result.add((MenuItem) c);
        }
        return result;
    }

    @Override public String getName() { return name; }

    /** Sum of the children's prices. */
    @Override public int getPrice() {
        return children.stream().mapToInt(MenuComponent::getPrice).sum();
    }
}
