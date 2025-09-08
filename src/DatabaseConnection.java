import java.sql.*;

public class DatabaseConnection {
	
	private final String DB_URL = "jdbc:mysql://localhost:3306/studentdatabase";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "Shaid_1998";
    
    static String query;
    PreparedStatement pstmnt;
    Statement statement;
    ResultSet result;
    
    public Connection conn;
    
    public boolean connect() {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✓ Connection Successful!!!");
            return true; 
        } catch (Exception e) {
            System.err.println("✗ Connection failed: " + e.getMessage());
            return false; 
        }
    }
    
    public Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
            return conn;
        } catch (Exception e) {
            System.err.println("Error getting connection: " + e.getMessage());
            return null;
        }
    }
    
    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    


}
