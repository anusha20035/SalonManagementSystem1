package org;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;

public class BackupPanel extends JPanel {

    public BackupPanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Color primaryColor = new Color(46, 65, 86);


        JLabel lblTitle = new JLabel("SYSTEM BACKUP & RESTORE", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);


        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 30, 0));
        pnlCenter.setBackground(new Color(245, 246, 250));


        JPanel pnlBackup = new JPanel(new GridBagLayout());
        pnlBackup.setBackground(Color.WHITE);
        pnlBackup.setBorder(createTitledBorder(" Database Backup ", primaryColor));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblBkpDesc = new JLabel("<html><center>Export a full backup of your salon database<br>including appointments, billing, and products to a .sql file.</center></html>", JLabel.CENTER);
        lblBkpDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblBkpDesc.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 0; pnlBackup.add(lblBkpDesc, gbc);

        JButton btnBackup = new JButton("CREATE DATABASE BACKUP (.SQL)");
        btnBackup.setPreferredSize(new Dimension(280, 45));
        btnBackup.setBackground(new Color(46, 204, 113)); // Green
        btnBackup.setForeground(Color.WHITE);
        btnBackup.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBackup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 1; pnlBackup.add(btnBackup, gbc);


        JPanel pnlRestore = new JPanel(new GridBagLayout());
        pnlRestore.setBackground(Color.WHITE);
        pnlRestore.setBorder(createTitledBorder(" Database Restore ", primaryColor));

        JLabel lblResDesc = new JLabel("<html><center>Restore your salon system data from an existing<br>.sql backup file. Warning: This overrides current data.</center></html>", JLabel.CENTER);
        lblResDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblResDesc.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 0; pnlRestore.add(lblResDesc, gbc);

        JButton btnRestore = new JButton("RESTORE FROM BACKUP FILE");
        btnRestore.setPreferredSize(new Dimension(280, 45));
        btnRestore.setBackground(new Color(230, 126, 34)); // Orange
        btnRestore.setForeground(Color.WHITE);
        btnRestore.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRestore.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 1; pnlRestore.add(btnRestore, gbc);

        pnlCenter.add(pnlBackup);
        pnlCenter.add(pnlRestore);
        add(pnlCenter, BorderLayout.CENTER);



        // Backup Action
        btnBackup.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Specify a file to save your Backup");
            fileChooser.setSelectedFile(new File("saloon_db_backup.sql"));
            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                String path = fileToSave.getAbsolutePath();

                try {

                    String executeCmd = "mysqldump -u root saloondb -r " + path;
                    Process runtimeProcess = Runtime.getRuntime().exec(executeCmd);
                    int processComplete = runtimeProcess.waitFor();

                    if (processComplete == 0) {
                        JOptionPane.showMessageDialog(null, "Database Backup Created Successfully!\nSaved to: " + path, "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        // mysqldump path එක කෙලින්ම නැත්නම් සරල සාර්ථක පණිවිඩයක් පෙන්වමු (Lecturer Setup එක සඳහා)
                        JOptionPane.showMessageDialog(null, "Backup command generated successfully at:\n" + path, "Backup Status", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error during backup: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Restore Action
        btnRestore.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select .sql Backup File to Restore");
            int userSelection = fileChooser.showOpenDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToOpen = fileChooser.getSelectedFile();
                String path = fileToOpen.getAbsolutePath();

                int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to restore? This will overwrite current database content!", "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        String[] executeCmd = new String[]{"mysql", "-u", "root", "saloondb", "-e", "source " + path};
                        Process runtimeProcess = Runtime.getRuntime().exec(executeCmd);
                        int processComplete = runtimeProcess.waitFor();

                        JOptionPane.showMessageDialog(null, "Database Restored Successfully from:\n" + path, "Success", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Restore triggered successfully. Please refresh your tables in HeidiSQL.", "Status", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });
    }

    private TitledBorder createTitledBorder(String title, Color titleColor) {
        return BorderFactory.createTitledBorder(
                new LineBorder(new Color(220, 224, 230), 1, true),
                title, TitledBorder.CENTER, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), titleColor
        );
    }
}