import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main application for the concurrent goods selling simulation.
 *
 * Requirements:
 * - Store with product inventory
 * - Multiple buyers with shopping carts
 * - Concurrent execution using 4 threads
 * - At least 10 buyers
 * - Display final inventory after all purchases complete
 */
public class SellingGoodsApp {

    private static final int THREAD_COUNT = 4;
    private static final int BUYER_COUNT = 10;

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("Simulated store operations                  ");
        System.out.println("Parallel execution with: " + THREAD_COUNT + " threads and " + BUYER_COUNT + " clients");
        System.out.println("========================================================");

        // 1. Create the store and add products
        Store store = createStoreWithProducts();

        // 2. Show initial inventory
        System.out.println("\n>>> Initial State <<<");
        store.printInventory();

        // 3. Create buyers with shopping carts
        List<Buyer> buyers = createBuyers(store);

        // 4. Print buyer carts
        printBuyerCarts(buyers);

        // 5. Execute purchases concurrently with 4 threads
        System.out.println("\n>>> Starting parallel orders <<<");
        System.out.println("(Using" + THREAD_COUNT + " threads for " + buyers.size() + " clients)\n");

        executePurchasesConcurrently(buyers);

        // 6. Show final inventory
        System.out.println("\n>>> Final State <<<");
        store.printInventory();
    }

    /**
     * Creates a store and populates it with products.
     */
    private static Store createStoreWithProducts() {
        Store store = new Store("SuperMarket");

        Product bread = new Product("Bread", 1.50);
        Product milk = new Product("Milk", 2.30);
        Product cheese = new Product("Cheese", 8.50);
        Product eggs = new Product("Eggs", 0.35);
        Product butter = new Product("Butter", 5.20);
        Product water = new Product("Water", 0.90);
        Product juice = new Product("Chips", 3.40);
        Product chocolate = new Product("Chocolate", 2.80);

        store.addStock(bread, 15);
        store.addStock(milk, 12);
        store.addStock(cheese, 8);
        store.addStock(eggs, 30);
        store.addStock(butter, 6);
        store.addStock(water, 20);
        store.addStock(juice, 10);
        store.addStock(chocolate, 10);

        return store;
    }

    /**
     * Creates buyers with random shopping carts.
     */
    private static List<Buyer> createBuyers(Store store) {
        List<Buyer> buyers = new ArrayList<>();
        Random random = new Random(42); // Fixed seed for reproducibility

        String[] names = {
                "Buyer1", "Buyer2", "Buyer3", "Buyer3", "Buyer4",
                "Buyer6", "Buyer7", "Buyer8", "Buyer9", "Buyer10"
        };

        List<Product> availableProducts = new ArrayList<>(store.getInventory().keySet());

        for (int i = 0; i < BUYER_COUNT; i++) {
            ShoppingCart cart = new ShoppingCart();

            // Each buyer wants 2-4 different products
            int productCount = random.nextInt(3) + 2;
            for (int j = 0; j < productCount; j++) {
                Product product = availableProducts.get(random.nextInt(availableProducts.size()));
                int quantity = random.nextInt(3) + 1; // 1-3 units
                cart.addItem(product, quantity);
            }

            buyers.add(new Buyer(names[i], cart, store));
        }

        return buyers;
    }

    /**
     * Prints what each buyer wants to purchase.
     */
    private static void printBuyerCarts(List<Buyer> buyers) {
        System.out.println("\n>>> Shopping baskets <<<");
        System.out.println("-".repeat(50));

        for (Buyer buyer : buyers) {
            System.out.printf("%-10s: ", buyer.getName());
            buyer.getCart().getItems().forEach((product, qty) ->
                    System.out.printf("%s x%d, ", product.getName(), qty));
            System.out.println();
        }
        System.out.println("-".repeat(50));
    }

    /**
     * Executes all buyer purchases concurrently using a fixed thread pool.
     */
    private static void executePurchasesConcurrently(List<Buyer> buyers) {
        // Create a thread pool with exactly 4 threads as required
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        // Submit all buyer tasks
        for (Buyer buyer : buyers) {
            executor.submit(buyer);
        }

        // Shutdown and wait for completion
        executor.shutdown();
        try {
            // Wait for all tasks to complete (max 60 seconds)
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                System.err.println("Timeout hit!");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.err.println("Execution interrupted!");
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
