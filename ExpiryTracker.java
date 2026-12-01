import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpiryTracker {
    public String getStatus(FoodItem item) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), item.predictExpiry());
        if (days < 0) return "Expired";
        if (days <= 3) return "Use soon";
        return "Safe date ahead";
    }

    public List<FoodItem> getUseFirstItems(List<FoodItem> items) {
        List<FoodItem> result = new ArrayList<FoodItem>(items);
        Collections.sort(result, (a, b) -> a.predictExpiry().compareTo(b.predictExpiry()));
        return result;
    }
}
