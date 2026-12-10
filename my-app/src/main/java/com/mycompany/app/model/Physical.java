package com.mycompany.app.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Physical extends Book {

    private int pageCount;

    public Physical(String isbn, String title, String author,
            String genre, String description, int pageCount) {

        // parent constructor
        super(isbn, title, author, genre, description);
        this.pageCount = pageCount;

    }

    // Getter methods
    @Override
    public String getFormat() {return "Physical";}

    public int getPageCount() {return this.pageCount;}

    // Setters
    public void setPageCount(int x) {this.pageCount = x;}

    // Database Interaction

    @Override
    public void printTuple() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
            p.page_count
            FROM physical p
            JOIN book b ON b.book_id = p.book_id
            WHERE p.book_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection(Physical.class);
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
                        + " | Page Count: " + rs.getInt("page_count")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        }
    }

    // view all tuples in the 'physical' table
    // later have return Strings/list of Strings
    public static void printAllTuples() throws SQLException {
        String stmt = """
            SELECT b.isbn, b.title, b.author, b.genre, b.description, b.format,
                p.page_count
            FROM physical p
            INNER JOIN book b ON p.book_id = b.book_id
            ORDER BY p.book_id
        """;

        boolean empty = true;

        try (Connection conn = DatabaseManager.getConnection(Physical.class);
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
                        + " | Pages: " + rs.getInt("page_count")
                        + " | Description: " + rs.getString("description")
                    );
                }
            }
        if (empty) {System.out.println("Table 'physical' is empty.");}
    }

    @Override
    // create physical tuple entry
    public void saveToDatabase() throws SQLException {
        String stmt = """
            INSERT INTO physical (book_id, page_count)
            VALUES (?, ?)
        """;

        try (Connection conn = DatabaseManager.getConnection(Physical.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int bookId = insertBookRow(conn);

                try (PreparedStatement pstmt = conn.prepareStatement(stmt)) {
                    pstmt.setInt(1, bookId); // parent variable
                    pstmt.setInt(2, this.pageCount); // this class

                    int affectedT = pstmt.executeUpdate();
                    // sql statement failed to have effect
                    if (affectedT == 0) {
                        throw new SQLException("Inserting into physical affected 0 rows.");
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
    // Update an existing physical book in the database
    public void updateTuple() throws SQLException {

        int id = getBookId();

        if (id <= 0) {
            throw new SQLException("Invalid ID. ID cannot be less than 1");
        }

        String stmt = """
            UPDATE physical
            SET page_count = ?
            WHERE book_id = ?
        """;

        try (Connection conn =
                DatabaseManager.getConnection(Physical.class)) {

            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {

                // Update common book attributes
                updateBookRow(conn);

                // Update physical book attributes
                try (PreparedStatement pstmt =
                        conn.prepareStatement(stmt)) {

                    pstmt.setInt(1, this.pageCount);
                    pstmt.setInt(2, id);

                    int affectedT = pstmt.executeUpdate();

                    if (affectedT != 1) {
                        throw new SQLException(
                            "Updating physical failed for book_id " + id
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

        String physical_stmt = """
            DELETE FROM physical
            WHERE book_id = ?
        """;
        String book_stmt = """
            DELETE FROM book
            WHERE book_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection(Physical.class)) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement pstmt = conn.prepareStatement(physical_stmt)) {
                    pstmt.setInt(1, id);
                    int affectedPhysical = pstmt.executeUpdate();
                    if (affectedPhysical == 0) {
                        throw new SQLException("Deleteing from physical affected 0 rows for book_id " + id);
                    }
                }
                try (PreparedStatement pstmt = conn.prepareStatement(book_stmt)) {
                    pstmt.setInt(1, id);
                    int affectedPhysical = pstmt.executeUpdate();
                    if (affectedPhysical == 0) {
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
