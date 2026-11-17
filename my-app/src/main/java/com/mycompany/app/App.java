package com.mycompany.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import com.mycompany.app.model.Book;

public class App {
    public static void main(String[] args) {

        Book a = new Book();
        a.databaseCreate();

        System.out.println("testing out maven for this project");


        String jdbcUrl = "jdbc:h2:~/testdb";
        String username = "super_user";
        String password = "super";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
            while (rs.next()) {
                System.out.println("Table: " + rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
