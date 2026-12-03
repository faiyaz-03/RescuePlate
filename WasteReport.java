import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WasteReport {
    private final List<String> records = new ArrayList<String>();
    private double totalWasteValue;
    private double estimatedMoneySaved;

    public void record(FoodItem item, int quantity, String reason) {
        if (item == null || quantity <= 0 || quantity > item.getQuantity()) {
            throw new IllegalArgumentException("Invalid waste record.");
        }
        String cleanReason = (reason == null || reason.trim().isEmpty())
                ? "Not specified" : reason.trim();
        records.add(LocalDate.now() + " | " + item.getName()
                + " | quantity: " + quantity + " | reason: " + cleanReason);
        totalWasteValue += quantity * item.getPrice();
    }

    /**
     * Estimate value of food consumed before its predicted expiry.
     * This is an estimate and does not prove that waste was prevented.
     */
    public void recordUsedFoodValue(FoodItem item, int quantity) {
        if (item != null && quantity > 0
                && LocalDate.now().isBefore(item.predictExpiry())) {
            estimatedMoneySaved += quantity * item.getPrice();
        }
    }

    public List<String> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public double getTotalWasteValue() {
        return totalWasteValue;
    }

    public double getEstimatedMoneySaved() {
        return estimatedMoneySaved;
    }
}
