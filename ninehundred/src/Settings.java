import javax.swing.*;
import java.sql.*;
import java.io.FileOutputStream;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Settings extends javax.swing.JFrame {

    private Dhome home;
    
    public Settings() {
        this(null);
    }
    
    public Settings(Dhome home) {
        this.home = home;
        initComponents();
           setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setupEventListeners();
    }
    
    private void setupEventListeners() {
        jButton2.addActionListener(e -> downloadAllData());
        jButton1.addActionListener(e -> removeAllData());
        jButton3.addActionListener(e -> performLogout());
    }
    
    /**
     * Download all data to PDF
     */
    private void downloadAllData() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Download all system data to PDF?\n\n" +
            "This will include:\n" +
            "• All Users\n" +
            "• All Items\n" +
            "• All Borrow History",
            "Confirm Download",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Show file chooser
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        fileChooser.setSelectedFile(new java.io.File("SystemReport_" + timestamp + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            
            // Ensure .pdf extension
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            if (generatePDFReport(filePath)) {
                JOptionPane.showMessageDialog(this,
                    "✓ Data exported successfully!\n\n" +
                    "File saved to:\n" + filePath,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    /**
     * Generate comprehensive PDF report
     */
    private boolean generatePDFReport(String filePath) {
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("Smart Borrowing & Return System\nComplete Data Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);
            
            // Timestamp
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
            Paragraph timestamp = new Paragraph("Generated: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), normalFont);
            timestamp.setAlignment(Element.ALIGN_CENTER);
            timestamp.setSpacingAfter(20);
            document.add(timestamp);
            
            // Users Section
            addUsersSection(document);
            
            // Items Section
            addItemsSection(document);
            
            // Borrow History Section
            addBorrowHistorySection(document);
            
            document.close();
            return true;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error generating PDF: " + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }
    
    private void addUsersSection(Document document) throws DocumentException {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
        Paragraph header = new Paragraph("All Users", headerFont);
        header.setSpacingBefore(10);
        header.setSpacingAfter(10);
        document.add(header);
        
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;
            
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);
            
            // Headers
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            PdfPCell cell = new PdfPCell(new Phrase("User ID", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Name", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Contact", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Age", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
            
            // Data
            String sql = "SELECT user_id, name, contact, age FROM user_table ORDER BY user_id";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            while (rs.next()) {
                table.addCell(new Phrase(rs.getString("user_id"), dataFont));
                table.addCell(new Phrase(rs.getString("name"), dataFont));
                table.addCell(new Phrase(rs.getString("contact"), dataFont));
                table.addCell(new Phrase(rs.getString("age"), dataFont));
            }
            
            document.add(table);
            
        } catch (SQLException e) {
            e.printStackTrace();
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
    
    private void addItemsSection(Document document) throws DocumentException {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
        Paragraph header = new Paragraph("All Items", headerFont);
        header.setSpacingBefore(10);
        header.setSpacingAfter(10);
        document.add(header);
        
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;
            
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);
            
            // Headers
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            PdfPCell cell = new PdfPCell(new Phrase("Item ID", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Item Name", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Model", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            table.addCell(cell);
            
            cell = new PdfPCell(new Phrase("Status", tableHeaderFont));
            cell.setBackgroundColor(BaseColor.DARK_GRAY);
            table.addCell(cell);
            
            // Data
            String sql = "SELECT item_id, item_name, model, status FROM item_table ORDER BY item_id";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            while (rs.next()) {
                table.addCell(new Phrase(rs.getString("item_id"), dataFont));
                table.addCell(new Phrase(rs.getString("item_name"), dataFont));
                table.addCell(new Phrase(rs.getString("model"), dataFont));
                table.addCell(new Phrase(rs.getString("status"), dataFont));
            }
            
            document.add(table);
            
        } catch (SQLException e) {
            e.printStackTrace();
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
    
    private void addBorrowHistorySection(Document document) throws DocumentException {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
        Paragraph header = new Paragraph("Borrow History", headerFont);
        header.setSpacingBefore(10);
        header.setSpacingAfter(10);
        document.add(header);
        
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;
            
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);
            
            // Headers
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
            String[] headers = {"User", "Item", "Model", "Borrow Date", "Due Date", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
                cell.setBackgroundColor(BaseColor.DARK_GRAY);
                table.addCell(cell);
            }
            
            // Data
            String sql = "SELECT u.name, i.item_name, i.model, b.borrow_date, b.due_date, b.status " +
                        "FROM borrow_table b " +
                        "JOIN user_table u ON b.user_id = u.user_id " +
                        "JOIN item_table i ON b.item_id = i.item_id " +
                        "ORDER BY b.borrow_date DESC";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
            while (rs.next()) {
                table.addCell(new Phrase(rs.getString("name"), dataFont));
                table.addCell(new Phrase(rs.getString("item_name"), dataFont));
                table.addCell(new Phrase(rs.getString("model"), dataFont));
                table.addCell(new Phrase(rs.getDate("borrow_date").toString(), dataFont));
                table.addCell(new Phrase(rs.getDate("due_date").toString(), dataFont));
                table.addCell(new Phrase(rs.getString("status"), dataFont));
            }
            
            document.add(table);
            
        } catch (SQLException e) {
            e.printStackTrace();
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
    
    /**
     * Remove all data from the system
     */
    private void removeAllData() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "⚠️ WARNING: DANGEROUS OPERATION!\n\n" +
            "This will PERMANENTLY DELETE ALL DATA:\n" +
            "• All Users\n" +
            "• All Items\n" +
            "• All Borrow Records\n\n" +
            "This action CANNOT be undone!\n\n" +
            "Are you absolutely sure?",
            "Confirm Data Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.ERROR_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Double confirmation
        String verification = JOptionPane.showInputDialog(this,
            "Type 'DELETE ALL' to confirm this action:",
            "Final Confirmation",
            JOptionPane.WARNING_MESSAGE);
        
        if (verification == null || !verification.equals("DELETE ALL")) {
            JOptionPane.showMessageDialog(this,
                "Operation cancelled. No data was deleted.",
                "Cancelled",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Connection con = null;
        Statement stmt = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;
            
            con.setAutoCommit(false);
            stmt = con.createStatement();
            
            // Delete in correct order (respect foreign keys)
            stmt.executeUpdate("DELETE FROM borrow_table");
            stmt.executeUpdate("DELETE FROM item_table");
            stmt.executeUpdate("DELETE FROM user_table");
            
            con.commit();
            
            JOptionPane.showMessageDialog(this,
                "✓ All data has been permanently deleted!\n\n" +
                "The system has been reset to empty state.",
                "Data Deleted",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh dashboard if available
            if (home != null) {
                home.refreshTable();
                home.loadDashboardData();
            }
            
        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this,
                "Error deleting data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (con != null) {
                    con.setAutoCommit(true);
                    DDatabaseConnection.closeConnection(con);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Logout from the system
     */
    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Clear authentication
            Dhome.setAuthenticated(false);
            
            JOptionPane.showMessageDialog(this,
                "You have been logged out successfully.\n\n" +
                "Thank you for using the system!",
                "Logged Out",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close all windows
            this.dispose();
            if (home != null) {
                home.dispose();
            }
            
            // Show login screen
            SwingUtilities.invokeLater(() -> new Login().setVisible(true));
        }}

  
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        returnbtn1 = new javax.swing.JButton();
        borrowbtn1 = new javax.swing.JButton();
        adduserbtn1 = new javax.swing.JButton();
        additembtn1 = new javax.swing.JButton();
        dashbtn = new javax.swing.JButton();
        Historybtn1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel3.setBackground(new java.awt.Color(44, 62, 80));

        returnbtn1.setBackground(new java.awt.Color(44, 62, 80));
        returnbtn1.setForeground(new java.awt.Color(255, 255, 255));
        returnbtn1.setText("RETURN");
        returnbtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                returnbtn1ActionPerformed(evt);
            }
        });

        borrowbtn1.setBackground(new java.awt.Color(44, 62, 80));
        borrowbtn1.setForeground(new java.awt.Color(255, 255, 255));
        borrowbtn1.setText("BORROW");
        borrowbtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                borrowbtn1ActionPerformed(evt);
            }
        });

        adduserbtn1.setBackground(new java.awt.Color(44, 62, 80));
        adduserbtn1.setForeground(new java.awt.Color(255, 255, 255));
        adduserbtn1.setText("Add User");
        adduserbtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adduserbtn1ActionPerformed(evt);
            }
        });

        additembtn1.setBackground(new java.awt.Color(44, 62, 80));
        additembtn1.setForeground(new java.awt.Color(255, 255, 255));
        additembtn1.setText("Add Item");
        additembtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                additembtn1ActionPerformed(evt);
            }
        });

        dashbtn.setBackground(new java.awt.Color(44, 62, 80));
        dashbtn.setForeground(new java.awt.Color(255, 255, 255));
        dashbtn.setText("Dashboard");
        dashbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dashbtnActionPerformed(evt);
            }
        });

        Historybtn1.setBackground(new java.awt.Color(44, 62, 80));
        Historybtn1.setForeground(new java.awt.Color(255, 255, 255));
        Historybtn1.setText("Settings");
        Historybtn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Historybtn1ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Smart Borrowing");

        jLabel13.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("And");

        jLabel14.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Return System");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(returnbtn1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(borrowbtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(adduserbtn1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(additembtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(dashbtn, javax.swing.GroupLayout.DEFAULT_SIZE, 273, Short.MAX_VALUE)
            .addComponent(Historybtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addComponent(jLabel13)
                        .addGap(83, 83, 83))
                    .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(15, 15, 15)))
                .addGap(39, 39, 39))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addGap(53, 53, 53)
                .addComponent(dashbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(borrowbtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(returnbtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(adduserbtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(additembtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Historybtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(613, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jButton2.setBackground(new java.awt.Color(51, 255, 51));
        jButton2.setText("Download All Data");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 285, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jButton1.setBackground(new java.awt.Color(255, 0, 0));
        jButton1.setText("Remove All Data");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 273, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(120, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jButton3.setBackground(new java.awt.Color(255, 0, 0));
        jButton3.setText("Log Out");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(129, 129, 129)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 268, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(1047, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(235, 235, 235))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void returnbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_returnbtn1ActionPerformed
          new RReturn(home).setVisible(true);
    }//GEN-LAST:event_returnbtn1ActionPerformed

    private void borrowbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowbtn1ActionPerformed
    new BBorrow(home).setVisible(true);
    }//GEN-LAST:event_borrowbtn1ActionPerformed

    private void adduserbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adduserbtn1ActionPerformed
        new AAddUser(home).setVisible(true);
    }//GEN-LAST:event_adduserbtn1ActionPerformed

    private void additembtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_additembtn1ActionPerformed
       new AAdditem(home).setVisible(true);
    }//GEN-LAST:event_additembtn1ActionPerformed

    private void dashbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashbtnActionPerformed
          if (home != null) {
            home.setVisible(true);
            home.toFront();
        }
    }//GEN-LAST:event_dashbtnActionPerformed

    private void Historybtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Historybtn1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_Historybtn1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Settings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Settings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Settings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Settings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Settings().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Historybtn1;
    private javax.swing.JButton additembtn1;
    private javax.swing.JButton adduserbtn1;
    private javax.swing.JButton borrowbtn1;
    private javax.swing.JButton dashbtn;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JButton returnbtn1;
    // End of variables declaration//GEN-END:variables
}
