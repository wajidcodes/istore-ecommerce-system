package cDashboard;

import java.sql.*;
import java.util.ArrayList;

/**
 * Wishlist storage keyed by customer email and product title, the same
 * keys the cart uses. Standalone for now: not wired into the UI yet.
 */
public class WishlistService {
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/loginaccounts";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "YOUR_MYSQL_PASSWORD_HERE";

    private WishlistService() {
    }

    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void ensureTable() {
        String sql = "CREATE TABLE IF NOT EXISTS customerwishlist ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "customer_email VARCHAR(255) NOT NULL, "
                + "product_title VARCHAR(255) NOT NULL, "
                + "added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "UNIQUE KEY uq_customer_product (customer_email, product_title))";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean addToWishlist(String customerEmail, String productTitle) {
        if (customerEmail == null || customerEmail.trim().isEmpty()
                || productTitle == null || productTitle.trim().isEmpty()) {
            return false;
        }
        ensureTable();
        String sql = "INSERT IGNORE INTO customerwishlist (customer_email, product_title) VALUES (?, ?)";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, customerEmail.trim());
            pst.setString(2, productTitle.trim());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static java.util.List<String> getWishlist(String customerEmail) {
        java.util.List<String> titles = new ArrayList<>();
        if (customerEmail == null || customerEmail.trim().isEmpty()) {
            return titles;
        }
        ensureTable();
        String sql = "SELECT product_title FROM customerwishlist WHERE customer_email = ? ORDER BY added_at DESC";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, customerEmail.trim());
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    titles.add(rs.getString("product_title"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return titles;
    }

    public static boolean removeFromWishlist(String customerEmail, String productTitle) {
        if (customerEmail == null || customerEmail.trim().isEmpty()
                || productTitle == null || productTitle.trim().isEmpty()) {
            return false;
        }
        ensureTable();
        String sql = "DELETE FROM customerwishlist WHERE customer_email = ? AND product_title = ?";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, customerEmail.trim());
            pst.setString(2, productTitle.trim());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isInWishlist(String customerEmail, String productTitle) {
        if (customerEmail == null || customerEmail.trim().isEmpty()
                || productTitle == null || productTitle.trim().isEmpty()) {
            return false;
        }
        ensureTable();
        String sql = "SELECT 1 FROM customerwishlist WHERE customer_email = ? AND product_title = ? LIMIT 1";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, customerEmail.trim());
            pst.setString(2, productTitle.trim());
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
