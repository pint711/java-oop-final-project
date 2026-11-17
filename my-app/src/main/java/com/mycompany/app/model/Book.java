package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Book extends Literature{

    // Attributes
    private int bookId;
    private String isbn;
    // private String title;
    private String author;
    private String genre;
    private String description;

    // Constructor
    public Book(int bookId, String isbn, String title,
                String author, String genre, String description) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
    }

    // Empty Constructor
    public Book() {};

    // Getters
    public int getBookId() {
        return bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getDescription() {
        return description;
    }

    // Setters
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public void databaseCreate() {
        String jdbcUrl = "jdbc:h2:~/testdb";
        String username = "super_user";
        String password = "super";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
            Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS Book (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "isbn VARCHAR(20) UNIQUE, " +
                            "title VARCHAR(100), " +
                            "author VARCHAR(100), " +
                            "genre VARCHAR(100), " +
                            "description VARCHAR(2000))";
            stmt.execute(sql);

            stmt.executeUpdate("INSERT INTO Book (title) VALUES ('test book')");
            System.out.println("Database created and data inserted.");

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
