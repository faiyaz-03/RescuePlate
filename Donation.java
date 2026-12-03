import java.time.LocalDate;

public class Donation {
    private final String foodName;
    private final int quantity;
    private final String recipient;
    private final LocalDate donationDate;

    public Donation(String foodName, int quantity, String recipient, LocalDate donationDate) {
        if (foodName == null || foodName.trim().isEmpty()
                || quantity <= 0
                || recipient == null || recipient.trim().isEmpty()
                || donationDate == null) {
            throw new IllegalArgumentException("Invalid donation details.");
        }
        this.foodName = foodName.trim();
        this.quantity = quantity;
        this.recipient = recipient.trim();
        this.donationDate = donationDate;
    }

    public String getFoodName() { return foodName; }
    public int getQuantity() { return quantity; }
    public String getRecipient() { return recipient; }
    public LocalDate getDonationDate() { return donationDate; }
}
