import java.time.LocalDate;

/**
 * Abstract parent class for food items.
 * Demonstrates encapsulation, abstraction, and polymorphism.
 */
public abstract class FoodItem {
    private String name;
    private int quantity;
    private double price;
    private LocalDate expiryDate;

    public FoodItem(String name, int quantity, double price, LocalDate expiryDate) {
        setName(name);
        setQuantity(quantity);
        setPrice(price);
        setExpiryDate(expiryDate);
    }

    public abstract String getType();

    /**
     * Returns the date used by RescuePlate to prioritize this food.
     * This is an estimate, not a food-safety determination.
     */
    public abstract LocalDate predictExpiry();

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public LocalDate getExpiryDate() { return expiryDate; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Food name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public void setPrice(double price) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a non-negative number.");
        }
        this.price = price;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date is required.");
        }
        this.expiryDate = expiryDate;
    }

    public void reduceQuantity(int amount) {
        if (amount <= 0 || amount > quantity) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        quantity -= amount;
    }
}
