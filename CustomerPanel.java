package org;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class CustomerPanel extends JPanel {

    private JTextField txtName, txtPhone, txtEmail;
    private JComboBox<String> cmbGender;
    private JTable tblCustomers;
    private DefaultTableModel tableModel;

    // දැනට සිලෙක්ට් කරලා තියෙන කස්ටමර්ගේ ID එක තියාගන්න Variable එකක්
    private int selectedCustomerId = -1;

    public CustomerPanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Color primaryColor = new Color(46, 65, 86);
        Color accentColor = new Color(52, 152, 219);
        Color deleteColor = new Color(231, 76, 60); // Red for delete

        // 1. Header
        JLabel lblTitle = new JLabel("CUSTOMER MANAGEMENT", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        // 2. Left Side: Form Input Panel
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Customer Registration & Actions ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        );
        pnlForm.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        pnlForm.setPreferredSize(new Dimension(360, 520));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Name ---
        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Full Name"), gbc);
        gbc.gridy = 1;
        txtName = new JTextField();
        txtName.setPreferredSize(new Dimension(280, 32));
        pnlForm.add(txtName, gbc);

        // --- Phone ---
        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Phone Number"), gbc);
        gbc.gridy = 3;
        txtPhone = new JTextField();
        txtPhone.setPreferredSize(new Dimension(280, 32));
        pnlForm.add(txtPhone, gbc);

        // --- Email ---
        gbc.gridx = 0; gbc.gridy = 4;
        pnlForm.add(new JLabel("Email Address"), gbc);
        gbc.gridy = 5;
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(280, 32));
        pnlForm.add(txtEmail, gbc);

        // --- Gender ---
        gbc.gridx = 0; gbc.gridy = 6;
        pnlForm.add(new JLabel("Gender"), gbc);
        gbc.gridy = 7;
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbGender.setPreferredSize(new Dimension(280, 32));
        cmbGender.setBackground(Color.WHITE);
        pnlForm.add(cmbGender, gbc);

        // --- 🔘 Buttons Area (Save, Update, Delete ලස්සනට පෙළගස්වමු) ---
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.insets = new Insets(20, 6, 6, 6);

        JButton btnSave = new JButton("SAVE");
        btnSave.setPreferredSize(new Dimension(85, 38));
        btnSave.setBackground(primaryColor);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnUpdate = new JButton("UPDATE");
        btnUpdate.setPreferredSize(new Dimension(85, 38));
        btnUpdate.setBackground(new Color(39, 174, 96)); // Green color
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUpdate.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnDelete = new JButton("DELETE");
        btnDelete.setPreferredSize(new Dimension(85, 38));
        btnDelete.setBackground(deleteColor);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // බටන්ස් 3 එක පේළියට තැබීම සඳහා කුඩා Panel එකක්
        JPanel pnlButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlButtons.setBackground(Color.WHITE);
        pnlButtons.add(btnSave);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete);
        pnlForm.add(pnlButtons, gbc);

        // Clear Button (Fields හිස් කරන්න)
        gbc.gridy = 9;
        gbc.insets = new Insets(5, 6, 6, 6);
        JButton btnClear = new JButton("Clear Fields");
        btnClear.setBackground(Color.LIGHT_GRAY);
        pnlForm.add(btnClear, gbc);

        gbc.gridy = 10; gbc.weighty = 1.0;
        pnlForm.add(new JLabel(""), gbc);

        add(pnlForm, BorderLayout.WEST);

        // 3. Data Table Panel
        String[] columns = {"ID", "Customer Name", "Phone", "Email Address", "Gender"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblCustomers = new JTable(tableModel);
        tblCustomers.setRowHeight(30);
        tblCustomers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblCustomers.setGridColor(new Color(230, 234, 240));
        tblCustomers.setShowVerticalLines(true);
        tblCustomers.setShowHorizontalLines(true);

        JTableHeader header = tblCustomers.getTableHeader();
        header.setBackground(primaryColor);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblCustomers.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblCustomers.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblCustomers);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Active Customer Base ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        ));

        add(scrollPane, BorderLayout.CENTER);

        loadCustomerData();

        // ==========================================
        // ⚡ EVENTS & LOGIC (INSERT, UPDATE, DELETE)
        // ==========================================

        // 1. Table Row Click Event (මෙන්න මේකෙන් තමයි ක්ලික් කරපු ගමන් විස්තර ටික Text fields වලට මැප් වෙන්නේ)
        tblCustomers.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tblCustomers.getSelectedRow();
                if (selectedRow != -1) {
                    selectedCustomerId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
                    txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtPhone.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    cmbGender.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());
                }
            }
        });

        // 2. Save Button Action
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtName.getText().trim();
                String phone = txtPhone.getText().trim();
                String email = txtEmail.getText().trim();
                String gender = cmbGender.getSelectedItem().toString();

                if (name.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Name and Phone Number are mandatory!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    String query = "INSERT INTO customers (name, phone, email, gender) VALUES (?, ?, ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setString(1, name);
                    pst.setString(2, phone);
                    pst.setString(3, email);
                    pst.setString(4, gender);

                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Customer Saved Successfully!");
                    clearFields();
                    loadCustomerData();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        // 3. Update Button Action (ඩේටා වෙනස් කරන කෝඩ් එක)
        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCustomerId == -1) {
                    JOptionPane.showMessageDialog(null, "Please select a customer from the table to update!", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String name = txtName.getText().trim();
                String phone = txtPhone.getText().trim();
                String email = txtEmail.getText().trim();
                String gender = cmbGender.getSelectedItem().toString();

                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    String query = "UPDATE customers SET name=?, phone=?, email=?, gender=? WHERE customer_id=?";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setString(1, name);
                    pst.setString(2, phone);
                    pst.setString(3, email);
                    pst.setString(4, gender);
                    pst.setInt(5, selectedCustomerId);

                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Customer Details Updated Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadCustomerData();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        // 4. Delete Button Action (අයින් කරන කෝඩ් එක)
        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCustomerId == -1) {
                    JOptionPane.showMessageDialog(null, "Please select a customer from the table to delete!", "Selection Required", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this customer?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        Connection conn = DBConnection.getInstance().getConnection();
                        String query = "DELETE FROM customers WHERE customer_id=?";
                        PreparedStatement pst = conn.prepareStatement(query);
                        pst.setInt(1, selectedCustomerId);

                        pst.executeUpdate();
                        JOptionPane.showMessageDialog(null, "Customer Deleted Successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                        clearFields();
                        loadCustomerData();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Cannot delete! This customer might have an appointment record.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        // Clear Button Action
        btnClear.addActionListener(e -> clearFields());
    }

    private void clearFields() {
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cmbGender.setSelectedIndex(0);
        selectedCustomerId = -1; // Reset selection
        tblCustomers.clearSelection();
    }

    private void loadCustomerData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String query = "SELECT * FROM customers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("gender")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}