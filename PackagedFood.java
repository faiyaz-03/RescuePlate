import java.time.LocalDate;

public class PackagedFood extends FoodItem {
    public PackagedFood(String name, int quantity, double price, LocalDate expiryDate) {
        super(name, quantity, price, expiryDate);
    }

    @Override
    public String getType() {
        return "Packaged";
    }

    @Override
    public LocalDate predictExpiry() {
        // Use the date entered by the user for packaged food.
        return getExpiryDate();
    }
}
