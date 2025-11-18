package src;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/student_registration";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "2007"; // Change this!
    
    private static Connection connection = null;
    
    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Load MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Establish connection
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✅ Database connected successfully!");
                ensureSchema(connection);
            } catch (ClassNotFoundException e) {
                System.out.println("❌ MySQL Driver not found: " + e.getMessage());
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("❌ Database connection failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("✅ Database connection closed.");
            } catch (SQLException e) {
                System.out.println("❌ Error closing connection: " + e.getMessage());
            }
        }
    }
    
    // Test connection
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private static void ensureSchema(Connection conn) {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "first_name VARCHAR(100) NOT NULL," +
                "last_name VARCHAR(100) NOT NULL," +
                "email VARCHAR(150) NOT NULL," +
                "phone VARCHAR(30) NULL," +
                "address TEXT NULL," +
                "gender VARCHAR(20) NULL," +
                "course VARCHAR(100) NULL," +
                "username VARCHAR(100) NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "UNIQUE KEY uq_email (email)," +
                "UNIQUE KEY uq_username (username)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        String createAdmins = "CREATE TABLE IF NOT EXISTS admins (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(100) NOT NULL UNIQUE," +
                "password VARCHAR(255) NOT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(createUsers);
            st.executeUpdate(createAdmins);
        } catch (SQLException ignored) {
        }

        // Seed default admin if none exists
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM admins")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO admins (username, password) VALUES (?, ?)")) {
                    ps.setString(1, "admin");
                    ps.setString(2, "admin123"); // NOTE: For demo only. Replace with hashed password later.
                    ps.executeUpdate();
                    System.out.println("✅ Seeded default admin (admin/admin123)");
                }
            }
        } catch (SQLException ignored) {
        }
    }
}