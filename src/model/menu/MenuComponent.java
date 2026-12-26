package model.menu;

/** Composite pattern: common type for dishes and categories. */
public interface MenuComponent {
    String getName();
    /** Price in DZD. */
    int getPrice();
}

