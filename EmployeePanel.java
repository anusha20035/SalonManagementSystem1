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
import java.sql.*;

public class EmployeePanel extends JPanel {

    private JTextField txtEmpName, txtEmpPhone;
    private JComboBox<String> cmbDesignation, cmbStatus;
    private JTable tblEmployees;
    private DefaultTableModel tableModel;

    public EmployeePanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250)); // Off-White
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Color primaryColor = new Color(46, 65, 86);
        Color accentColor = new Color(52, 152, 219);

        JLabel lblTitle = new JLabel("EMPLOYEE MANAGEMENT", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Register New Employee ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                primaryColor
        );
        pnlForm.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        pnlForm.setPreferredSize(new Dimension(360, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblName = new JLabel("Employee Name");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        txtEmpName = new JTextField();
        txtEmpName.setPreferredSize(new Dimension(280, 32));
        txtEmpName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlForm.add(txtEmpName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPhone = new JLabel("Phone Number");
        lblPhone.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        txtEmpPhone = new JTextField();
        txtEmpPhone.setPreferredSize(new Dimension(280, 32));
        txtEmpPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlForm.add(txtEmpPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblDesig = new JLabel("Designation / Role");
        lblDesig.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblDesig, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        cmbDesignation = new JComboBox<>(new String[]{"Hair Stylist", "Hair Cutter", "Beautician", "Salon Assistant", "Manager"});
        cmbDesignation.setPreferredSize(new Dimension(280, 32));
        cmbDesignation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDesignation.setBackground(Color.WHITE);
        pnlForm.add(cmbDesignation, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lblStatus = new JLabel("Employment Status");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive"});
        cmbStatus.setPreferredSize(new Dimension(280, 32));
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbStatus.setBackground(Color.WHITE);
        pnlForm.add(cmbStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        gbc.insets = new Insets(25, 8, 8, 8);
        JButton btnSave = new JButton("SAVE EMPLOYEE");
        btnSave.setPreferredSize(new Dimension(280, 40));
        btnSave.setBackground(primaryColor);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setFocusPainted(false);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSave.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btnSave.setBackground(accentColor); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btnSave.setBackground(primaryColor); }
        });
        pnlForm.add(btnSave, gbc);

        gbc.gridy = 9; gbc.weighty = 1.0;
        pnlForm.add(new JLabel(""), gbc);

        add(pnlForm, BorderLayout.WEST);

        String[] columns = {"ID", "Employee Name", "Phone", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblEmployees = new JTable(tableModel);
        tblEmployees.setRowHeight(30);
        tblEmployees.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblEmployees.setGridColor(new Color(230, 234, 240));
        tblEmployees.setShowVerticalLines(true);
        tblEmployees.setShowHorizontalLines(true);

        JTableHeader header = tblEmployees.getTableHeader();
        header.setBackground(primaryColor);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblEmployees.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblEmployees.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblEmployees.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblEmployees);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Salon Staff Registry ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                primaryColor
        ));

        add(scrollPane, BorderLayout.CENTER);

        loadEmployeeData();

        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtEmpName.getText().trim();
                String phone = txtEmpPhone.getText().trim();
                String designation = cmbDesignation.getSelectedItem().toString();
                String status = cmbStatus.getSelectedItem().toString();

                if (name.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Employee Name and Phone Number are required!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    String query = "INSERT INTO employees (name, phone, designation, status) VALUES (?, ?, ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setString(1, name);
                    pst.setString(2, phone);
                    pst.setString(3, designation);
                    pst.setString(4, status);

                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Employee Profile Created Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);


                    txtEmpName.setText("");
                    txtEmpPhone.setText("");
                    cmbDesignation.setSelectedIndex(0);
                    cmbStatus.setSelectedIndex(0);

                    loadEmployeeData();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage());
                }
            }
        });
    }

    private void loadEmployeeData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String query = "SELECT * FROM employees";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("employee_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("designation"),
                        rs.getString("status")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}