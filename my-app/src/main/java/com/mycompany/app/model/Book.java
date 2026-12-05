package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class Book {

    // Attributes
    private int bookId; // should only be referenced for H2/database operations, not the user
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private String description;

    // Constructor
    public Book(/*int bookId, */String isbn, String title,
                String author, String genre, String description) {
        // this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
    }

    // Empty Constructor
    public Book() {};

    // Abstract method
    public abstract String getFormat();

    // Database Methods ---------------------------
    public int getBookId() {return this.bookId;}
    public void setBookId(int x) {this.bookId = x;}

    // Getters
    public String getIsbn() {return isbn;}
    public String getTitle() {return title;}
    public String getAuthor() {return author;}
    public String getGenre() {return genre;}
    public String getDescription() {return description;}

    // Setters
    public void setIsbn(String isbn) {this.isbn = isbn;}
    public void setTitle(String title) {this.title = title;}
    public void setAuthor(String author) {this.author = author;}
    public void setGenre(String genre) {this.genre = genre;}
    public void setDescription(String description) {this.description = description;}

    // Database Interaction ---------------------------

    // abstract methods, force implementation
    public abstract void saveToDatabase() throws SQLException;
    public abstract void updateTuple() throws SQLException;
    public abstract void deleteTuple() throws SQLException;
    public abstract void printTuple() throws SQLException;

    public int insertBookRow(Connection conn) throws SQLException {
        String stmt = """
            INSERT INTO book (isbn, title, author, genre, description, format)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        // create Book tuple entry based on constructor values of subclass
        try (PreparedStatement pstmt = conn.prepareStatement(stmt, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, this.isbn);
            pstmt.setString(2, this.title);
            pstmt.setString(3, this.author);
            pstmt.setString(4, this.genre);
            pstmt.setString(5, this.description);
            pstmt.setString(6, getFormat());

            int affectedT = pstmt.executeUpdate();
            // sql statement failed to have effect
            if (affectedT == 0) {
                throw new SQLException("Inserting into book affected 0 rows.");
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedID = keys.getInt(1);
                    setBookId(generatedID);
                    return generatedID;
                }

                throw new SQLException("Failed to retrieve generated bookId");
            }

        }
    }


    // Update the common attributes of an existing book
    protected void updateBookRow(Connection conn) throws SQLException {

        int id = getBookId();

        if (id <= 0) {
            throw new SQLException("Invalid ID. ID cannot be less than 1");
        }

        String stmt = """
            UPDATE book
            SET isbn = ?,
                title = ?,
                author = ?,
                genre = ?,
                description = ?
            WHERE book_id = ?
        """;

        try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {

            pstmt.setString(1, this.isbn);
            pstmt.setString(2, this.title);
            pstmt.setString(3, this.author);
            pstmt.setString(4, this.genre);
            pstmt.setString(5, this.description);
            pstmt.setInt(6, id);

            int affectedT = pstmt.executeUpdate();

            if (affectedT != 1) {
                throw new SQLException(
                    "Updating book failed for book_id " + id
                );
            }
        }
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
