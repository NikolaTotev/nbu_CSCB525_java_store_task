package model;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe store that manages product inventory.
 * Uses ConcurrentHashMap for thread-safe operations and synchronized methods
 * for atomic purchase transactions.
 */
public class Store {
    private final String name;
    private final ConcurrentHashMap<Product, Integer> inventory;

    public Store(String name) {
        this.name = name;
        this.inventory = new ConcurrentHashMap<>();
    }

    /**
     * Adds stock for a product.
     */
    public void addStock(Product product, int quantity) {
        inventory.merge(product, quantity, Integer::sum);
    }

    /**
     * Attempts to purchase a specific quantity of a product.
     * This method is synchronized to ensure atomic check-and-update.
     *
     * @return true if purchase successful, false if insufficient stock
     */
    public synchronized boolean purchase(Product product, int quantity, String buyerName) {
        int currentStock = inventory.getOrDefault(product, 0);

        if (currentStock >= quantity) {
            inventory.put(product, currentStock - quantity);
            System.out.printf("  [%s] %s bought %d x %s (stock remaining: %d)%n",
                    Thread.currentThread().getName(),
                    buyerName,
                    quantity,
                    product.getName(),
                    currentStock - quantity);
            return true;
        } else {
            System.out.printf("  [%s] %s can't buy %d x %s (available stock is: %d)%n",
                    Thread.currentThread().getName(),
                    buyerName,
                    quantity,
                    product.getName(),
                    currentStock);
            return false;
        }
    }

    /**
     * Prints the current inventory status.
     */
    public void printInventory() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("In stock \"" + name + "\":");
        System.out.println("=".repeat(50));

        if (inventory.isEmpty()) {
            System.out.println("  (store is empty!)");
        } else {
            inventory.forEach((product, quantity) ->
                    System.out.printf("  %-20s : %d. (%.2f eur each.)%n",
                            product.getName(), quantity, product.getPrice()));
        }
        System.out.println("=".repeat(50));
    }

    public String getName() {
        return name;
    }

    public  ConcurrentHashMap<Product, Integer> getInventory() {
        return inventory;
    }
}
