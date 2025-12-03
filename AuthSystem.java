import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class AuthSystem {

    private static final String USERS_FILE = "users.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ensureUsersFileExists();

        while (true) {
            System.out.println("\n===== Login & Authentication System =====");
            System.out.println("1. Sign Up");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice (1-3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    signUp(scanner);
                    break;
                case "2":
                    login(scanner);
                    break;
                case "3":
                    System.out.println("Exiting... Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please choose 1, 2, or 3.");
            }
        }
    }

    private static void ensureUsersFileExists() {
        try {
            File file = new File(USERS_FILE);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Error creating users file: " + e.getMessage());
        }
    }

    private static void signUp(Scanner scanner) {
        System.out.println("\n--- Sign Up ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }

        if (userExists(username)) {
            System.out.println("User already exists. Please choose a different username.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }

        String hashedPassword = hashPassword(password);

        if (hashedPassword == null) {
            System.out.println("Error hashing password. Try again.");
            return;
        }

        boolean saved = saveUser(username, hashedPassword);

        if (saved) {
            System.out.println("✅ User registered successfully!");
        } else {
            System.out.println("❌ Error saving user data.");
        }
    }

    private static void login(Scanner scanner) {
        System.out.println("\n--- Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        String hashedPassword = hashPassword(password);

        if (hashedPassword == null) {
            System.out.println("Error hashing password. Try again.");
            return;
        }

        Map<String, String> users = loadUsers();
        String storedHash = users.get(username);

        if (storedHash == null) {
            System.out.println("❌ No such user found.");
            return;
        }

        if (storedHash.equals(hashedPassword)) {
            System.out.println("✅ Login successful! Welcome, " + username + ".");
        } else {
            System.out.println("❌ Incorrect password.");
        }
    }

    private static boolean userExists(String username) {
        Map<String, String> users = loadUsers();
        return users.containsKey(username);
    }

    private static Map<String, String> loadUsers() {
        Map<String, String> users = new HashMap<>();

        try {
            List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    users.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
        }

        return users;
    }

    private static boolean saveUser(String username, String hashedPassword) {
        try (FileWriter fw = new FileWriter(USERS_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            out.println(username + ":" + hashedPassword);
            return true;
        } catch (IOException e) {
            System.out.println("Error writing user to file: " + e.getMessage());
            return false;
        }
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();

            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            System.out.println("Hashing algorithm not found: " + e.getMessage());
            return null;
        }
    }
}
