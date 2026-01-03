
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.time.LocalDate;
public class BBorrow extends javax.swing.JFrame {
      private Dhome home;
    private boolean isUpdating = false; // Flag to prevent recursive updates

    public BBorrow(Dhome home) {
        initComponents();
           setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.home = home;
        setLocationRelativeTo(null);
        refreshBorrowTable();
        setupAutoLoadListeners(); 
        borrowTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBorrow();
            }
        });
    }
    
    private void setupAutoLoadListeners() {
        // USER NAME → USER ID
        userNameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { load(); }

            private void load() {
                if (!isUpdating) {
                    // Use SwingUtilities.invokeLater to defer the update
                    SwingUtilities.invokeLater(() -> loadUserByName(userNameField.getText().trim()));
                }
            }
        });

        // ITEM ID → ITEM NAME + MODEL + STATUS
        itemIdField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { load(); }

            private void load() {
                if (!isUpdating) {
                    SwingUtilities.invokeLater(() -> loadItemById(itemIdField.getText().trim()));
                }
            }
        });

        // ITEM NAME → ITEM ID + MODEL + STATUS
        itemNameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { load(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { load(); }

            private void load() {
                if (!isUpdating) {
                    SwingUtilities.invokeLater(() -> loadItemByName(itemNameField.getText().trim()));
                }
            }
        });
    }

    private void loadSelectedBorrow() {
        int row = borrowTable.getSelectedRow();
        if (row == -1) return;

        String userName = borrowTable.getValueAt(row, 1).toString();
        String itemName = borrowTable.getValueAt(row, 2).toString();
        String model = borrowTable.getValueAt(row, 3).toString();
        String status = borrowTable.getValueAt(row, 6).toString();

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            isUpdating = true; // Prevent listener triggers

            // Load user ID
            pst = con.prepareStatement("SELECT user_id FROM user_table WHERE name = ?");
            pst.setString(1, userName);
            rs = pst.executeQuery();

            if (rs.next()) {
                userIdField.setText(rs.getString("user_id"));
                userNameField.setText(userName);
            }

            rs.close();
            pst.close();

            // Load item ID
            pst = con.prepareStatement(
                "SELECT item_id FROM item_table WHERE item_name = ? AND model = ?"
            );
            pst.setString(1, itemName);
            pst.setString(2, model);
            rs = pst.executeQuery();

            if (rs.next()) {
                itemIdField.setText(rs.getString("item_id"));
                itemNameField.setText(itemName);
                modelField.setText(model);
                statusComboBox.setSelectedItem(status);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading selection: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            isUpdating = false; // Re-enable listeners
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                DDatabaseConnection.closeConnection(con);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void refreshBorrowTable() {
        DefaultTableModel model = (DefaultTableModel) borrowTable.getModel();
        model.setRowCount(0);

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            String sql = "SELECT b.borrow_id,u.name, i.item_name, i.model, b.borrow_date, b.due_date, b.status " +
                        "FROM borrow_table b " +
                        "JOIN user_table u ON b.user_id = u.user_id " +
                        "JOIN item_table i ON b.item_id = i.item_id " +
                        "WHERE b.status='Borrowed' " +
                        "ORDER BY b.borrow_date DESC";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("borrow_id"),
                    rs.getString("name"),
                    rs.getString("item_name"),
                    rs.getString("model"),
                    rs.getDate("due_date"),
                    rs.getDate("borrow_date"),
                    rs.getString("status")
                });
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading borrows: " + e.getMessage());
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
    
    // ================= USER AUTO-LOAD =================
    private void loadUserByName(String name) {
        if (name.isEmpty()) {
            if (!isUpdating) {
                isUpdating = true;
                userIdField.setText("");
                isUpdating = false;
            }
            return;
        }

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            pst = con.prepareStatement("SELECT user_id FROM user_table WHERE name = ?");
            pst.setString(1, name);
            rs = pst.executeQuery();

            isUpdating = true; // Prevent recursive updates
            if (rs.next()) {
                userIdField.setText(rs.getString("user_id"));
            } else {
                userIdField.setText("");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "User lookup failed: " + e.getMessage());
        } finally {
            isUpdating = false;
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                DDatabaseConnection.closeConnection(con);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ================= ITEM AUTO-LOAD BY ID =================
    private void loadItemById(String id) {
        if (id.isEmpty()) {
            if (!isUpdating) {
                isUpdating = true;
                itemNameField.setText("");
                modelField.setText("");
                statusComboBox.setSelectedIndex(0);
                isUpdating = false;
            }
            return;
        }

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            pst = con.prepareStatement(
                "SELECT item_name, model, status FROM item_table WHERE item_id = ?"
            );
            pst.setInt(1, Integer.parseInt(id));
            rs = pst.executeQuery();

            isUpdating = true; // Prevent recursive updates
            if (rs.next()) {
                itemNameField.setText(rs.getString("item_name"));
                modelField.setText(rs.getString("model"));
                statusComboBox.setSelectedItem(rs.getString("status"));
            } else {
                itemNameField.setText("");
                modelField.setText("");
                statusComboBox.setSelectedIndex(0);
            }

        } catch (NumberFormatException e) {
            // Invalid number format - silently ignore during typing
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Item lookup failed: " + e.getMessage());
        } finally {
            isUpdating = false;
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                DDatabaseConnection.closeConnection(con);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ================= ITEM AUTO-LOAD BY NAME =================
    private void loadItemByName(String name) {
        if (name.isEmpty()) {
            if (!isUpdating) {
                isUpdating = true;
                itemIdField.setText("");
                modelField.setText("");
                statusComboBox.setSelectedIndex(0);
                isUpdating = false;
            }
            return;
        }

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            pst = con.prepareStatement(
                "SELECT item_id, model, status FROM item_table WHERE item_name = ?"
            );
            pst.setString(1, name);
            rs = pst.executeQuery();

            isUpdating = true; // Prevent recursive updates
            if (rs.next()) {
                itemIdField.setText(rs.getString("item_id"));
                modelField.setText(rs.getString("model"));
                statusComboBox.setSelectedItem(rs.getString("status"));
            } else {
                itemIdField.setText("");
                modelField.setText("");
                statusComboBox.setSelectedIndex(0);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Item lookup failed: " + e.getMessage());
        } finally {
            isUpdating = false;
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
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        returnbtn1 = new javax.swing.JButton();
        borrowbtn1 = new javax.swing.JButton();
        adduserbtn1 = new javax.swing.JButton();
        additembtn1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        dashbtn = new javax.swing.JButton();
        Historybtn1 = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        modelField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        userIdField = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        userNameField = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        itemnameField4 = new javax.swing.JTextField();
        borrowBtn = new javax.swing.JButton();
        jLabel25 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        daysField = new javax.swing.JTextField();
        statusComboBox = new javax.swing.JComboBox<>();
        itemIdField = new javax.swing.JTextField();
        itemNameField = new javax.swing.JTextField();
        cancel = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        borrowTable = new javax.swing.JTable();
        jLabel10 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        searchbtn = new javax.swing.JButton();
        searchField = new javax.swing.JTextField();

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

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));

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

        jLabel22.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setText("Return System");

        jLabel23.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(255, 255, 255));
        jLabel23.setText("And");

        jLabel24.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(255, 255, 255));
        jLabel24.setText("Smart Borrowing");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(returnbtn1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(borrowbtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(adduserbtn1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(additembtn1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addComponent(jLabel23)
                        .addGap(83, 83, 83))
                    .addComponent(jLabel22, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addGap(15, 15, 15)))
                .addGap(37, 37, 37))
            .addComponent(dashbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(Historybtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addComponent(jLabel1))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(jLabel24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel23)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel22)))
                .addGap(55, 55, 55)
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
                .addComponent(Historybtn1, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setBackground(new java.awt.Color(0, 0, 0));
        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Item Details");

        jLabel2.setText("ITEM NAME:");

        jLabel3.setText("MODEL:");

        modelField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modelFieldActionPerformed(evt);
            }
        });

        jLabel4.setText("STATUS:");

        jLabel8.setText("Name");

        userNameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                userNameFieldActionPerformed(evt);
            }
        });

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("User Information");

        jLabel5.setText("Id");

        jLabel13.setText("Date");

        itemnameField4.setText("Automatically Add");
        itemnameField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemnameField4ActionPerformed(evt);
            }
        });

        borrowBtn.setBackground(new java.awt.Color(102, 255, 51));
        borrowBtn.setText("borrow");
        borrowBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                borrowBtnActionPerformed(evt);
            }
        });

        jLabel25.setText("Day(s) of Borrow");

        jLabel20.setText("Item Id");

        daysField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                daysFieldActionPerformed(evt);
            }
        });

        statusComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Available", "Not Available" }));

        cancel.setBackground(new java.awt.Color(204, 204, 204));
        cancel.setText("Cancel");
        cancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(borrowBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
                            .addComponent(modelField)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(userIdField, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(itemnameField4)
                            .addComponent(userNameField, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
                            .addComponent(daysField, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
                            .addComponent(statusComboBox, 0, 340, Short.MAX_VALUE)
                            .addComponent(itemIdField)
                            .addComponent(itemNameField)
                            .addComponent(cancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(userIdField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(userNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(itemnameField4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(daysField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(itemIdField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(2, 2, 2)
                .addComponent(itemNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(modelField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(statusComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(borrowBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cancel, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11)
                .addContainerGap(80, Short.MAX_VALUE))
        );

        borrowTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Number", "Name", "Item", "Model", "Due Date", "Date Borrow", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, true, true, true, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(borrowTable);

        jLabel10.setBackground(new java.awt.Color(0, 0, 0));
        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel10.setText("Borrow Details");

        searchbtn.setText("Search");
        searchbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchbtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 333, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(searchbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(searchField, javax.swing.GroupLayout.Alignment.TRAILING)
            .addComponent(searchbtn, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(111, 111, 111)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1070, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(1313, 1313, 1313))
                            .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(207, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addGap(157, 157, 157)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addGap(0, 76, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents


    private void returnbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_returnbtn1ActionPerformed
       new RReturn(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_returnbtn1ActionPerformed
  private void saveBtnActionPerformed(java.awt.event.ActionEvent evt) {                                        
    
    String name = itemNameField.getText().trim();   // item name
    String model = modelField.getText().trim();     // model
    String status = statusComboBox.getSelectedItem().toString(); // status

    if (name.isEmpty() || model.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill in all fields");
        return;
    }
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/system_borrowing",
                "root",
                ""
            );

            String sql = "INSERT INTO item_table(item_name, model, status) VALUES(?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, model);
            pst.setString(3, status);
            pst.executeUpdate();

            con.close();
            JOptionPane.showMessageDialog(this, "Item added successfully!");

            home.refreshTable(); // Refresh the table in Home
            this.dispose();      // Close Additem window
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }          
    private void borrowbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowbtn1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_borrowbtn1ActionPerformed

    private void adduserbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adduserbtn1ActionPerformed
        new AAddUser(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_adduserbtn1ActionPerformed

    private void additembtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_additembtn1ActionPerformed
        new AAdditem(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_additembtn1ActionPerformed

    private void modelFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modelFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_modelFieldActionPerformed

    private void userNameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_userNameFieldActionPerformed
        
    }//GEN-LAST:event_userNameFieldActionPerformed

    private void itemnameField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemnameField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_itemnameField4ActionPerformed

    private void borrowBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowBtnActionPerformed
         String userIdStr = userIdField.getText().trim();
        String userName = userNameField.getText().trim();
        String itemIdStr = itemIdField.getText().trim();
        String itemName = itemNameField.getText().trim();
        String model = modelField.getText().trim();
        String daysStr = daysField.getText().trim();
        String selectedStatus = statusComboBox.getSelectedItem().toString();

        // Validation: Check all required fields
        if (userIdStr.isEmpty() || userName.isEmpty() || itemIdStr.isEmpty() || 
            itemName.isEmpty() || model.isEmpty() || daysStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill in all fields!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validation: Status must be "Available" to borrow
        if (!selectedStatus.equals("Available")) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Cannot borrow this item!\n\n" +
                "The item status must be 'Available' to proceed with borrowing.\n" +
                "Current status: '" + selectedStatus + "'\n\n" +
                "Please select an available item or change the status to 'Available'.",
                "Invalid Status", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse and validate numeric fields
        int userId, itemId, days;
        try {
            userId = Integer.parseInt(userIdStr);
            itemId = Integer.parseInt(itemIdStr);
            days = Integer.parseInt(daysStr);
            
            if (days <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Days to borrow must be greater than 0!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers for User ID, Item ID, and Days!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Calculate due date
        LocalDate dueDate = LocalDate.now().plusDays(days);

        Connection con = null;
        PreparedStatement pst1 = null;
        PreparedStatement pst2 = null;
        PreparedStatement pst3 = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            con.setAutoCommit(false);

            // Verify user exists
            String checkUserSql = "SELECT user_id FROM user_table WHERE user_id = ?";
            pst1 = con.prepareStatement(checkUserSql);
            pst1.setInt(1, userId);
            rs = pst1.executeQuery();
            
            if (!rs.next()) {
                con.rollback();
                JOptionPane.showMessageDialog(this, 
                    "User ID " + userId + " does not exist!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            rs.close();
            pst1.close();

            // Verify item exists and is available
            String checkItemSql = "SELECT status FROM item_table WHERE item_id = ?";
            pst1 = con.prepareStatement(checkItemSql);
            pst1.setInt(1, itemId);
            rs = pst1.executeQuery();
            
            if (!rs.next()) {
                con.rollback();
                JOptionPane.showMessageDialog(this, 
                    "Item ID " + itemId + " does not exist!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String dbStatus = rs.getString("status");
            if (!"Available".equals(dbStatus)) {
                con.rollback();
                JOptionPane.showMessageDialog(this, 
                    "Item is currently " + dbStatus + " and cannot be borrowed!", 
                    "Item Unavailable", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            rs.close();
            pst1.close();

            // Insert borrow record
            String sql1 = "INSERT INTO borrow_table(user_id, item_id, borrow_date, due_date, status) " +
                         "VALUES(?, ?, CURDATE(), ?, 'Borrowed')";
            pst2 = con.prepareStatement(sql1);
            pst2.setInt(1, userId);
            pst2.setInt(2, itemId);
            pst2.setDate(3, java.sql.Date.valueOf(dueDate));
            pst2.executeUpdate();

            // Update item status to Not Available
            String sql2 = "UPDATE item_table SET status='Not Available' WHERE item_id=?";
            pst3 = con.prepareStatement(sql2);
            pst3.setInt(1, itemId);
            pst3.executeUpdate();

            con.commit();

            JOptionPane.showMessageDialog(this,
                "✓ Item borrowed successfully!\n\n" +
                "User: " + userName + "\n" +
                "Item: " + itemName + " (" + model + ")\n" +
                "Days: " + days + "\n" +
                "Due date: " + dueDate + "\n\n" +
                "Please return the item on or before the due date.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

            // Clear fields
            userIdField.setText("");
            userNameField.setText("");
            itemIdField.setText("");
            itemNameField.setText("");
            modelField.setText("");
            daysField.setText("");
            statusComboBox.setSelectedIndex(0);

            // Refresh data
            refreshBorrowTable();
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
                "Error borrowing item: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst1 != null) pst1.close();
                if (pst2 != null) pst2.close();
                if (pst3 != null) pst3.close();
                if (con != null) {
                    con.setAutoCommit(true);
                    DDatabaseConnection.closeConnection(con);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_borrowBtnActionPerformed

    private void searchbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchbtnActionPerformed
             String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            refreshBorrowTable();
            return;
        }

        DefaultTableModel model = (DefaultTableModel) borrowTable.getModel();
        model.setRowCount(0);

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            String sql = "SELECT u.name, i.item_name, i.model, b.borrow_date, b.due_date, b.status " +
            "FROM borrow_table b " +
            "JOIN user_table u ON b.user_id = u.user_id " +
            "JOIN item_table i ON b.item_id = i.item_id " +
            "WHERE b.status='Borrowed' AND " +
            "(u.name LIKE ? OR i.item_name LIKE ? OR i.model LIKE ?) " +
            "ORDER BY b.borrow_date DESC";
            pst = con.prepareStatement(sql);
            String pattern = "%" + searchText + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);
            rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getString("item_name"),
                    rs.getString("model"),
                    rs.getDate("borrow_date"),
                    rs.getDate("due_date"),
                    rs.getString("status")
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No results found for: " + searchText,
                    "Search Result",
                    JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Search error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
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
    }//GEN-LAST:event_searchbtnActionPerformed

    private void dashbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashbtnActionPerformed
           if (home != null) {
            home.setVisible(true);
            home.toFront();
        }
    }//GEN-LAST:event_dashbtnActionPerformed

    private void daysFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_daysFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_daysFieldActionPerformed

    private void cancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelActionPerformed
    boolean hasData =
            !userIdField.getText().trim().isEmpty() ||
            !userNameField.getText().trim().isEmpty() ||
            !itemIdField.getText().trim().isEmpty() ||
            !itemNameField.getText().trim().isEmpty() ||
            !modelField.getText().trim().isEmpty() ||
            !daysField.getText().trim().isEmpty();

    if (hasData) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel borrowing process?\nAll entered data will be cleared.",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
    }

    // Clear form fields
    userIdField.setText("");
    userNameField.setText("");
    itemIdField.setText("");
    itemNameField.setText("");
    modelField.setText("");
    daysField.setText("");
    itemnameField4.setText("Automatically Add");

    // Reset status
    statusComboBox.setSelectedIndex(0);

    // Clear table selection
    borrowTable.clearSelection();

    // Optional: refresh table view (safe, read-only)
    refreshBorrowTable();

    // UX feedback
    JOptionPane.showMessageDialog(
            this,
            "Borrow operation cancelled.",
            "Cancelled",
            JOptionPane.INFORMATION_MESSAGE
    );
    }//GEN-LAST:event_cancelActionPerformed

    private void Historybtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Historybtn1ActionPerformed
      new Settings(home).setVisible(true);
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
            java.util.logging.Logger.getLogger(BBorrow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(BBorrow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(BBorrow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(BBorrow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
      
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Historybtn1;
    private javax.swing.JButton additembtn1;
    private javax.swing.JButton adduserbtn1;
    private javax.swing.JButton borrowBtn;
    private javax.swing.JTable borrowTable;
    private javax.swing.JButton borrowbtn1;
    private javax.swing.JButton cancel;
    private javax.swing.JButton dashbtn;
    private javax.swing.JTextField daysField;
    private javax.swing.JTextField itemIdField;
    private javax.swing.JTextField itemNameField;
    private javax.swing.JTextField itemnameField4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField modelField;
    private javax.swing.JButton returnbtn1;
    private javax.swing.JTextField searchField;
    private javax.swing.JButton searchbtn;
    private javax.swing.JComboBox<String> statusComboBox;
    private javax.swing.JTextField userIdField;
    private javax.swing.JTextField userNameField;
    // End of variables declaration//GEN-END:variables
}
