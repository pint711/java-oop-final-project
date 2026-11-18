/*
    Read all tuples from a table from the database.
*/

package com.mycompany.app.model.actions;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Read {
    public void read(int lit_type) {

        /*
            These lines are repeated in Add.java
            Could implement an OOP concept to eliminate this redundancy
        */

        // JDBC vars
        String jdbcUrl = "jdbc:h2:~/testdb";
        String username = "super_user";
        String password = "super";

        // lit_type
        // 0 = Book
        // 1 = Ebook
        // 2 = Audiobook
        // change this later

        System.out.println("|-|-|-| Read from a table |-|-|-|");

        if (lit_type == 0) {
            String readTableSQL =
                "SELECT * FROM BOOK";

            try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
                PreparedStatement pstmt = conn.prepareStatement(readTableSQL)) {

                // loop and read each tuple
                    ResultSet rs = pstmt.executeQuery();

                boolean remRows = false; // has remaining rows to read
                while (rs.next()) {
                    remRows = true;
                    System.out.println("ISBN: | " + rs.getString("ISBN") +
                    " | Title: " + rs.getString("Title") +
                    " | Author: " + rs.getString("Author") +
                    " | Genre: " + rs.getString("Genre") +
                    " | Description: " + rs.getString("Description"));
                }

                if (!remRows) {
                    System.out.println("No tuples in table");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
