package org;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;

public class BillingPanel extends JPanel {

    private JComboBox<String> cmbAppointments;
    private JTextField txtTotal, txtCash, txtBalance;
    private JComboBox<String> cmbPaymentMethod;
    private JTextArea txtReceipt;


    private ArrayList<Integer> appointmentIds = new ArrayList<>();
    private ArrayList<Integer> customerIds = new ArrayList<>();

    public BillingPanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Color primaryColor = new Color(46, 65, 86);
        Color accentColor = new Color(52, 152, 219);

        // 1. Header
        JLabel lblTitle = new JLabel("BILLING & INVOICES", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        // 2. Left Side: Bill Form
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Create New Invoice ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        );
        pnlForm.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        pnlForm.setPreferredSize(new Dimension(380, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Select Active Appointment"), gbc);
        gbc.gridy = 1;
        cmbAppointments = new JComboBox<>();
        cmbAppointments.setPreferredSize(new Dimension(300, 32));
        cmbAppointments.setBackground(Color.WHITE);
        pnlForm.add(cmbAppointments, gbc);


        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Total Amount (Rs.)"), gbc);
        gbc.gridy = 3;
        txtTotal = new JTextField();
        txtTotal.setEditable(false);
        txtTotal.setPreferredSize(new Dimension(300, 32));
        pnlForm.add(txtTotal, gbc);


        gbc.gridx = 0; gbc.gridy = 4;
        pnlForm.add(new JLabel("Payment Method"), gbc);
        gbc.gridy = 5;
        cmbPaymentMethod = new JComboBox<>(new String[]{"Cash", "Card", "Online"});
        cmbPaymentMethod.setPreferredSize(new Dimension(300, 32));
        cmbPaymentMethod.setBackground(Color.WHITE);
        pnlForm.add(cmbPaymentMethod, gbc);


        gbc.gridx = 0; gbc.gridy = 6;
        pnlForm.add(new JLabel("Cash Received (Rs.)"), gbc);
        gbc.gridy = 7;
        txtCash = new JTextField();
        txtCash.setPreferredSize(new Dimension(300, 32));
        pnlForm.add(txtCash, gbc);


        gbc.gridx = 0; gbc.gridy = 8;
        pnlForm.add(new JLabel("Balance / Change (Rs.)"), gbc);
        gbc.gridy = 9;
        txtBalance = new JTextField();
        txtBalance.setEditable(false);
        txtBalance.setPreferredSize(new Dimension(300, 32));
        pnlForm.add(txtBalance, gbc);


        gbc.gridx = 0; gbc.gridy = 10;
        gbc.insets = new Insets(25, 8, 8, 8);
        JButton btnCalculate = new JButton("GENERATE & SAVE INVOICE");
        btnCalculate.setPreferredSize(new Dimension(300, 42));
        btnCalculate.setBackground(new Color(39, 174, 96)); // Green
        btnCalculate.setForeground(Color.WHITE);
        btnCalculate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCalculate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlForm.add(btnCalculate, gbc);

        add(pnlForm, BorderLayout.WEST);


        txtReceipt = new JTextArea();
        txtReceipt.setFont(new Font("Courier New", Font.PLAIN, 13));
        txtReceipt.setEditable(false);
        txtReceipt.setBackground(new Color(253, 253, 253));
        txtReceipt.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollReceipt = new JScrollPane(txtReceipt);
        scrollReceipt.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Live Printable Receipt Preview ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        ));
        add(scrollReceipt, BorderLayout.CENTER);


        loadAppointmentData();
        txtReceipt.setText("\n\n\n\tSelect an Appointment & click 'Generate'\n\tto see the printable invoice layout.");


        cmbAppointments.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cmbAppointments.getSelectedIndex() == -1) return;
                int appId = appointmentIds.get(cmbAppointments.getSelectedIndex());

                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    String query = "SELECT s.price FROM appointments a JOIN services s ON a.service_id = s.service_id WHERE a.appointment_id = ?";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setInt(1, appId);
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) {
                        double price = rs.getDouble("price");
                        txtTotal.setText(String.format("%.2f", price));
                    }
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        });


        btnCalculate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cmbAppointments.getSelectedIndex() == -1 || txtCash.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please select an appointment and enter cash amount!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int appId = appointmentIds.get(cmbAppointments.getSelectedIndex());
                int custId = customerIds.get(cmbAppointments.getSelectedIndex());
                String totalAmountStr = txtTotal.getText();
                String paymentMethod = cmbPaymentMethod.getSelectedItem().toString();

                double totalAmount = Double.parseDouble(totalAmountStr);
                double cashReceived = Double.parseDouble(txtCash.getText().trim());

                if (cashReceived < totalAmount) {
                    JOptionPane.showMessageDialog(null, "Insufficient Cash Provided!", "Payment Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double balance = cashReceived - totalAmount;
                txtBalance.setText(String.format("%.2f", balance));


                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    // 'customer_id', 'date', 'total_amount', 'payment_method' යන ඔයාගේ columns වලට මැප් කර ඇත.
                    String query = "INSERT INTO invoices (customer_id, date, total_amount, payment_method) VALUES (?, CURDATE(), ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                    pst.setInt(1, custId);
                    pst.setString(2, totalAmountStr); // VARCHAR නිසා String එකක් ලෙස යවයි
                    pst.setString(3, paymentMethod);
                    pst.executeUpdate();

                    ResultSet generatedKeys = pst.getGeneratedKeys();
                    int invId = 0; if (generatedKeys.next()) { invId = generatedKeys.getInt(1); }


                    String selectedAppInfo = cmbAppointments.getSelectedItem().toString();
                    txtReceipt.setText("");
                    txtReceipt.append("=========================================\n");
                    txtReceipt.append("          SALON MANAGEMENT SYSTEM         \n");
                    txtReceipt.append("=========================================\n");
                    txtReceipt.append(" Invoice ID: INV-00" + invId + "\n");
                    txtReceipt.append(" Date:       2026-06-26\n"); // Current Date Context
                    txtReceipt.append(" Details:    " + selectedAppInfo + "\n");
                    txtReceipt.append("-----------------------------------------\n");
                    txtReceipt.append(String.format(" TOTAL AMOUNT:          Rs. %10.2f\n", totalAmount));
                    txtReceipt.append(" Payment Method:        " + paymentMethod + "\n");
                    txtReceipt.append("-----------------------------------------\n");
                    txtReceipt.append(String.format(" Cash Received:         Rs. %10.2f\n", cashReceived));
                    txtReceipt.append(String.format(" Balance / Change:      Rs. %10.2f\n", balance));
                    txtReceipt.append("=========================================\n");
                    txtReceipt.append("       THANK YOU! COME AGAIN SOON.       \n");
                    txtReceipt.append("=========================================\n");

                    JOptionPane.showMessageDialog(null, "Invoice INV-00" + invId + " Created and Saved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "SQL Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void loadAppointmentData() {
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            // Appointment එකට අදාළ Customer නම සහ Service නම JOIN එකකින් ගන්නවා
            String query = "SELECT a.appointment_id, a.customer_id, c.name, s.service_name FROM appointments a " +
                    "JOIN customers c ON a.customer_id = c.customer_id " +
                    "JOIN services s ON a.service_id = s.service_id";
            ResultSet rs = conn.createStatement().executeQuery(query);
            while (rs.next()) {
                appointmentIds.add(rs.getInt("appointment_id"));
                customerIds.add(rs.getInt("customer_id"));
                cmbAppointments.addItem("ID: " + rs.getInt("appointment_id") + " | " + rs.getString("name") + " (" + rs.getString("service_name") + ")");
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }
}
