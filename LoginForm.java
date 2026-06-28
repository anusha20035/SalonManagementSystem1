package org;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginForm() {

        setTitle("Salon Management System - Secure Login");
        setSize(750, 450); // Image එකයි fields ටිකයි දෙපැත්තට දාන්න සයිස් එක හැදුවා
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        Color primaryColor = new Color(46, 65, 86);    // Dark Blue Gray
        Color accentColor = new Color(52, 152, 219);    // Accent Soft Blue
        Color backgroundColor = Color.WHITE;

        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setPreferredSize(new Dimension(350, 450));
        pnlLeft.setBackground(primaryColor);


        JLabel lblImage = new JLabel();
        try {

            URL imageUrl = new URL("https://media.istockphoto.com/id/143920428/photo/young-beautiful-woman-having-various-facial-treatment.jpg?s=612x612&w=0&k=20&c=vr_1cfNwvKO7qBSiaR9IoGHrH0onFjMuKVjJYS3NsTE=");
            ImageIcon rawIcon = new ImageIcon(imageUrl);


            Image scaledImage = rawIcon.getImage().getScaledInstance(350, 450, Image.SCALE_SMOOTH);
            lblImage.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {

            lblImage.setText("SALON SYSTEM");
            lblImage.setForeground(Color.WHITE);
            lblImage.setHorizontalAlignment(JLabel.CENTER);
            lblImage.setFont(new Font("Segoe UI", Font.BOLD, 24));
        }
        pnlLeft.add(lblImage, BorderLayout.CENTER);
        add(pnlLeft, BorderLayout.WEST);


        JPanel pnlRight = new JPanel();
        pnlRight.setBackground(backgroundColor);
        pnlRight.setLayout(new BoxLayout(pnlRight, BoxLayout.Y_AXIS));
        pnlRight.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblMainTitle = new JLabel("WELCOME BACK");
        lblMainTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblMainTitle.setForeground(primaryColor);
        lblMainTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(lblMainTitle);

        JLabel lblSubTitle = new JLabel("Please login to your account to continue.");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(Color.GRAY);
        lblSubTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(lblSubTitle);

        pnlRight.add(Box.createRigidArea(new Dimension(0, 30))); // Space


        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUser.setForeground(primaryColor);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(lblUser);

        pnlRight.add(Box.createRigidArea(new Dimension(0, 5)));

        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(320, 35));
        txtUsername.setPreferredSize(new Dimension(320, 35));
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(txtUsername);

        pnlRight.add(Box.createRigidArea(new Dimension(0, 20))); // Space


        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPass.setForeground(primaryColor);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(lblPass);

        pnlRight.add(Box.createRigidArea(new Dimension(0, 5)));

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(320, 35));
        txtPassword.setPreferredSize(new Dimension(320, 35));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRight.add(txtPassword);

        pnlRight.add(Box.createRigidArea(new Dimension(0, 30))); // Space

        // 🔘 Modern Login Button
        btnLogin = new JButton("LOGIN");
        btnLogin.setMaximumSize(new Dimension(320, 40));
        btnLogin.setPreferredSize(new Dimension(320, 40));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(primaryColor);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Button Hover Effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(accentColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(primaryColor);
            }
        });

        pnlRight.add(btnLogin);
        add(pnlRight, BorderLayout.CENTER);


        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter both Username and Password!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    java.sql.Connection connection = DBConnection.getInstance().getConnection();

                    if (connection == null) {
                        JOptionPane.showMessageDialog(null, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String query = "SELECT * FROM users WHERE username = ? AND password = ?";
                    java.sql.PreparedStatement pst = connection.prepareStatement(query);
                    pst.setString(1, username);
                    pst.setString(2, password);

                    java.sql.ResultSet rs = pst.executeQuery();

                    if (rs.next()) {
                        JOptionPane.showMessageDialog(null, "Login Success! Welcome " + username);

                        Dashboard dashboard = new Dashboard(username);
                        dashboard.setVisible(true);

                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid Username or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (java.sql.SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}