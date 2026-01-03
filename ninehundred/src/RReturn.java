import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class RReturn extends javax.swing.JFrame {
private Dhome home;

    public RReturn(Dhome home) {
        initComponents();
           setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.home = home;
        setLocationRelativeTo(null);
        refreshBorrowedTable();
        
        // Add mouse listener to table for row selection
        borrowedTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                borrowedTableMouseClicked(evt);
            }
        });
    }
    
    // Default constructor for compatibility
    public RReturn() {
        this(null);
    }

    /**
     * Refreshes the borrowed items table with overdue calculation and return date
     */
    private void refreshBorrowedTable() {
        DefaultTableModel model = (DefaultTableModel) borrowedTable.getModel();
        model.setRowCount(0);

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        
        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, 
                    "Database connection failed!",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "SELECT b.borrow_id, u.name, i.item_name, i.model, " +
                        "b.borrow_date, b.due_date, b.status, b.return_date " +
                        "FROM borrow_table b " +
                        "JOIN user_table u ON b.user_id = u.user_id " +
                        "JOIN item_table i ON b.item_id = i.item_id " +
                        "WHERE b.status='Borrowed' " +
                        "ORDER BY b.due_date ASC";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();
            
            int overdueCount = 0;
            while (rs.next()) {
                java.sql.Date dueDate = rs.getDate("due_date");
                LocalDate due = dueDate.toLocalDate();
                LocalDate today = LocalDate.now();
                long daysOverdue = ChronoUnit.DAYS.between(due, today);
                
                String overdueStatus;
                if (daysOverdue > 0) {
                    overdueStatus = "OVERDUE (" + daysOverdue + " days)";
                    overdueCount++;
                } else if (daysOverdue == 0) {
                    overdueStatus = "Due Today";
                } else {
                    overdueStatus = "On Time";
                }
                
                model.addRow(new Object[]{
                    rs.getInt("borrow_id"),
                    rs.getString("name"),
                    rs.getString("item_name"),
                    rs.getString("model"),
                    rs.getDate("borrow_date"),
                    dueDate,
                    overdueStatus,
                    rs.getDate("return_date") != null ? rs.getDate("return_date") : "Not Returned"
                });
            }
            
            // Update status label if you have one
            if (overdueCount > 0) {
                System.out.println("Warning: " + overdueCount + " overdue items!");
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading borrowed items: " + e.getMessage(),
                "Database Error",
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
    }

    private void borrowedTableMouseClicked(java.awt.event.MouseEvent evt) {                                            
        int selectedRow = borrowedTable.getSelectedRow();
        if (selectedRow != -1) {
            Object borrowId = borrowedTable.getValueAt(selectedRow, 0);
            if (borrowId != null) {
                borrowIdField.setText(borrowId.toString());
                
                // Optionally populate other fields
                String userName = borrowedTable.getValueAt(selectedRow, 1).toString();
                String itemName = borrowedTable.getValueAt(selectedRow, 2).toString();
                String model = borrowedTable.getValueAt(selectedRow, 3).toString();
                
                // Update display fields
                modelsField1.setText(userName);
                modelsField.setText(itemName);
                itemnameField.setText(model);
                
                System.out.println("Selected: " + userName + " - " + itemName + " (" + model + ")");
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
        dashbtn = new javax.swing.JButton();
        Historybtn1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        modelsField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        itemnameField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        returnBtn = new javax.swing.JButton();
        modelsField1 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        borrowIdField = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cancel = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        borrowedTable = new javax.swing.JTable();
        searchBorrowedItems = new javax.swing.JButton();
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
            .addComponent(dashbtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 273, Short.MAX_VALUE)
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
                .addGap(34, 34, 34))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addGap(58, 58, 58)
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setText("Item Name");

        jLabel3.setText("Model");

        itemnameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemnameFieldActionPerformed(evt);
            }
        });

        jLabel4.setText("Status");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Available", "Not Available" }));

        returnBtn.setBackground(new java.awt.Color(0, 255, 0));
        returnBtn.setText("Return Item");
        returnBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                returnBtnActionPerformed(evt);
            }
        });

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("Return Information");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("User Name");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Borrow Number");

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
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(modelsField1, javax.swing.GroupLayout.PREFERRED_SIZE, 403, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(334, 334, 334))
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(returnBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jComboBox1, 0, 403, Short.MAX_VALUE)
                                    .addComponent(itemnameField)
                                    .addComponent(borrowIdField)
                                    .addComponent(modelsField)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(cancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(modelsField1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(modelsField, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(borrowIdField, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(itemnameField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(returnBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cancel, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(183, 183, 183))
        );

        jLabel10.setBackground(new java.awt.Color(0, 0, 0));
        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel10.setText("Return Dasboard");

        borrowedTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Borrow Id", "Name", "Item", "Model", "Borrow Date", "Due Date", "Penalty", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, true, false, true, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(borrowedTable);

        searchBorrowedItems.setText("Search");
        searchBorrowedItems.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBorrowedItemsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 113, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 308, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(searchBorrowedItems, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 1059, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(88, 88, 88))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(171, 171, 171)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(searchBorrowedItems, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(225, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        // TODO add your handling code here:
    }//GEN-LAST:event_returnbtn1ActionPerformed

    private void borrowbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowbtn1ActionPerformed
        new BBorrow(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_borrowbtn1ActionPerformed

    private void adduserbtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adduserbtn1ActionPerformed
        new AAddUser(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_adduserbtn1ActionPerformed

    private void additembtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_additembtn1ActionPerformed
        new AAdditem(home).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_additembtn1ActionPerformed

    private void itemnameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemnameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_itemnameFieldActionPerformed

    private void returnBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_returnBtnActionPerformed
       String borrowIdStr = borrowIdField.getText().trim();

        // Validate input
        if (borrowIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter or select a Borrow ID!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int borrowId;
        try {
            borrowId = Integer.parseInt(borrowIdStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid Borrow ID! Please enter a valid number.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirm return action
        int confirm = JOptionPane.showConfirmDialog(this,
            "Confirm return for Borrow ID: " + borrowId + "?",
            "Confirm Return",
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Connection con = null;
        PreparedStatement pst1 = null;
        PreparedStatement pst2 = null;
        PreparedStatement pst3 = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed!",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            con.setAutoCommit(false); // Start transaction

            // Get item_id, status, and due_date
            String checkSql = "SELECT item_id, status, due_date FROM borrow_table WHERE borrow_id=?";
            pst1 = con.prepareStatement(checkSql);
            pst1.setInt(1, borrowId);
            rs = pst1.executeQuery();

            if (!rs.next()) {
                con.rollback();
                JOptionPane.showMessageDialog(this,
                    "Borrow ID not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            String status = rs.getString("status");
            if ("Returned".equals(status)) {
                con.rollback();
                JOptionPane.showMessageDialog(this,
                    "This item has already been returned!",
                    "Already Returned",
                    JOptionPane.INFORMATION_MESSAGE);
                borrowIdField.setText("");
                return;
            }

            int itemId = rs.getInt("item_id");
            java.sql.Date dueDate = rs.getDate("due_date");

            // Calculate if overdue
            LocalDate due = dueDate.toLocalDate();
            LocalDate today = LocalDate.now();
            long daysOverdue = ChronoUnit.DAYS.between(due, today);

            String overdueMessage = "";
            if (daysOverdue > 0) {
                overdueMessage = "\n⚠️ Note: This item is " + daysOverdue + " day(s) overdue.";
            }

            // Update borrow record to 'Returned' with return_date
            String sql1 = "UPDATE borrow_table SET status='Returned', return_date=CURDATE() " +
            "WHERE borrow_id=?";
            pst2 = con.prepareStatement(sql1);
            pst2.setInt(1, borrowId);
            int borrowUpdated = pst2.executeUpdate();

            // Update item status back to 'Available'
            String sql2 = "UPDATE item_table SET status='Available' WHERE item_id=?";
            pst3 = con.prepareStatement(sql2);
            pst3.setInt(1, itemId);
            int itemUpdated = pst3.executeUpdate();

            // Verify both operations succeeded
            if (borrowUpdated > 0 && itemUpdated > 0) {
                con.commit(); // Commit transaction

                JOptionPane.showMessageDialog(this,
                    "✓ Item returned successfully!" + overdueMessage +
                    "\n\nReturn Date: " + LocalDate.now(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

                // Clear field
                borrowIdField.setText("");
                modelsField1.setText("");
                modelsField.setText("");
                itemnameField.setText("");

                // Refresh all data
                refreshBorrowedTable();
                if (home != null) {
                    home.refreshTable();
                    home.loadDashboardData();
                }
            } else {
                con.rollback();
                JOptionPane.showMessageDialog(this,
                    "Failed to complete return operation!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this,
                "Error returning item: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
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
    }//GEN-LAST:event_returnBtnActionPerformed

    private void searchBorrowedItemsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBorrowedItemsActionPerformed
         String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            refreshBorrowedTable();
            return;
        }

        DefaultTableModel model = (DefaultTableModel) borrowedTable.getModel();
        model.setRowCount(0);

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            con = DDatabaseConnection.getConnection();
            if (con == null) return;

            String sql = "SELECT b.borrow_id, u.name, i.item_name, i.model, " +
            "b.borrow_date, b.due_date, b.status, b.return_date " +
            "FROM borrow_table b " +
            "JOIN user_table u ON b.user_id = u.user_id " +
            "JOIN item_table i ON b.item_id = i.item_id " +
            "WHERE b.status='Borrowed' AND " +
            "(u.name LIKE ? OR i.item_name LIKE ? OR i.model LIKE ?) " +
            "ORDER BY b.due_date ASC";
            pst = con.prepareStatement(sql);
            String pattern = "%" + searchText + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);
            rs = pst.executeQuery();

            while (rs.next()) {
                java.sql.Date dueDate = rs.getDate("due_date");
                LocalDate due = dueDate.toLocalDate();
                long daysOverdue = ChronoUnit.DAYS.between(due, LocalDate.now());
                String overdueStatus = daysOverdue > 0 ?
                "OVERDUE (" + daysOverdue + " days)" : "On Time";

                model.addRow(new Object[]{
                    rs.getInt("borrow_id"),
                    rs.getString("name"),
                    rs.getString("item_name"),
                    rs.getString("model"),
                    rs.getDate("borrow_date"),
                    dueDate,
                    overdueStatus,
                    rs.getDate("return_date") != null ? rs.getDate("return_date") : "Not Returned"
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
    }//GEN-LAST:event_searchBorrowedItemsActionPerformed

    private void dashbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashbtnActionPerformed
          if (home != null) {
            home.setVisible(true);
            home.toFront();
        }
    }//GEN-LAST:event_dashbtnActionPerformed

    private void Historybtn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Historybtn1ActionPerformed
      new Settings(home).setVisible(true);
    }//GEN-LAST:event_Historybtn1ActionPerformed

    private void cancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelActionPerformed
           boolean hasData =
            !borrowIdField.getText().trim().isEmpty() ||
            !modelsField1.getText().trim().isEmpty() ||
            !modelsField.getText().trim().isEmpty() ||
            !itemnameField.getText().trim().isEmpty();

    if (hasData) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel current return operation?\nAll entered data will be cleared.",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return; // user chose NO
        }
    }

    // Clear input fields
    borrowIdField.setText("");
    modelsField1.setText("");
    modelsField.setText("");
    itemnameField.setText("");

    // Reset combo box
    jComboBox1.setSelectedIndex(0);

    // Clear table selection
    borrowedTable.clearSelection();

    // Optional: refresh table to reset view
    refreshBorrowedTable();

    // Optional UX feedback
    JOptionPane.showMessageDialog(
            this,
            "Operation cancelled.",
            "Cancelled",
            JOptionPane.INFORMATION_MESSAGE
    );
    }//GEN-LAST:event_cancelActionPerformed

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
            java.util.logging.Logger.getLogger(RReturn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RReturn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RReturn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RReturn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RReturn().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Historybtn1;
    private javax.swing.JButton additembtn1;
    private javax.swing.JButton adduserbtn1;
    private javax.swing.JTextField borrowIdField;
    private javax.swing.JButton borrowbtn1;
    private javax.swing.JTable borrowedTable;
    private javax.swing.JButton cancel;
    private javax.swing.JButton dashbtn;
    private javax.swing.JTextField itemnameField;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField modelsField;
    private javax.swing.JTextField modelsField1;
    private javax.swing.JButton returnBtn;
    private javax.swing.JButton returnbtn1;
    private javax.swing.JButton searchBorrowedItems;
    private javax.swing.JTextField searchField;
    // End of variables declaration//GEN-END:variables
}
