package model;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a shopping cart containing products and their desired quantities.
 */
public class ShoppingCart {
    private final Map<Product, Integer> items;

    public ShoppingCart() {
        this.items = new HashMap<>();
    }

    /**
     * Adds a product to the cart with the specified quantity.
     */
    public void addItem(Product product, int quantity) {
        items.merge(product, quantity, Integer::sum);
    }

    /**
     * Gets all items in the cart.
     */
    public Map<Product, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Кошница: ");
        items.forEach((product, qty) ->
                sb.append(product.getName()).append(" x").append(qty).append(", "));
        return sb.toString();
    }
}
