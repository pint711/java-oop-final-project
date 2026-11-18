/*
    Creates a class object / a tuple in the databse.
*/

package com.mycompany.app.model.actions;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.Scanner; // turn this into gui later


public class Add {
    public void create(int lit_type) {
        // JDBC vars
        String jdbcUrl = "jdbc:h2:~/testdb";
        String username = "super_user";
        String password = "super";

        // lit_type
        // 0 = Book
        // 1 = Ebook
        // 2 = Audiobook
        // change this later
        //

        Scanner input = new Scanner(System.in);

        System.out.println("|-|-|-| Input tuple data |-|-|-|");
        System.out.println("May leave blank");

        // all Lit types will should have a title
        System.out.print("Title: ");
        String title = input.nextLine();

        // Create a Book
        if (lit_type == 0) {
            System.out.print("ISBN#: ");
            String ISBN = input.nextLine();

            System.out.print("Author: ");
            String author = input.nextLine();

            System.out.print("Genre: ");
            String genre = input.nextLine();

            System.out.print("Description: ");
            String description = input.nextLine();

            // SQL
            String createTableSQL =
                "CREATE TABLE IF NOT EXISTS BOOK (" +
                "ISBN VARCHAR(20) PRIMARY KEY, " +
                "Title VARCHAR(100), " +
                "Author VARCHAR(100), " +
                "Genre VARCHAR(50), " +
                "Description VARCHAR(500))";

            // Insert a tuple into the BOOK table
            String sql = "INSERT INTO BOOK (Title, ISBN, Author, Genre, Description) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
                Statement stmt = conn.createStatement();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    stmt.execute(createTableSQL);

                    pstmt.setString(1, title);
                    pstmt.setString(2, ISBN);
                    pstmt.setString(3, author);
                    pstmt.setString(4, genre);
                    pstmt.setString(5, description);

                    int insertRow = pstmt.executeUpdate();
                    if (insertRow > 0) {
                        System.out.println("Book tuple created successfully");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
        }
    }
}
