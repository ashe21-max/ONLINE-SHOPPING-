package com.papantsh.onlineshop;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

import org.mindrot.jbcrypt.BCrypt;

public class DBHandler {

    private static final String URL = "jdbc:sqlite:online_shop.db";
    
    // Update these patterns in DBHandler class
private static final Pattern EMAIL_PATTERN = Pattern.compile(
    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
);
private static final Pattern USERNAME_PATTERN = Pattern.compile(
    "^(?=.*[A-Za-z])[A-Za-z0-9_]{3,30}$"  // Must contain at least one letter
);

    public static String getDbFilePath() {
        if (URL != null && URL.startsWith("jdbc:sqlite:")) return URL.substring("jdbc:sqlite:".length());
        return URL;
    }

    // Connect to SQLite
    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("DB Connection failed: " + e.getMessage());
            return null;
        }
    }

    // BCrypt password hashing
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verifyPassword(String plainPassword, String hashed) {
        if (hashed == null || hashed.isEmpty()) return false;
        return BCrypt.checkpw(plainPassword, hashed);
    }

    // Validate email format
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    // Validate username format
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }
    
    // Validate password format
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) return false;
        if (password.length() < 6 || password.length() > 10) return false;
        if (!password.matches(".*[A-Za-z].*")) return false; // Must have at least one letter
        if (!password.matches(".*\\d.*")) return false; // Must have at least one number
        return true;
    }

    // Check if email already exists
    public static boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error checking email existence: " + e.getMessage());
        }
        return false;
    }
    
    // Check if username already exists
    public static boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error checking username existence: " + e.getMessage());
        }
        return false;
    }
    
    // Register new user with validation
    public static boolean registerUser(String username, String email, String password) {
        // Validate inputs
        if (!isValidUsername(username)) {
            throw new IllegalArgumentException("Username must be 3-30 characters (letters, numbers, underscore)");
        }
        
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be 6-10 characters and contain both letters and numbers");
        }
        
        // Check uniqueness
        if (isUsernameExists(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        if (isEmailExists(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        
        // Insert new user
        String sql = "INSERT INTO users (username, email, password, role, created_at, active) VALUES (?, ?, ?, 'USER', datetime('now'), 1)";
        
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, email.trim());
            ps.setString(3, hashPassword(password));
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed") || e.getMessage().contains("Duplicate entry")) {
                if (e.getMessage().contains("username")) {
                    throw new IllegalArgumentException("Username already exists");
                } else if (e.getMessage().contains("email")) {
                    throw new IllegalArgumentException("Email already registered");
                }
            }
            System.out.println("Error registering user: " + e.getMessage());
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }

    // Legacy SHA-256 fallback (used to upgrade old passwords)
    private static String sha256Hex(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Create necessary tables
    public static void createTables() {
        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                email TEXT UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'USER',
                created_at TEXT DEFAULT (datetime('now'))
            );
        """;

        String productsTable = """
            CREATE TABLE IF NOT EXISTS products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                price REAL NOT NULL,
                category TEXT,
                stock INTEGER NOT NULL,
                active INTEGER NOT NULL DEFAULT 1,
                image_path TEXT,
                created_at TEXT DEFAULT (datetime('now'))
            );
        """;
        
        String categoriesTable = """
            CREATE TABLE IF NOT EXISTS categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            );
        """;
        
        String cartTable = """
            CREATE TABLE IF NOT EXISTS cart (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                product_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL
            );
        """;
        
        String ordersTable = """
            CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                total_price REAL,
                order_date TEXT DEFAULT (datetime('now')),
                status TEXT NOT NULL DEFAULT 'PENDING'
            );
        """;

        String orderItemsTable = """
            CREATE TABLE IF NOT EXISTS order_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                product_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                price REAL
            );
        """;
        
        String paymentsTable = """
            CREATE TABLE IF NOT EXISTS payments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                amount REAL NOT NULL,
                payment_method TEXT DEFAULT 'NOT_SELECTED',
                status TEXT DEFAULT 'PENDING',
                transaction_id TEXT UNIQUE,
                payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                confirmation_date TIMESTAMP,
                admin_notes TEXT,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
        """;

        String notificationsTable = """
            CREATE TABLE IF NOT EXISTS payment_notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                payment_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                message TEXT NOT NULL,
                type TEXT NOT NULL,
                is_read INTEGER DEFAULT 0,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
        """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(usersTable);
            stmt.execute(productsTable);
            stmt.execute(categoriesTable);
            stmt.execute(cartTable);
            stmt.execute(ordersTable);
            stmt.execute(orderItemsTable);
            stmt.execute(paymentsTable);               
            stmt.execute(notificationsTable);  
            System.out.println("All tables created successfully!");
        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }

        
    }
    
    public static void createPaymentsTable() {
        String paymentsTable = """
            CREATE TABLE IF NOT EXISTS payments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                amount REAL NOT NULL,
                payment_method TEXT DEFAULT 'NOT_SELECTED',
                status TEXT DEFAULT 'PENDING',
                transaction_id TEXT UNIQUE,
                payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                confirmation_date TIMESTAMP,
                admin_notes TEXT,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
            """;
        
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(paymentsTable);
            System.out.println("✅ Payments table created successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Error creating payments table: " + e.getMessage());
        }
    }

    // Add this method right after createPaymentsTable()
    public static void createPaymentNotificationsTable() {
        String notificationsTable = """
            CREATE TABLE IF NOT EXISTS payment_notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                payment_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                message TEXT NOT NULL,
                type TEXT NOT NULL,
                is_read INTEGER DEFAULT 0,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );
            """;
        
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(notificationsTable);
            System.out.println("✅ Payment notifications table created!");
        } catch (SQLException e) {
            System.out.println("❌ Error creating notifications table: " + e.getMessage());
        }
    }

    // Check login credentials
    public static boolean validateLogin(String username, String password) {
        String sql = "SELECT password FROM users WHERE (username = ? OR email = ?) AND active = 1";

        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username); // Allow login with email too
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return false; // username/email not found

            String storedHash = rs.getString("password");
            if (storedHash == null) return false;

            // If stored hash looks like bcrypt (starts with $2), verify using bcrypt
            if (storedHash.startsWith("$2")) {
                return verifyPassword(password, storedHash);
            }

            // Otherwise assume legacy SHA-256 hex digest: verify and upgrade to bcrypt
            String inputSha = sha256Hex(password);
            if (inputSha.equals(storedHash)) {
                // upgrade: compute bcrypt and update DB
                String newHash = hashPassword(password);
                try (PreparedStatement ups = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ? OR email = ?")) {
                    ups.setString(1, newHash);
                    ups.setString(2, username);
                    ups.setString(3, username);
                    ups.executeUpdate();
                } catch (SQLException ue) {
                    System.out.println("Failed to upgrade password hash: " + ue.getMessage());
                }
                return true;
            }

            return false;

        } catch (SQLException e) {
            System.out.println("Login validation error: " + e.getMessage());
            return false;
        }
    }

    // Fetch user by username or email
    public static User getUserByUsername(String usernameOrEmail) {
        String sql = "SELECT id, username, email, role, COALESCE(active,1) as active, created_at, profile_image, phone, address FROM users WHERE username = ? OR email = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameOrEmail);
            ps.setString(2, usernameOrEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        "" // don't expose password
                    );
                    try { u.setActive(rs.getInt("active") == 1); } catch (Exception ignored) {}
                    try { u.setCreatedAt(rs.getString("created_at")); } catch (Exception ignored) {}
                    try { u.setImagePath(rs.getString("profile_image")); } catch (Exception ignored) {}
                    try { u.setPhone(rs.getString("phone")); } catch (Exception ignored) {}
                    try { u.setAddress(rs.getString("address")); } catch (Exception ignored) {}
                    return u;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching user: " + e.getMessage());
        }
        return null;
    }

    public static Connection getConnection() {
        return connect();
    }
}