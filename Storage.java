import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

// Saves and loads data in medicines.csv and users.csv.
public class Storage {

    private static final Path MEDICINE_FILE = Paths.get("medicines.csv");
    private static final Path USER_FILE = Paths.get("users.csv");

    public static ArrayList<Medicine> loadMedicines() {
        if (!Files.exists(MEDICINE_FILE)) {
            return sampleMedicines(); // first run
        }
        ArrayList<Medicine> list = new ArrayList<>();
        for (String line : readLines(MEDICINE_FILE)) {
            String[] p = line.split(",");
            try {
                String name = p[0].trim();
                int qty = Integer.parseInt(p[1].trim());
                double price = Double.parseDouble(p[2].trim());
                int month = Integer.parseInt(p[3].trim());
                int year = Integer.parseInt(p[4].trim());
                if (name.isEmpty() || qty < 0 || price <= 0 || month < 1 || month > 12) {
                    continue;
                }
                list.add(new Medicine(name, qty, price, month, year));
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                // damaged line: skip it
            }
        }
        return list;
    }

    public static void saveMedicines(ArrayList<Medicine> medicines) {
        List<String> lines = new ArrayList<>();
        for (Medicine m : medicines) {
            lines.add(m.toCsv());
        }
        writeLines(MEDICINE_FILE, lines);
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> list = new ArrayList<>();
        for (String line : readLines(USER_FILE)) {
            String[] p = line.split(",");
            try {
                String username = p[0].trim();
                String salt = p[1].trim();
                String hash = p[2].trim();
                String role = p[3].trim();
                int attempts = Integer.parseInt(p[4].trim());
                boolean locked = Boolean.parseBoolean(p[5].trim());
                if (username.isEmpty() || salt.isEmpty() || hash.isEmpty()
                        || (!role.equals("OWNER") && !role.equals("ASSISTANT"))
                        || attempts < 0) {
                    continue;
                }
                list.add(new User(username, salt, hash, role, attempts, locked));
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                // damaged line: skip it
            }
        }
        return list;
    }

    public static void saveUsers(ArrayList<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(u.toCsv());
        }
        writeLines(USER_FILE, lines);
    }

    private static List<String> readLines(Path file) {
        try {
            if (Files.exists(file)) {
                return Files.readAllLines(file);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not read " + file + ".");
        }
        return new ArrayList<>();
    }

    private static void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Warning: your changes could not be saved.");
        }
    }

    // Example data for the first run (dates are relative to today).
    private static ArrayList<Medicine> sampleMedicines() {
        ArrayList<Medicine> list = new ArrayList<>();
        list.add(sample("Panadol", 50, 35.00, 24));
        list.add(sample("Augmentin", 4, 120.50, 10));  // low stock
        list.add(sample("Brufen", 20, 48.00, -2));     // expired
        list.add(sample("Cataflam", 15, 62.75, 2));    // expires soon
        list.add(sample("Vitamin C", 100, 25.00, 18));
        return list;
    }

    private static Medicine sample(String name, int quantity, double price, int monthsFromNow) {
        LocalDate date = LocalDate.now().plusMonths(monthsFromNow);
        return new Medicine(name, quantity, price, date.getMonthValue(), date.getYear());
    }
}
