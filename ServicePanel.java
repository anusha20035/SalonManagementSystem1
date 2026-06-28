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

public class ServicePanel extends JPanel {

    private JTextField txtServiceName, txtPrice, txtDuration;
    private JTable tblServices;
    private DefaultTableModel tableModel;

    public ServicePanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250)); // Off-White
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 🎨 Colors (Dashboard Theme)
        Color primaryColor = new Color(46, 65, 86);
        Color accentColor = new Color(52, 152, 219);

        // 1. 🏷️ Top Header
        JLabel lblTitle = new JLabel("SERVICE MANAGEMENT", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        // 2. 📝 Left Side: Form Input Panel
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Add New Salon Service ",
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

        // --- Service Name ---
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblName = new JLabel("Service Name");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        txtServiceName = new JTextField();
        txtServiceName.setPreferredSize(new Dimension(280, 32));
        txtServiceName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlForm.add(txtServiceName, gbc);

        // --- Price ---
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPrice = new JLabel("Price (Rs.)");
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        txtPrice = new JTextField();
        txtPrice.setPreferredSize(new Dimension(280, 32));
        txtPrice.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlForm.add(txtPrice, gbc);

        // --- Duration ---
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblDuration = new JLabel("Duration (e.g., 30 Mins, 1 Hour)");
        lblDuration.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlForm.add(lblDuration, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        txtDuration = new JTextField();
        txtDuration.setPreferredSize(new Dimension(280, 32));
        txtDuration.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlForm.add(txtDuration, gbc);

        // --- Save Button ---
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.insets = new Insets(25, 8, 8, 8);
        JButton btnSave = new JButton("SAVE SERVICE");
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

        gbc.gridy = 7; gbc.weighty = 1.0;
        pnlForm.add(new JLabel(""), gbc);

        add(pnlForm, BorderLayout.WEST);

        // 3. 📊 Right Side: Data Table Panel
        String[] columns = {"ID", "Service Name", "Price (Rs.)", "Duration"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblServices = new JTable(tableModel);
        tblServices.setRowHeight(30);
        tblServices.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblServices.setGridColor(new Color(230, 234, 240));
        tblServices.setShowVerticalLines(true);
        tblServices.setShowHorizontalLines(true);

        JTableHeader header = tblServices.getTableHeader();
        header.setBackground(primaryColor);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblServices.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblServices.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblServices.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblServices);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Available Salon Services ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                primaryColor
        ));

        add(scrollPane, BorderLayout.CENTER);

        // Data Load කිරීම
        loadServiceData();

        // Save Action
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtServiceName.getText().trim();
                String priceStr = txtPrice.getText().trim();
                String duration = txtDuration.getText().trim();

                if (name.isEmpty() || priceStr.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Service Name and Price are required!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    double price = Double.parseDouble(priceStr); // Price එක number එකක්ද බලනවා
                    Connection conn = DBConnection.getInstance().getConnection();
                    String query = "INSERT INTO services (service_name, price, duration) VALUES (?, ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setString(1, name);
                    pst.setDouble(2, price);
                    pst.setString(3, duration);

                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Service Saved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                    txtServiceName.setText("");
                    txtPrice.setText("");
                    txtDuration.setText("");
                    loadServiceData();

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Please enter a valid amount for Price!", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage());
                }
            }
        });
    }

    private void loadServiceData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String query = "SELECT * FROM services";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("service_id"),
                        rs.getString("service_name"),
                        String.format("%.2f", rs.getDouble("price")),
                        rs.getString("duration")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}