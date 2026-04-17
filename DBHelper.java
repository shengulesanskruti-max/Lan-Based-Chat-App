import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Unit 4: JDBC (Database Connectivity)
public class DBHelper {
    // Server machine's LAN IP — only the HOST PC runs MySQL
    // All clients (other laptops) connect to THIS machine's database
    private static final String BASE_URL = "jdbc:mysql://10.216.43.89:3306/";
    private static final String DB_NAME = "chatdb";
    private static final String URL = BASE_URL + DB_NAME;
    private static final String USER = "root"; 
    private static final String PASSWORD = "Sans@12345678"; 

    // Auto-initialize Database and Tables so it's not predefined!
    public static void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // 1. Connect to MySQL server without selecting a database
            try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }

            // 2. Connect to the newly created (or existing) chatdb to create tables
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "username VARCHAR(50) NOT NULL UNIQUE, " +
                        "password VARCHAR(255) NOT NULL)";
                stmt.executeUpdate(createUsersTable);

                String createMessagesTable = "CREATE TABLE IF NOT EXISTS messages (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "sender VARCHAR(50), " +
                        "message TEXT, " +
                        "timestamp DATETIME)";
                stmt.executeUpdate(createMessagesTable);
            }
            System.out.println("Database and tables initialized successfully.");
        } catch (Exception e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Register a new user
    public static boolean registerUser(String username, String password) {
        String query = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true; // Registration successful
        } catch (SQLException e) {
            // Probably a duplicate username
            e.printStackTrace();
            return false;
        }
    }

    public static boolean validateUser(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); 
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void saveMessage(String sender, String message) {
        String query = "INSERT INTO messages (sender, message, timestamp) VALUES (?, ?, NOW())";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, sender);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<String> getChatHistory() {
        List<String> history = new ArrayList<>();
        String query = "SELECT sender, message, timestamp FROM messages ORDER BY timestamp ASC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String sender = rs.getString("sender");
                String msg = rs.getString("message");
                String timestamp = rs.getString("timestamp");
                history.add("[" + timestamp + "] " + sender + ": " + msg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }
}
