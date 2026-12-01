import java.time.LocalDate;
import javax.swing.*;

// Swing user interface for Dr. Stock, launched by Main.
public class GUI {
    private static User currentUser;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main.medicines = Storage.loadMedicines();
            Main.users = Storage.loadUsers();
            if (Main.users.isEmpty() && !createAccount("OWNER")) return;
            if (!login()) return;
            showDashboard();
        });
    }

    private static boolean login() {
        for (int attempt = 0; attempt < 3; attempt++) {
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();
            Object[] fields = {"Username", username, "Password", password};
            if (JOptionPane.showConfirmDialog(null, fields, "Dr. Stock Login",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
            String enteredUser = username.getText().trim();
            User user = User.find(Main.users, enteredUser);
            if (user != null && user.isLocked()) {
                JOptionPane.showMessageDialog(null, "This account is locked. Ask the owner to unlock it.");
                return false;
            }
            boolean valid = user != null && user.login(new String(password.getPassword()));
            Storage.saveUsers(Main.users);
            if (valid) {
                currentUser = user;
                return true;
            }
            if (user != null && user.isLocked()) {
                JOptionPane.showMessageDialog(null, "Too many failed attempts. Account is now locked.");
                return false;
            }
            JOptionPane.showMessageDialog(null, "Invalid username or password.");
        }
        JOptionPane.showMessageDialog(null, "Too many failed attempts. The program will close.");
        return false;
    }

    private static void showDashboard() {
        JFrame window = new JFrame("Dr. Stock");
        JPanel buttons = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        buttons.setBorder(BorderFactory.createEmptyBorder(18, 24, 24, 24));
        buttons.setBackground(new java.awt.Color(245, 247, 250));
        JLabel title = new JLabel("Pharmacy menu - " + currentUser.getUsername(), SwingConstants.CENTER);
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        title.setForeground(new java.awt.Color(38, 55, 72));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 8, 10));
        window.getContentPane().setBackground(new java.awt.Color(245, 247, 250));
        window.add(title, "North");
        window.add(buttons, "Center");
        addButton(buttons, "Check stock", GUI::checkStock);
        addButton(buttons, "Sell medicine", GUI::sellMedicine);
        addButton(buttons, "Expiring soon", GUI::showExpiring);
        addButton(buttons, "Low stock", GUI::showLowStock);
        if (currentUser.isOwner()) {
            addButton(buttons, "Add medicine", GUI::addMedicine);
            addButton(buttons, "Change price", GUI::changePrice);
            addButton(buttons, "Sales and stock report", GUI::showReport);
            addButton(buttons, "Unlock account", GUI::unlockAccount);
            addButton(buttons, "Create assistant", () -> createAccount("ASSISTANT"));
        }
        addButton(buttons, "Logout", window::dispose);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private static void addButton(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        button.setBackground(new java.awt.Color(39, 116, 117));
        button.setForeground(java.awt.Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMargin(new java.awt.Insets(10, 12, 10, 12));
        button.addActionListener(event -> action.run());
        panel.add(button);
    }

    private static void checkStock() {
        Medicine medicine = findMedicine("Medicine name");
        if (medicine != null) showMessage(formatMedicine(medicine));
    }

    private static void sellMedicine() {
        Medicine medicine = findMedicine("Medicine to sell");
        if (medicine == null) return;
        if (medicine.isExpired() || medicine.getQuantity() == 0) {
            showMessage(medicine.isExpired() ? "Sale blocked: medicine is expired." : "Out of stock.");
            return;
        }
        Integer amount = askChoice("Quantity", 1, medicine.getQuantity());
        if (amount == null) return;
        medicine.removeStock(amount);
        double total = amount * medicine.getPrice();
        Main.salesTotal += total;
        Storage.saveMedicines(Main.medicines);
        showMessage("Sold " + amount + " x " + medicine.getName() + " for " + String.format("%.2f EGP", total));
    }

    private static void showExpiring() {
        Integer months = askChoice("Show expiry within how many months?", 1, 12);
        if (months == null) return;
        int totalMatching = Medicine.countExpiringWithin(Main.medicines, 0, months);
        if (totalMatching == 0) {
            showMessage("No matching medicines.");
            return;
        }
        StringBuilder output = new StringBuilder("Total matching: " + totalMatching + "\n\n");
        for (Medicine medicine : Main.medicines) {
            if (medicine.isExpired() || (medicine.monthsLeft() >= 0 && medicine.monthsLeft() <= months)) {
                output.append(formatMedicine(medicine))
                        .append(medicine.isExpired() ? " - EXPIRED" : " - expires soon")
                        .append('\n');
            }
        }
        showMessage(output.toString());
    }

    private static void showLowStock() {
        Integer limit = askPositiveInt("Show medicines with quantity at or below (whole number > 0)");
        if (limit == null) return;
        StringBuilder output = new StringBuilder();
        for (Medicine medicine : Main.medicines) {
            if (medicine.getQuantity() <= limit) output.append(formatMedicine(medicine)).append('\n');
        }
        showMessage(output.length() == 0 ? "No low-stock medicines." : output.toString());
    }

    private static void addMedicine() {
        String name = askText("Medicine name");
        if (name == null) return;
        if (!name.matches("[A-Za-z0-9 \\-]{1,40}") || Medicine.find(Main.medicines, name) != null) {
            showMessage("Enter a new name using 1-40 letters, digits, spaces or hyphens.");
            return;
        }
        Integer quantity = askChoice("Quantity", 1, 1000);
        Double price = askDouble("Price in EGP (0.01-100000)", 0.01, 100000);
        Integer month = askChoice("Expiry month", 1, 12);
        Integer year = askChoice("Expiry year", LocalDate.now().getYear(), LocalDate.now().getYear() + 10);
        if (quantity == null || price == null || month == null || year == null) return;
        Medicine medicine = new Medicine(name, quantity, price, month, year);
        if (medicine.isExpired()) {
            showMessage("Expiry date is in the past.");
            return;
        }
        Main.medicines.add(medicine);
        Storage.saveMedicines(Main.medicines);
        showMessage("Medicine added.");
    }

    private static void changePrice() {
        Medicine medicine = findMedicine("Medicine name");
        if (medicine == null) return;
        Double price = askDouble("New price in EGP", 0.01, 100000);
        if (price == null) return;
        if (!medicine.setPrice(price)) {
            showMessage("Invalid price.");
            return;
        }
        Storage.saveMedicines(Main.medicines);
        showMessage("Price updated.");
    }

    private static void showReport() {
        double stockValue = 0;
        for (Medicine medicine : Main.medicines) stockValue += medicine.getPrice() * medicine.getQuantity();
        showMessage(String.format("Sales this run: %.2f EGP\nStock value: %.2f EGP", Main.salesTotal, stockValue));
    }

    private static void unlockAccount() {
        JComboBox<String> accounts = new JComboBox<>();
        for (User user : Main.users) if (user.isLocked()) accounts.addItem(user.getUsername());
        if (accounts.getItemCount() == 0) {
            showMessage("No locked accounts.");
            return;
        }
        if (JOptionPane.showConfirmDialog(null, accounts, "Account to unlock", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        User user = User.find(Main.users, (String) accounts.getSelectedItem());
        if (user == null) {
            showMessage("Account not found.");
            return;
        }
        user.unlock();
        Storage.saveUsers(Main.users);
        showMessage("Account unlocked.");
    }

    private static boolean createAccount(String role) {
        while (true) {
            String username = askText(role.equals("OWNER") ? "Create owner username" : "New assistant username");
            if (username == null) return false;
            if (!username.matches("[A-Za-z0-9_]{3,20}") || User.find(Main.users, username) != null) {
                showMessage("Username must be unique and use 3-20 letters, digits or underscores.");
                continue;
            }
            JPasswordField first = new JPasswordField();
            if (JOptionPane.showConfirmDialog(null, first, "New password", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
            String password = new String(first.getPassword());
            if (!User.isStrongPassword(password)) {
                showMessage("Use 8+ characters with uppercase, lowercase and a digit.");
                continue;
            }
            JPasswordField second = new JPasswordField();
            if (JOptionPane.showConfirmDialog(null, second, "Repeat password", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
            if (!password.equals(new String(second.getPassword()))) {
                showMessage("Passwords do not match.");
                continue;
            }
            Main.users.add(User.createNew(username, password, role));
            Storage.saveUsers(Main.users);
            showMessage(role.equals("OWNER") ? "Owner account created." : "Assistant account created.");
            return true;
        }
    }

    private static Medicine findMedicine(String prompt) {
        if (Main.medicines.isEmpty()) {
            showMessage("There are no medicines yet.");
            return null;
        }
        JComboBox<String> medicines = new JComboBox<>();
        for (Medicine medicine : Main.medicines) medicines.addItem(medicine.getName());
        if (JOptionPane.showConfirmDialog(null, medicines, prompt, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        return Medicine.find(Main.medicines, (String) medicines.getSelectedItem());
    }

    private static Integer askChoice(String prompt, int min, int max) {
        Integer[] values = new Integer[max - min + 1];
        for (int i = 0; i < values.length; i++) values[i] = min + i;
        JComboBox<Integer> choices = new JComboBox<>(values);
        if (JOptionPane.showConfirmDialog(null, choices, prompt, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        return (Integer) choices.getSelectedItem();
    }

    private static Integer askPositiveInt(String prompt) {
        String text = askText(prompt);
        if (text == null) return null;
        try {
            int value = Integer.parseInt(text);
            if (value > 0) return value;
        } catch (NumberFormatException ignored) { }
        showMessage("Enter a whole number greater than 0.");
        return null;
    }

    private static Double askDouble(String prompt, double min, double max) {
        String text = askText(prompt);
        if (text == null) return null;
        try {
            double value = Double.parseDouble(text);
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException ignored) { }
        showMessage("Enter a number from " + min + " to " + max + ".");
        return null;
    }

    private static String askText(String prompt) {
        String value = JOptionPane.showInputDialog(null, prompt);
        return value == null ? null : value.trim();
    }

    private static void showMessage(String message) {
        JOptionPane.showMessageDialog(null, message);
    }

    private static String formatMedicine(Medicine medicine) {
        return medicine.getName() + " qty: " + medicine.getQuantity() + " price: " + medicine.getPrice() +
                " | expires " + String.format("%02d/%d", medicine.getExpiryMonth(), medicine.getExpiryYear());
    }
}
