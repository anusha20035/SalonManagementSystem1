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
import java.util.ArrayList;

public class AppointmentPanel extends JPanel {

    private JComboBox<String> cmbCustomer, cmbService, cmbEmployee;
    private JTextField txtDate, txtTime;
    private JTable tblAppointments;
    private DefaultTableModel tableModel;


    private ArrayList<Integer> customerIds = new ArrayList<>();
    private ArrayList<Integer> serviceIds = new ArrayList<>();
    private ArrayList<Integer> employeeIds = new ArrayList<>();

    public AppointmentPanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250)); // Off-White
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Color primaryColor = new Color(46, 65, 86);
        Color accentColor = new Color(52, 152, 219);


        JLabel lblTitle = new JLabel("APPOINTMENT MANAGEMENT", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);


        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Book New Appointment ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        );
        pnlForm.setBorder(BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        pnlForm.setPreferredSize(new Dimension(360, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Select Customer"), gbc);
        gbc.gridy = 1;
        cmbCustomer = new JComboBox<>();
        cmbCustomer.setPreferredSize(new Dimension(280, 32));
        cmbCustomer.setBackground(Color.WHITE);
        pnlForm.add(cmbCustomer, gbc);


        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Select Service"), gbc);
        gbc.gridy = 3;
        cmbService = new JComboBox<>();
        cmbService.setPreferredSize(new Dimension(280, 32));
        cmbService.setBackground(Color.WHITE);
        pnlForm.add(cmbService, gbc);


        gbc.gridx = 0; gbc.gridy = 4;
        pnlForm.add(new JLabel("Select Stylist / Employee"), gbc);
        gbc.gridy = 5;
        cmbEmployee = new JComboBox<>();
        cmbEmployee.setPreferredSize(new Dimension(280, 32));
        cmbEmployee.setBackground(Color.WHITE);
        pnlForm.add(cmbEmployee, gbc);


        gbc.gridx = 0; gbc.gridy = 6;
        pnlForm.add(new JLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridy = 7;
        txtDate = new JTextField("2026-06-26");
        txtDate.setPreferredSize(new Dimension(280, 32));
        pnlForm.add(txtDate, gbc);


        gbc.gridx = 0; gbc.gridy = 8;
        pnlForm.add(new JLabel("Time (e.g., 10:30 AM)"), gbc);
        gbc.gridy = 9;
        txtTime = new JTextField();
        txtTime.setPreferredSize(new Dimension(280, 32));
        pnlForm.add(txtTime, gbc);


        gbc.gridx = 0; gbc.gridy = 10;
        gbc.insets = new Insets(20, 6, 6, 6);
        JButton btnSave = new JButton("BOOK APPOINTMENT");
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

        add(pnlForm, BorderLayout.WEST);


        String[] columns = {"ID", "Customer", "Service", "Stylist", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblAppointments = new JTable(tableModel);
        tblAppointments.setRowHeight(30);
        tblAppointments.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblAppointments.setGridColor(new Color(230, 234, 240));
        tblAppointments.setShowVerticalLines(true);
        tblAppointments.setShowHorizontalLines(true);

        JTableHeader header = tblAppointments.getTableHeader();
        header.setBackground(primaryColor);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i : new int[]{0, 4, 5, 6}) {
            tblAppointments.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(tblAppointments);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                " Appointment Schedules ", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), primaryColor
        ));
        add(scrollPane, BorderLayout.CENTER);


        loadComboBoxData();
        loadAppointmentData();


        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (cmbCustomer.getSelectedIndex() == -1 || cmbService.getSelectedIndex() == -1 || cmbEmployee.getSelectedIndex() == -1) {
                    JOptionPane.showMessageDialog(null, "Please ensure Customers, Services, and Employees are registered first!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int customerId = customerIds.get(cmbCustomer.getSelectedIndex());
                int serviceId = serviceIds.get(cmbService.getSelectedIndex());
                int employeeId = employeeIds.get(cmbEmployee.getSelectedIndex());
                String date = txtDate.getText().trim();
                String time = txtTime.getText().trim();

                if (date.isEmpty() || time.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Date and Time fields are mandatory!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Connection conn = DBConnection.getInstance().getConnection();


                    String query = "INSERT INTO appointments (customer_id, service_id, employee_id, appointment_date, time, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setInt(1, customerId);
                    pst.setInt(2, serviceId);
                    pst.setInt(3, employeeId);
                    pst.setString(4, date);
                    pst.setString(5, time);

                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Appointment Booked Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);


                    txtTime.setText("");
                    if(cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
                    if(cmbService.getItemCount() > 0) cmbService.setSelectedIndex(0);
                    if(cmbEmployee.getItemCount() > 0) cmbEmployee.setSelectedIndex(0);

                    loadAppointmentData();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage());
                }
            }
        });
    }

    private void loadComboBoxData() {
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            customerIds.clear(); cmbCustomer.removeAllItems();
            serviceIds.clear(); cmbService.removeAllItems();
            employeeIds.clear(); cmbEmployee.removeAllItems();

            // Customers
            String qCust = "SELECT customer_id, name FROM customers";
            ResultSet rsCust = conn.createStatement().executeQuery(qCust);
            while (rsCust.next()) {
                customerIds.add(rsCust.getInt("customer_id"));
                cmbCustomer.addItem(rsCust.getString("name"));
            }

            // Services
            String qServ = "SELECT service_id, service_name FROM services";
            ResultSet rsServ = conn.createStatement().executeQuery(qServ);
            while (rsServ.next()) {
                serviceIds.add(rsServ.getInt("service_id"));
                cmbService.addItem(rsServ.getString("service_name"));
            }

            // Employees
            String qEmp = "SELECT employee_id, name FROM employees WHERE status = 'Active'";
            ResultSet rsEmp = conn.createStatement().executeQuery(qEmp);
            while (rsEmp.next()) {
                employeeIds.add(rsEmp.getInt("employee_id"));
                cmbEmployee.addItem(rsEmp.getString("name"));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }


    private void loadAppointmentData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            // ඩේටාබේස් එකේ තියෙන ඇත්තම නම් (appointment_date, time) වලට ගැලපෙන්න SELECT Query එක නිවැරදි කර ඇත
            String query = "SELECT a.appointment_id, c.name AS c_name, s.service_name, e.name AS e_name, a.appointment_date, a.time, a.status " +
                    "FROM appointments a " +
                    "JOIN customers c ON a.customer_id = c.customer_id " +
                    "JOIN services s ON a.service_id = s.service_id " +
                    "JOIN employees e ON a.employee_id = e.employee_id";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("appointment_id"),
                        rs.getString("c_name"),
                        rs.getString("service_name"),
                        rs.getString("e_name"),
                        rs.getString("appointment_date"), // ඩේටාබේස් එකේ නම
                        rs.getString("time"),             // ඩේටාබේස් එකේ නම
                        rs.getString("status")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            System.out.println("SQL Error: " + ex.getMessage());
        }
    }
}
