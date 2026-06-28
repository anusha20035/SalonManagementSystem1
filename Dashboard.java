package org;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Dashboard extends JFrame {

    private JPanel pnlMainArea;

    public Dashboard(String username) {

        setTitle("Salon Management System - Dashboard");
        setSize(1100, 700); // පොඩ්ඩක් සයිස් එක ලොකු කරා professional පෙනුම වැඩි වෙන්න
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        Color primaryColor = new Color(46, 65, 86);    // Dark Blue Gray (Header)
        Color sidebarColor = new Color(33, 47, 61);    // Darker Slate (Sidebar)
        Color buttonColor = new Color(44, 62, 80);     // Button Background
        Color hoverColor = new Color(52, 152, 219);    // Accent Blue (Hover කරද්දී)


        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(primaryColor);
        pnlHeader.setPreferredSize(new Dimension(1100, 65));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel lblTitle = new JLabel("SALON MANAGEMENT SYSTEM", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        JLabel lblUser = new JLabel("Logged in as: " + username + " (Admin) ", JLabel.RIGHT);
        lblUser.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblUser.setForeground(new Color(200, 214, 229));
        pnlHeader.add(lblUser, BorderLayout.EAST);

        add(pnlHeader, BorderLayout.NORTH);


        JPanel pnlSidebar = new JPanel();
        pnlSidebar.setBackground(sidebarColor);
        pnlSidebar.setPreferredSize(new Dimension(260, 635));
        pnlSidebar.setLayout(new BoxLayout(pnlSidebar, BoxLayout.Y_AXIS));
        pnlSidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));


        String[] buttonLabels = {
                "Manage Appointments", "Manage Customers", "Manage Employees",
                "Manage Services", "Manage Products", "Billing & Invoices",
                "Reports & Analytics", "Backup & Restore", "Logout"
        };

        for (String label : buttonLabels) {
            JButton btn = new JButton(label);


            btn.setMaximumSize(new Dimension(230, 45)); // හැම බටන් එකක්ම එකම සයිස්
            btn.setPreferredSize(new Dimension(230, 45));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setForeground(Color.WHITE);

            if (label.equals("Logout")) {
                btn.setBackground(new Color(9, 81, 182));
            } else {
                btn.setBackground(buttonColor);
            }

            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));


            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!label.equals("Logout")) {
                        btn.setBackground(hoverColor);
                    } else {
                        btn.setBackground(new Color(231, 76, 60)); // Light Red on hover
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!label.equals("Logout")) {
                        btn.setBackground(buttonColor);
                    } else {
                        btn.setBackground(new Color(3, 97, 204, 200));
                    }
                }
            });




                        btn.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {

                                if (label.equals("Logout")) {
                                    new LoginForm().setVisible(true);
                                    dispose();
                                } else if (label.equals("Manage Appointments")) {

                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new AppointmentPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();
                                } else if (label.equals("Manage Customers")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new CustomerPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();
                                } else if (label.equals("Manage Services")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new ServicePanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();
                                } else if (label.equals("Manage Employees")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new EmployeePanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();


                                } else if (label.equals("Billing & Invoices")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new org.BillingPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();


                                } else if (label.equals("Reports & Analytics")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new org.ReportsPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();


                                } else if (label.equals("Manage Products")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new org.ProductsPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();

                                } else if (label.equals("Backup & Restore")) {
                                    pnlMainArea.removeAll();
                                    pnlMainArea.add(new org.BackupPanel(), BorderLayout.CENTER);
                                    pnlMainArea.revalidate();
                                    pnlMainArea.repaint();


                                } else {
                                    JOptionPane.showMessageDialog(null, label + " clicked!");
                                }
                            }
                        });




            pnlSidebar.add(btn);
            pnlSidebar.add(Box.createRigidArea(new Dimension(0, 12))); // බටන්ස් අතර හිස් අවකාශය (Gap)
        }

        add(pnlSidebar, BorderLayout.WEST);


        pnlMainArea = new JPanel(new BorderLayout());
        pnlMainArea.setBackground(new Color(245, 246, 250)); // නියම Off-White පැහැයක්
        pnlMainArea.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblWelcome = new JLabel("Welcome to Salon Dashboard", JLabel.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblWelcome.setForeground(new Color(127, 140, 141));
        pnlMainArea.add(lblWelcome, BorderLayout.CENTER);

        add(pnlMainArea, BorderLayout.CENTER);
    }
}