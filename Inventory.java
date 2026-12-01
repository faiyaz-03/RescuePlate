import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {
    private final List<FoodItem> items = new ArrayList<FoodItem>();

    public void addItem(FoodItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Food item cannot be null.");
        }
        items.add(item);
    }

    /** Returns a read-only view so outside classes cannot directly edit the list. */
    public List<FoodItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public FoodItem findItem(String name, LocalDate expiry) {
        for (FoodItem item : items) {
            if (item.getName().equalsIgnoreCase(name)
                    && item.getExpiryDate().equals(expiry)) {
                return item;
            }
        }
        return null;
    }

    public void removeQuantity(FoodItem item, int amount) {
        if (item == null || !items.contains(item)) {
            throw new IllegalArgumentException("Food item was not found.");
        }
        item.reduceQuantity(amount);
        if (item.getQuantity() == 0) {
            items.remove(item);
        }
    }
}
