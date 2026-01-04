package  model;

import java.util.Map;

/**
 * Represents a buyer with a shopping cart.
 * Implements Runnable so it can be executed as a concurrent task.
 */
public class Buyer implements Runnable {
    private final String name;
    private final ShoppingCart cart;
    private final Store store;
    private int successfulPurchases;
    private int failedPurchases;

    public Buyer(String name, ShoppingCart cart, Store store) {
        this.name = name;
        this.cart = cart;
        this.store = store;
        this.successfulPurchases = 0;
        this.failedPurchases = 0;
    }

    @Override
    public void run() {
        System.out.printf("%n[%s] Client %s has started shopping...%n",
                Thread.currentThread().getName(), name);

        for (Map.Entry<Product, Integer> item : cart.getItems().entrySet()) {
            Product product = item.getKey();
            int quantity = item.getValue();

            // Simulate some processing time
            simulateShoppingDelay();

            if (store.purchase(product, quantity, name)) {
                successfulPurchases++;
            } else {
                failedPurchases++;
            }
        }

        System.out.printf("[%s] Client %s Has finished shopping. (Successful purchases: %d, Unsuccessful purchases: %d)%n",
                Thread.currentThread().getName(), name, successfulPurchases, failedPurchases);
    }

    /**
     * Simulates a small delay to make concurrent behavior more visible.
     */
    private void simulateShoppingDelay() {
        try {
            Thread.sleep((long) (Math.random() * 100 + 50));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getName() {
        return name;
    }

    public ShoppingCart getCart() {
        return cart;
    }

    public int getSuccessfulPurchases() {
        return successfulPurchases;
    }

    public int getFailedPurchases() {
        return failedPurchases;
    }
}
