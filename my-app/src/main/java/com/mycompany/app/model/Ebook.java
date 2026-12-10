package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Ebook extends Book {
    private int word_count;

    public Ebook(String isbn, String title, String author,
            String genre, String description, int word_count) {

        // parent constructor
        super(isbn, title, author, genre, description);
        this.word_count = word_count;
    }

    // Getter methods
    @Override
    public String getFormat() {return "Ebook";}

    public int getWord_count() {return this.word_count;}

    // Setter methods
    public void setWord_count(int x) {this.word_count = x;}

    // Database Interaction

    @Override
    public void printTuple() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
            e.word_count
            FROM ebook e
            JOIN book b ON b.book_id = e.book_id
            WHERE e.book_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection(Ebook.class);
            PreparedStatement pstmt = conn.prepareStatement(stmt)) {

            pstmt.setInt(1, getBookId());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println(
                        "ISBN: " + rs.getString("isbn")
                        + " | Title: " + rs.getString("title")
                        + " | Author: " + rs.getString("author")
                        + " | Genre: " + rs.getString("genre")
                        + " | Format: " + rs.getString("format")
                        + " | Word Count: " + rs.getInt("word_count")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        }
    }

    public static void printAllTuples() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
                e.word_count
            FROM ebook e
            INNER JOIN book b ON e.book_id = b.book_id
            ORDER BY e.book_id
        """;

        boolean empty = true;

        try (Connection conn = DatabaseManager.getConnection(Ebook.class);
            PreparedStatement pstmt = conn.prepareStatement(stmt);
            ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    empty = false;
                    System.out.println(
                        "ISBN: " + rs.getString("isbn")
                        + " | Title: " + rs.getString("title")
                        + " | Author: " + rs.getString("author")
                        + " | Genre: " + rs.getString("genre")
                        + " | Format: " + rs.getString("format")
                        + " | Word Count: " + rs.getInt("word_count")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        if (empty) {System.out.println("Table 'ebook' is empty.");}
    }

    @Override
    // create ebook tuple entry
    public void saveToDatabase() throws SQLException {
        String stmt = """
            INSERT INTO ebook (book_id, word_count)
            VALUES (?, ?)
        """;

        try (Connection conn = DatabaseManager.getConnection(Ebook.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int bookId = insertBookRow(conn);

                try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {
                    pstmt.setInt(1, bookId); // parent variable
                    pstmt.setInt(2, this.word_count); // this class

                    int affectedT = pstmt.executeUpdate();
                    // sql statement failed to have effect
                    if (affectedT == 0) {
                        throw new SQLException("Inserting into ebook affected 0 rows.");
                    }
                }

                conn.commit();
            // transaction cleanup for if transaction fails
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally { // resets to before transaction started
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    // Update an existing ebook in the database
    public void updateTuple() throws SQLException {

        int id = getBookId();

        if (id <= 0) {
            throw new SQLException("Invalid ID. ID cannot be less than 1");
        }

        String stmt = """
            UPDATE ebook
            SET word_count = ?
            WHERE book_id = ?
        """;

        try (Connection conn =
                DatabaseManager.getConnection(Ebook.class)) {

            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {

                // Update common book attributes
                updateBookRow(conn);

                // Update ebook attributes
                try (PreparedStatement pstmt =
                        conn.prepareStatement(stmt)) {

                    pstmt.setInt(1, this.word_count);
                    pstmt.setInt(2, id);

                    int affectedT = pstmt.executeUpdate();

                    if (affectedT != 1) {
                        throw new SQLException(
                            "Updating ebook failed for book_id " + id
                        );
                    }
                }

                conn.commit();

            } catch (SQLException e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }

                throw e;

            } finally {

                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {}
            }
        }
    }


    @Override
    // deletes tuple from the database
    public void deleteTuple() throws SQLException {

        int id = super.getBookId();
        if (id <= 0) {throw new SQLException("Invalid ID. ID cannot be less than 1");}

        String stmt = """
            DELETE FROM book
            WHERE book_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection(Ebook.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {
                    pstmt.setInt(1, id);
                    int affectedEbook = pstmt.executeUpdate();
                    if (affectedEbook == 0) {
                        throw new SQLException("`Deleting from book affected 0 rows for book_id " + id);
                    }
                }
            conn.commit();
        // rollback transcation if fails
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {}
            }
        }
    }
}
