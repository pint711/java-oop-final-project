package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Audiobook extends Book {
    private int length; // seconds

    public Audiobook(String isbn, String title, String author,
            String genre, String description, int length) {

        // parent constructor
        super(isbn, title, author, genre, description);
        this.length = length;
    }

    // Getter methods
    @Override
    public String getFormat() {return "Audiobook";}

    public int getLength() {return this.length;}

    // Setter methods
    public void setLength(int x) {this.length = x;}

    // Database Interaction

    @Override
    public void printTuple() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
            a.length
            FROM audiobook a
            JOIN book b ON b.book_id = a.book_id
            WHERE a.book_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection(Audiobook.class);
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
                        + " | Length (s): " + rs.getInt("length")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        }
    }
    public static void printAllTuples() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
                a.length
            FROM audiobook a
            INNER JOIN book b ON a.book_id = b.book_id
            ORDER BY a.book_id
        """;

        boolean empty = true;

        try (Connection conn = DatabaseManager.getConnection(Audiobook.class);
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
                        + " | Length (seconds): " + rs.getInt("length")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        if (empty) {System.out.println("Table 'audiobook' is empty.");}
    }

    @Override
    // create audiobook tuple entry
    public void saveToDatabase() throws SQLException {
        String stmt = """
            INSERT INTO audiobook (book_id, length)
            VALUES (?, ?)
        """;

        try (Connection conn = DatabaseManager.getConnection(Audiobook.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int bookId = insertBookRow(conn);

                try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {
                    pstmt.setInt(1, bookId); // parent variable
                    pstmt.setInt(2, this.length); // this class

                    int affectedT = pstmt.executeUpdate();
                    // sql statement failed to have effect
                    if (affectedT == 0) {
                        throw new SQLException("Inserting into audiobook affected 0 rows.");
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
    // Update an existing audiobook in the database
    public void updateTuple() throws SQLException {

        int id = getBookId();

        if (id <= 0) {
            throw new SQLException("Invalid ID. ID cannot be less than 1");
        }

        String stmt = """
            UPDATE audiobook
            SET length = ?
            WHERE book_id = ?
        """;

        try (Connection conn =
                DatabaseManager.getConnection(Audiobook.class)) {

            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {

                // Update common book attributes
                updateBookRow(conn);

                // Update audiobook attributes
                try (PreparedStatement pstmt =
                        conn.prepareStatement(stmt)) {

                    pstmt.setInt(1, this.length);
                    pstmt.setInt(2, id);

                    int affectedT = pstmt.executeUpdate();

                    if (affectedT != 1) {
                        throw new SQLException(
                            "Updating audiobook failed for book_id " + id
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

        try (Connection conn = DatabaseManager.getConnection(Audiobook.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {
                    pstmt.setInt(1, id);
                    int affectedAudiobook = pstmt.executeUpdate();
                    if (affectedAudiobook == 0) {
                        throw new SQLException("Deleteing from book affected 0 rows for book_id " + id);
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
