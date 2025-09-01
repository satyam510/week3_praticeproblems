import java.util.*;

class Product {
    private String productId;
    private String productName;
    private double price;
    private String category;
    private int stockQuantity;

    private static int totalProducts = 0;
    private static Set<String> categories = new HashSet<>();

    public Product(String productId, String productName, double price, String category, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        totalProducts++;
        categories.add(category);
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public int getStockQuantity() { return stockQuantity; }

    public void reduceStock(int quantity) {
        if (quantity <= stockQuantity) {
            stockQuantity -= quantity;
        }
    }

    public static int getTotalProducts() {
        return totalProducts;
    }

    public static Product findProductById(Product[] products, String productId) {
        for (Product p : products) {
            if (p.getProductId().equals(productId)) {
                return p;
            }
        }
        return null;
    }

    public static List<Product> getProductsByCategory(Product[] products, String category) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public String toString() {
        return productId + " | " + productName + " | $" + price + " | " + category + " | Stock: " + stockQuantity;
    }
}

class ShoppingCart {
    private String cartId;
    private String customerName;
    private Map<Product, Integer> cartItems;
    private double cartTotal;

    public ShoppingCart(String cartId, String customerName) {
        this.cartId = cartId;
        this.customerName = customerName;
        this.cartItems = new HashMap<>();
        this.cartTotal = 0.0;
    }

    public void addProduct(Product product, int quantity) {
        if (product != null && quantity > 0 && product.getStockQuantity() >= quantity) {
            cartItems.put(product, cartItems.getOrDefault(product, 0) + quantity);
            product.reduceStock(quantity);
            calculateTotal();
            System.out.println(quantity + " x " + product.getProductName() + " added to cart.");
        } else {
            System.out.println("Product unavailable or insufficient stock.");
        }
    }

    public void removeProduct(String productId) {
        Product toRemove = null;
        for (Product p : cartItems.keySet()) {
            if (p.getProductId().equals(productId)) {
                toRemove = p;
                break;
            }
        }
        if (toRemove != null) {
            cartItems.remove(toRemove);
            calculateTotal();
            System.out.println("Removed product " + productId + " from cart.");
        } else {
            System.out.println("Product not found in cart.");
        }
    }

    public void calculateTotal() {
        cartTotal = 0.0;
        for (Map.Entry<Product, Integer> entry : cartItems.entrySet()) {
            cartTotal += entry.getKey().getPrice() * entry.getValue();
        }
    }

    public void displayCart() {
        System.out.println("\n--- Shopping Cart ---");
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty.");
        } else {
            for (Map.Entry<Product, Integer> entry : cartItems.entrySet()) {
                System.out.println(entry.getKey().getProductName() + " x " + entry.getValue() + " = $" + (entry.getKey().getPrice() * entry.getValue()));
            }
            System.out.println("Cart Total: $" + cartTotal);
        }
    }

    public void checkout() {
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty. Cannot checkout.");
        } else {
            displayCart();
            System.out.println("Checkout successful! Thank you, " + customerName + ".");
            cartItems.clear();
            cartTotal = 0.0;
        }
    }
}

public class Assigment2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Product[] products = {
            new Product("P001", "Laptop", 60000, "Electronics", 5),
            new Product("P002", "Smartphone", 30000, "Electronics", 10),
            new Product("P003", "Headphones", 2000, "Electronics", 15),
            new Product("P004", "Shirt", 1500, "Clothing", 20),
            new Product("P005", "Jeans", 2500, "Clothing", 25),
            new Product("P006", "Shoes", 3500, "Clothing", 12),
            new Product("P007", "Refrigerator", 40000, "Appliances", 3),
            new Product("P008", "Washing Machine", 25000, "Appliances", 4),
            new Product("P009", "Book", 500, "Books", 50),
            new Product("P010", "Notebook", 100, "Stationery", 100)
        };

        ShoppingCart cart = new ShoppingCart("CART1", "John Doe");

        int choice;
        do {
            System.out.println("\n=== Online Shopping Cart Menu ===");
            System.out.println("1. Browse All Products");
            System.out.println("2. Search Product by Category");
            System.out.println("3. Add Product to Cart");
            System.out.println("4. Remove Product from Cart");
            System.out.println("5. View Cart");
            System.out.println("6. Checkout");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- All Products ---");
                    for (Product p : products) {
                        System.out.println(p);
                    }
                    break;

                case 2:
                    System.out.print("Enter category: ");
                    String cat = sc.nextLine();
                    List<Product> filtered = Product.getProductsByCategory(products, cat);
                    if (filtered.isEmpty()) {
                        System.out.println("No products found in this category.");
                    } else {
                        for (Product p : filtered) {
                            System.out.println(p);
                        }
                    }
                    break;

                case 3:
                    System.out.print("Enter Product ID: ");
                    String pid = sc.nextLine();
                    Product prod = Product.findProductById(products, pid);
                    if (prod != null) {
                        System.out.print("Enter quantity: ");
                        int qty = sc.nextInt();
                        cart.addProduct(prod, qty);
                    } else {
                        System.out.println("Product not found.");
                    }
                    break;

                case 4:
                    System.out.print("Enter Product ID to remove: ");
                    String removeId = sc.nextLine();
                    cart.removeProduct(removeId);
                    break;

                case 5:
                    cart.displayCart();
                    break;

                case 6:
                    cart.checkout();
                    break;

                case 7:
                    System.out.println("Exiting... Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 7);

        sc.close();
    }
}
