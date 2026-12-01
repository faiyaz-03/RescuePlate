import java.time.LocalDate;

public class FreshFood extends FoodItem {
    public FreshFood(String name, int quantity, double price, LocalDate expiryDate) {
        super(name, quantity, price, expiryDate);
    }

    @Override
    public String getType() {
        return "Fresh";
    }

    @Override
    public LocalDate predictExpiry() {
        // Prioritize fresh food one day before the entered expiry date.
        return getExpiryDate().minusDays(1);
    }
}
