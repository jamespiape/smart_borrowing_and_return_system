import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import java.util.Properties;

/**
 * Improved Database Connection Handler
 * Provides robust connection management with better error handling
 * and connection validation
 */
public class DDatabaseConnection {
    
    // Database connection parameters
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "system_borrowing";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    // Build complete URL
    private static final String DB_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + 
                                        "/" + DB_NAME + 
                                        "?useSSL=false" +
                                        "&serverTimezone=UTC" +
                                        "&allowPublicKeyRetrieval=true" +
                                        "&useUnicode=true" +
                                        "&characterEncoding=UTF-8";
    
    // Connection properties for better configuration
    private static Properties getConnectionProperties() {
        Properties props = new Properties();
        props.setProperty("user", DB_USER);
        props.setProperty("password", DB_PASSWORD);
        props.setProperty("useSSL", "false");
        props.setProperty("autoReconnect", "true");
        props.setProperty("maxReconnects", "3");
        props.setProperty("initialTimeout", "2");
        return props;
    }
    
    /**
     * Establishes and returns a database connection with improved error handling
     * @return Connection object or null if connection fails
     */
    public static Connection getConnection() {
        Connection con = null;
        
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Create connection with properties
            con = DriverManager.getConnection(DB_URL, getConnectionProperties());
            
            // Validate connection
            if (con != null && !con.isClosed()) {
                // Set transaction isolation level
                con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                return con;
            }
            
        } catch (ClassNotFoundException e) {
            showError("MySQL JDBC Driver not found!\n" +
                     "Please ensure mysql-connector-java is in your classpath.\n\n" +
                     "Error: " + e.getMessage(),
                     "Driver Error");
            e.printStackTrace();
            
        } catch (SQLException e) {
            String errorMessage = buildSQLErrorMessage(e);
            showError(errorMessage, "Connection Error");
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Builds a user-friendly error message from SQLException
     */
    private static String buildSQLErrorMessage(SQLException e) {
        StringBuilder msg = new StringBuilder("Database connection failed!\n\n");
        
        // Check common error codes
        int errorCode = e.getErrorCode();
        switch (errorCode) {
            case 0:
                msg.append("Cause: MySQL server is not running or not accessible.\n");
                msg.append("Solution: Please start MySQL server (XAMPP/WAMP/MySQL Service).");
                break;
            case 1044:
            case 1045:
                msg.append("Cause: Access denied for user '").append(DB_USER).append("'\n");
                msg.append("Solution: Check username and password in DDatabaseConnection.java");
                break;
            case 1049:
                msg.append("Cause: Database '").append(DB_NAME).append("' does not exist.\n");
                msg.append("Solution: Create the database using the provided SQL script.");
                break;
            default:
                msg.append("Error Code: ").append(errorCode).append("\n");
                msg.append("Message: ").append(e.getMessage());
        }
        
        return msg.toString();
    }
    
    /**
     * Safely closes a database connection
     * @param con Connection to close
     */
    public static void closeConnection(Connection con) {
        if (con != null) {
            try {
                if (!con.isClosed()) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Safely closes a Statement
     * @param stmt Statement to close
     */
    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }
    
    /**
     * Tests if database connection is working
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        Connection con = getConnection();
        boolean success = (con != null);
        closeConnection(con);
        return success;
    }
    
    /**
     * Validates that all required tables exist
     * @return true if all tables exist, false otherwise
     */
    public static boolean validateDatabaseSchema() {
        Connection con = null;
        try {
            con = getConnection();
            if (con == null) return false;
            
            String[] requiredTables = {"user_table", "item_table", "borrow_table"};
            
            for (String table : requiredTables) {
                Statement stmt = con.createStatement();
                stmt.executeQuery("SELECT 1 FROM " + table + " LIMIT 1");
                stmt.close();
            }
            
            return true;
            
        } catch (SQLException e) {
            showError("Database schema validation failed!\n" +
                     "Required tables may be missing.\n" +
                     "Please run the database setup script.\n\n" +
                     "Error: " + e.getMessage(),
                     "Schema Error");
            return false;
        } finally {
            closeConnection(con);
        }
    }
    
    /**
     * Gets database information
     * @return String containing database info or error message
     */
    public static String getDatabaseInfo() {
        Connection con = null;
        try {
            con = getConnection();
            if (con == null) return "Connection failed";
            
            java.sql.DatabaseMetaData meta = con.getMetaData();
            return String.format("Connected to: %s\nVersion: %s\nDriver: %s %s",
                meta.getDatabaseProductName(),
                meta.getDatabaseProductVersion(),
                meta.getDriverName(),
                meta.getDriverVersion());
                
        } catch (SQLException e) {
            return "Error getting database info: " + e.getMessage();
        } finally {
            closeConnection(con);
        }
    }
    
    /**
     * Shows error dialog (can be disabled in production)
     */
    private static void showError(String message, String title) {
        // In production, you might want to log this instead of showing dialogs
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Test method to verify database connection and schema
     */
    public static void main(String[] args) {
        System.out.println("=== Database Connection Test ===");
        System.out.println("\nTesting connection...");
        
        if (testConnection()) {
            System.out.println("✓ Connection successful!");
            System.out.println("\n" + getDatabaseInfo());
            
            System.out.println("\nValidating schema...");
            if (validateDatabaseSchema()) {
                System.out.println("✓ Database schema is valid!");
            } else {
                System.out.println("✗ Database schema validation failed!");
            }
        } else {
            System.out.println("✗ Connection failed!");
        }
    }
}