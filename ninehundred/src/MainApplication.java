import javax.swing.*;

/**
 * Main Application Launcher
 * Smart Borrowing and Return System
 * 
 * This is the entry point of the application.
 * It ensures that users must log in before accessing the main system.
 */
public class MainApplication {
    
    public static void main(String[] args) {
        // Set the look and feel
        setLookAndFeel();
        
        // Launch the login screen
        SwingUtilities.invokeLater(() -> {
            // Start with login screen
            Login loginScreen = new Login();
            loginScreen.setVisible(true);
            
            // Display welcome message
            showWelcomeMessage();
        });
    }
    
    private static void setLookAndFeel() {
        try {
            // Try to set Nimbus look and feel
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            
            // Fallback to system look and feel if Nimbus not available
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
        } catch (Exception e) {
            // If setting look and feel fails, use default
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
    }
    
    private static void showWelcomeMessage() {
        // Optional: Show a welcome dialog
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null,
                "Welcome to Smart Borrowing and Return System!\n\n" +
                "Please log in to continue.\n\n" +
                "Default Test Credentials:\n" +
                "Username: admin\n" +
                "Password: admin123",
                "Welcome",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
}

/**
 * IMPORTANT SECURITY NOTES:
 * 
 * 1. NEVER instantiate Dhome directly without authentication
 *    - Always go through Login.java first
 *    
 * 2. Password Security:
 *    - Passwords are hashed using SHA-256
 *    - Never store plain text passwords
 *    - Never log passwords
 *    
 * 3. Session Management:
 *    - Login.java handles authentication
 *    - Only after successful authentication does Dhome open
 *    - Login window closes after successful authentication
 *    
 * 4. Database Connection:
 *    - Ensure DDatabaseConnection.java is properly configured
 *    - Use connection pooling for production
 *    - Always close connections in finally blocks
 *    
 * 5. For Production Deployment:
 *    - Remove the welcome message showing default credentials
 *    - Implement password complexity requirements
 *    - Add account lockout after failed attempts
 *    - Implement password reset functionality
 *    - Add session timeout
 *    - Log all authentication attempts
 *    - Use HTTPS for any web-based access
 *    - Consider using bcrypt instead of SHA-256 for stronger hashing
 */