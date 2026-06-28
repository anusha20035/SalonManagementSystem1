package org;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static DBConnection dbConnection;
    private Connection connection;

    // Constructor එක ඇතුළේදී database එකට connect වෙනවා
    private DBConnection() {
        try {
            // ඔයා කලින් හදපු database එකේ නම 'saloondb' නේද?
            // මෙතන root සහ password එක ඔයාගේ MySQL Workbench එකේ ඒවාට ගැලපෙන්න වෙනස් කරන්න.
            String url = "jdbc:mysql://localhost:3306/saloondb";
            String user = "root";
            String password = "Anu2003"; // 👈 ඔයාගේ MySQL Workbench password එක මෙතනට දාන්න

            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database Connected Successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // බාහිරින් connection එක ලබාගන්නා ක්‍රමය (Singleton)
    public static DBConnection getInstance() {
        if (dbConnection == null) {
            dbConnection = new DBConnection();
        }
        return dbConnection;
    }

    public Connection getConnection() {
        return connection;
    }
}