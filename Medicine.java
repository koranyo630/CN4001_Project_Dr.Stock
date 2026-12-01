import java.time.LocalDate;
import java.util.ArrayList;

// One medicine in stock.
public class Medicine {

    private String name;
    private int quantity;
    private double price;
    private int expiryMonth;
    private int expiryYear;

    public Medicine(String name, int quantity, double price, int expiryMonth, int expiryYear) {
        this.name = name;
        this.quantity = Math.max(0, quantity);
        this.price = price > 0 ? price : 0.01;
        this.expiryMonth = Math.min(12, Math.max(1, expiryMonth));
        this.expiryYear = expiryYear;
    }

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getExpiryMonth() { return expiryMonth; }
    public int getExpiryYear() { return expiryYear; }

    public boolean setPrice(double newPrice) {
        if (newPrice <= 0) {
            return false;
        }
        price = newPrice;
        return true;
    }

    // Removes items from stock. Returns false if the amount is not possible.
    public boolean removeStock(int amount) {
        if (amount <= 0 || amount > quantity) {
            return false;
        }
        quantity = quantity - amount;
        return true;
    }

    // Months until the expiry month. Negative means already expired.
    public int monthsLeft() {
        LocalDate today = LocalDate.now();
        return (expiryYear * 12 + expiryMonth) - (today.getYear() * 12 + today.getMonthValue());
    }

    public boolean isExpired() {
        return monthsLeft() < 0;
    }

    // One line for medicines.csv
    public String toCsv() {
        return name + "," + quantity + "," + price + "," + expiryMonth + "," + expiryYear;
    }

    // Finds a medicine by name (ignores capital letters). Returns null if not found.
    public static Medicine find(ArrayList<Medicine> list, String name) {
        for (Medicine m : list) {
            if (m.name.equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    // Recursively counts medicines expiring within 'months' (including already expired).
    public static int countExpiringWithin(ArrayList<Medicine> list, int index, int months) {
        if (list == null || index >= list.size()) {
            return 0;
        }
        Medicine current = list.get(index);
        int match = (current.isExpired() || (current.monthsLeft() >= 0 && current.monthsLeft() <= months)) ? 1 : 0;
        return match + countExpiringWithin(list, index + 1, months);
    }
}
