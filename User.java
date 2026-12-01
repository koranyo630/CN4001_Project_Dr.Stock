import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;

// One user (owner or assistant). Only a hash of the password is stored.
public class User {

    private static final int MAX_ATTEMPTS = 3;

    private String username;
    private String salt;
    private String passwordHash;
    private String role; // "OWNER" or "ASSISTANT"
    private int failedAttempts;
    private boolean locked;

    public User(String username, String salt, String passwordHash,
                String role, int failedAttempts, boolean locked) {
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.role = role;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
    }

    // Makes a new user from a plain password (hashed straight away).
    public static User createNew(String username, String password, String role) {
        String salt = makeSalt();
        return new User(username, salt, hash(salt + password), role, 0, false);
    }

    public String getUsername() { return username; }
    public boolean isLocked() { return locked; }
    public boolean isOwner() { return role.equals("OWNER"); }

    // Checks the password. 3 wrong attempts lock the account.
    public boolean login(String password) {
        if (locked) {
            return false;
        }
        if (hash(salt + password).equals(passwordHash)) {
            failedAttempts = 0;
            return true;
        }
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            locked = true;
        }
        return false;
    }

    public void unlock() {
        locked = false;
        failedAttempts = 0;
    }

    // One line for users.csv
    public String toCsv() {
        return username + "," + salt + "," + passwordHash + "," + role + "," + failedAttempts + "," + locked;
    }

    // Finds a user by username. Returns null if not found.
    public static User find(ArrayList<User> list, String username) {
        for (User u : list) {
            if (u.username.equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    // At least 8 characters with a capital letter, a small letter and a digit.
    public static boolean isStrongPassword(String password) {
        boolean upper = false, lower = false, digit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            if (Character.isLowerCase(c)) lower = true;
            if (Character.isDigit(c)) digit = true;
        }
        return password.length() >= 8 && upper && lower && digit;
    }

    private static String makeSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    private static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hashing not available.");
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
