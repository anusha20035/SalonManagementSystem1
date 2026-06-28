package org;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class ProductsPanel extends JPanel {

    private JTextField txtName, txtPrice, txtQty, txtSearch;
    private JTable tblProducts;
    private DefaultTableModel model;
    private int selectedProductId = -1;

    public ProductsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Color primaryColor = new Color(46, 65, 86);

        // 1. Title
        JLabel lblTitle = new JLabel("MANAGE PRODUCTS & STOCK", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        // 2. Left Side Form
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setPreferredSize(new Dimension(340, 500));
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Product Details ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        );
        pnlForm.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Product Name"), gbc);
        gbc.gridy = 1;
        txtName = new JTextField(); txtName.setPreferredSize(new Dimension(280, 32)); pnlForm.add(txtName, gbc);

        gbc.gridy = 2; pnlForm.add(new JLabel("Price (Rs.)"), gbc);
        gbc.gridy = 3;
        txtPrice = new JTextField(); txtPrice.setPreferredSize(new Dimension(280, 32)); pnlForm.add(txtPrice, gbc);

        gbc.gridy = 4; pnlForm.add(new JLabel("Stock Quantity (Qty)"), gbc);
        gbc.gridy = 5;
        txtQty = new JTextField(); txtQty.setPreferredSize(new Dimension(280, 32)); pnlForm.add(txtQty, gbc);

        // Buttons Panel
        JPanel pnlButtons = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlButtons.setBackground(Color.WHITE);
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnAdd = new JButton("SAVE"); btnAdd.setBackground(new Color(39, 127, 174)); btnAdd.setForeground(Color.WHITE);
        JButton btnUpdate = new JButton("UPDATE"); btnUpdate.setBackground(new Color(2, 69, 236)); btnUpdate.setForeground(Color.WHITE);
        JButton btnDelete = new JButton("DELETE"); btnDelete.setBackground(new Color(90, 90, 90)); btnDelete.setForeground(Color.WHITE);
        JButton btnClear = new JButton("CLEAR"); btnClear.setBackground(new Color(127, 140, 141)); btnClear.setForeground(Color.WHITE);

        pnlButtons.add(btnAdd); pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete); pnlButtons.add(btnClear);

        gbc.gridy = 6; gbc.fill = GridBagConstraints.BOTH; pnlForm.add(pnlButtons, gbc);
        add(pnlForm, BorderLayout.WEST);


        JPanel pnlTableArea = new JPanel(new BorderLayout(10, 10));
        pnlTableArea.setBackground(Color.WHITE);
        pnlTableArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Table
        String[] columns = {"Product ID", "Product Name", "Price (Rs.)", "Stock Qty"};
        model = new DefaultTableModel(columns, 0);
        tblProducts = new JTable(model);
        tblProducts.setRowHeight(25);
        pnlTableArea.add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        add(pnlTableArea, BorderLayout.CENTER);

        // Load Data
        loadProducts();


        tblProducts.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblProducts.getSelectedRow();
                if(row != -1) {
                    selectedProductId = Integer.parseInt(model.getValueAt(row, 0).toString());
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtPrice.setText(model.getValueAt(row, 2).toString());
                    txtQty.setText(model.getValueAt(row, 3).toString());
                }
            }
        });

        // Save Action
        btnAdd.addActionListener(e -> {
            if(txtName.getText().isEmpty() || txtPrice.getText().isEmpty() || txtQty.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields!"); return;
            }
            try {
                Connection conn = DBConnection.getInstance().getConnection();
                String sql = "INSERT INTO products (product_name, price, qty) VALUES (?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtName.getText().trim());
                pst.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
                pst.setInt(3, Integer.parseInt(txtQty.getText().trim()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Product Added!");
                clearFields(); loadProducts();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // Update Action
        btnUpdate.addActionListener(e -> {
            if(selectedProductId == -1) { JOptionPane.showMessageDialog(null, "Select a product to update!"); return; }
            try {
                Connection conn = DBConnection.getInstance().getConnection();
                String sql = "UPDATE products SET product_name=?, price=?, qty=? WHERE product_id=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtName.getText().trim());
                pst.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
                pst.setInt(3, Integer.parseInt(txtQty.getText().trim()));
                pst.setInt(4, selectedProductId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Product Updated!");
                clearFields(); loadProducts();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // Delete Action
        btnDelete.addActionListener(e -> {
            if(selectedProductId == -1) { JOptionPane.showMessageDialog(null, "Select a product to delete!"); return; }
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    String sql = "DELETE FROM products WHERE product_id=?";
                    PreparedStatement pst = conn.prepareStatement(sql);
                    pst.setInt(1, selectedProductId);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Product Deleted!");
                    clearFields(); loadProducts();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        // Clear Action
        btnClear.addActionListener(e -> clearFields());
    }

    private void loadProducts() {
        model.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM products");
            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        String.format("%.2f", rs.getDouble("price")),
                        rs.getInt("qty")
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void clearFields() {
        txtName.setText("");
        txtPrice.setText("");
        txtQty.setText("");
        selectedProductId = -1;
        tblProducts.clearSelection();
    }
}