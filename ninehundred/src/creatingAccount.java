import javax.swing.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class creatingAccount extends javax.swing.JFrame {

      private Login loginForm;

    public creatingAccount(Login loginForm) {
        this.loginForm = loginForm;
        initComponents();
        setLocationRelativeTo(null);
        
        // Add action listeners
        setupEventListeners();
    }
    
    private void setupEventListeners() {
        jButton1.addActionListener(e -> createAccount());
        jButton2.addActionListener(e -> cancelCreation());
        
        // Allow Enter key to create account from confirm password field
        ConfirmingPassword1.addActionListener(e -> createAccount());
    }
    
    private void createAccount() {
        String user = Username.getText().trim();
        String pass = new String(Password.getPassword());
        String confirmPass = new String(ConfirmingPassword1.getPassword());
        
        // Validation
        if (user.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all fields!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Username validation
        if (user.length() < 3) {
            JOptionPane.showMessageDialog(this,
                "Username must be at least 3 characters long!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Password validation
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this,
                "Password must be at least 6 characters long!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Password match validation
        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this,
                "Passwords do not match!\n\n" +
                "Please ensure both password fields contain the same password.",
                "Password Mismatch",
                JOptionPane.ERROR_MESSAGE);
            
            // Clear password fields
            Password.setText("");
            ConfirmingPassword1.setText("");
            Password.requestFocus();
            return;
        }
        
        // Check if username already exists
        if (usernameExists(user)) {
            JOptionPane.showMessageDialog(this,
                "Username '" + user + "' is already taken!\n\n" +
                "Please choose a different username.",
                "Username Unavailable",
                JOptionPane.WARNING_MESSAGE);
            Username.requestFocus();
            return;
        }
        
        // Create the account
        if (insertAccount(user, pass)) {
            JOptionPane.showMessageDialog(this,
                "✓ Account created successfully!\n\n" +
                "Username: " + user + "\n\n" +
                "You can now log in with your new credentials.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Return to login screen
            returnToLogin();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to create account!\n\n" +
                "Please try again or contact support.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean usernameExists(String username) {
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return false;
            
            String sql = "SELECT username FROM admin_accounts WHERE username = ?";
            pst = con.prepareStatement(sql);
            pst.setString(1, username);
            rs = pst.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error checking username: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            return true; // Assume exists to prevent duplicate attempts
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                DDatabaseConnection.closeConnection(con);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private boolean insertAccount(String username, String plainPassword) {
        Connection con = null;
        PreparedStatement pst = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed!",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // Hash the password
            String hashedPassword = hashPassword(plainPassword);
            
            // Insert new account
            String sql = "INSERT INTO admin_accounts (username, password, created_at) VALUES (?, ?, NOW())";
            pst = con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, hashedPassword);
            
            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error creating account: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            try {
                if (pst != null) pst.close();
                DDatabaseConnection.closeConnection(con);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // Hash password using SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password; // Fallback (not recommended for production)
        }
    }
    
    private void cancelCreation() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Cancel account creation?\n\n" +
            "All entered information will be lost.",
            "Confirm Cancel",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            returnToLogin();
        }
    }
    
    private void returnToLogin() {
        if (loginForm != null) {
            loginForm.setVisible(true);
        } else {
            new Login().setVisible(true);
        }
        this.dispose();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        Username = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        ConfirmingPassword1 = new javax.swing.JPasswordField();
        Password = new javax.swing.JPasswordField();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        Username.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UsernameActionPerformed(evt);
            }
        });

        jButton1.setText("Create Account");

        jLabel1.setText("Username");

        jLabel2.setText("Password");

        jLabel3.setText("Confirm Password");

        Password.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PasswordActionPerformed(evt);
            }
        });

        jButton2.setText("Cancel");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(303, 303, 303)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1)
                    .addComponent(jLabel3)
                    .addComponent(Password)
                    .addComponent(ConfirmingPassword1)
                    .addComponent(Username)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 158, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(308, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(97, 97, 97)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Username, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ConfirmingPassword1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1)
                .addGap(18, 18, 18)
                .addComponent(jButton2)
                .addContainerGap(161, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void UsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UsernameActionPerformed

    private void PasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_PasswordActionPerformed

   
  public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(creatingAccount.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new creatingAccount(null).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPasswordField ConfirmingPassword1;
    private javax.swing.JPasswordField Password;
    private javax.swing.JTextField Username;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
