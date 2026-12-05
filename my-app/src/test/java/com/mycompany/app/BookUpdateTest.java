
package com.mycompany.app;

import com.mycompany.app.model.Physical;
import com.mycompany.app.model.DatabaseManager;

import com.mycompany.app.model.Book;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Audiobook;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class BookUpdateTest {

    @Test
    void physicalUpdatePersists() throws SQLException {

        Physical book = new Physical(
            "UPDATE-TEST-001",
            "Original Title",
            "Original Author",
            "Fiction",
            "Original Description",
            300
        );

        book.saveToDatabase();

        try {

            int originalId = book.getBookId();

            // Modify the Java object
            book.setIsbn("UPDATE-TEST-002");
            book.setTitle("Updated Title");
            book.setAuthor("Updated Author");
            book.setGenre("Adventure");
            book.setDescription("Updated Description");
            book.setPageCount(450);

            // Persist the changes
            book.updateTuple();

            String stmt = """
                SELECT b.isbn, b.title, b.author,
                       b.genre, b.description, b.format,
                       p.page_count
                FROM book b
                JOIN physical p ON b.book_id = p.book_id
                WHERE b.book_id = ?
            """;

            try (Connection conn =
                    DatabaseManager.getConnection(Physical.class);

                 PreparedStatement pstmt =
                    conn.prepareStatement(stmt)) {

                pstmt.setInt(1, originalId);

                try (ResultSet rs = pstmt.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals("UPDATE-TEST-002",
                                 rs.getString("isbn"));

                    assertEquals("Updated Title",
                                 rs.getString("title"));

                    assertEquals("Updated Author",
                                 rs.getString("author"));

                    assertEquals("Adventure",
                                 rs.getString("genre"));

                    assertEquals("Updated Description",
                                 rs.getString("description"));

                    assertEquals("Physical",
                                 rs.getString("format"));

                    assertEquals(450,
                                 rs.getInt("page_count"));

                    assertEquals(originalId, book.getBookId());

                    assertFalse(rs.next());
                }
            }

        } finally {

            // Remove the test book from the database
            book.deleteTuple();
        }
    }


    @Test
    void ebookUpdatePersists() throws SQLException {

        Ebook book = new Ebook(
            "EBOOK-UPDATE-001",
            "Original Ebook",
            "Original Author",
            "Fiction",
            "Original Description",
            50000
        );

        book.saveToDatabase();

        try {

            int originalId = book.getBookId();

            book.setIsbn("EBOOK-UPDATE-002");
            book.setTitle("Updated Ebook");
            book.setAuthor("Updated Author");
            book.setGenre("Adventure");
            book.setDescription("Updated Description");
            book.setWord_count(75000);

            // Update through a parent class reference
            Book selectedBook = book;
            selectedBook.updateTuple();

            String stmt = """
                SELECT b.isbn, b.title, b.author,
                       b.genre, b.description, b.format,
                       e.word_count
                FROM book b
                JOIN ebook e ON b.book_id = e.book_id
                WHERE b.book_id = ?
            """;

            try (Connection conn =
                    DatabaseManager.getConnection(Ebook.class);

                 PreparedStatement pstmt =
                    conn.prepareStatement(stmt)) {

                pstmt.setInt(1, originalId);

                try (ResultSet rs = pstmt.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals("EBOOK-UPDATE-002",
                                 rs.getString("isbn"));

                    assertEquals("Updated Ebook",
                                 rs.getString("title"));

                    assertEquals("Updated Author",
                                 rs.getString("author"));

                    assertEquals("Adventure",
                                 rs.getString("genre"));

                    assertEquals("Updated Description",
                                 rs.getString("description"));

                    assertEquals("Ebook",
                                 rs.getString("format"));

                    assertEquals(75000,
                                 rs.getInt("word_count"));

                    assertEquals(originalId, book.getBookId());

                    assertFalse(rs.next());
                }
            }

        } finally {
            book.deleteTuple();
        }
    }


    @Test
    void audiobookUpdatePersists() throws SQLException {

        Audiobook book = new Audiobook(
            "AUDIO-UPDATE-001",
            "Original Audiobook",
            "Original Author",
            "Fiction",
            "Original Description",
            3600
        );

        book.saveToDatabase();

        try {

            int originalId = book.getBookId();

            book.setIsbn("AUDIO-UPDATE-002");
            book.setTitle("Updated Audiobook");
            book.setAuthor("Updated Author");
            book.setGenre("Adventure");
            book.setDescription("Updated Description");
            book.setLength(7200);

            // Update through a parent class reference
            Book selectedBook = book;
            selectedBook.updateTuple();

            String stmt = """
                SELECT b.isbn, b.title, b.author,
                       b.genre, b.description, b.format,
                       a.length
                FROM book b
                JOIN audiobook a ON b.book_id = a.book_id
                WHERE b.book_id = ?
            """;

            try (Connection conn =
                    DatabaseManager.getConnection(Audiobook.class);

                 PreparedStatement pstmt =
                    conn.prepareStatement(stmt)) {

                pstmt.setInt(1, originalId);

                try (ResultSet rs = pstmt.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals("AUDIO-UPDATE-002",
                                 rs.getString("isbn"));

                    assertEquals("Updated Audiobook",
                                 rs.getString("title"));

                    assertEquals("Updated Author",
                                 rs.getString("author"));

                    assertEquals("Adventure",
                                 rs.getString("genre"));

                    assertEquals("Updated Description",
                                 rs.getString("description"));

                    assertEquals("Audiobook",
                                 rs.getString("format"));

                    assertEquals(7200,
                                 rs.getInt("length"));

                    assertEquals(originalId, book.getBookId());

                    assertFalse(rs.next());
                }
            }

        } finally {
            book.deleteTuple();
        }
    }


    @Test
    void unsavedBookCannotBeUpdated() {

        Physical physical = new Physical(
            "UNSAVED-P",
            "Unsaved Physical",
            "Test Author",
            "Fiction",
            "Test Description",
            300
        );

        Ebook ebook = new Ebook(
            "UNSAVED-E",
            "Unsaved Ebook",
            "Test Author",
            "Fiction",
            "Test Description",
            50000
        );

        Audiobook audiobook = new Audiobook(
            "UNSAVED-A",
            "Unsaved Audiobook",
            "Test Author",
            "Fiction",
            "Test Description",
            3600
        );

        assertThrows(SQLException.class, physical::updateTuple);
        assertThrows(SQLException.class, ebook::updateTuple);
        assertThrows(SQLException.class, audiobook::updateTuple);
    }


    @Test
    void deletedBookCannotBeUpdated() throws SQLException {

        Physical book = new Physical(
            "DELETED-TEST",
            "Deleted Book",
            "Test Author",
            "Fiction",
            "Test Description",
            300
        );

        book.saveToDatabase();
        book.deleteTuple();

        book.setTitle("Attempted Update");

        assertThrows(SQLException.class, book::updateTuple);
    }


    @Test
    void updateDoesNotAffectOtherBooks() throws SQLException {

        Physical first = new Physical(
            "ISOLATION-001",
            "First Book",
            "First Author",
            "Fiction",
            "First Description",
            300
        );

        Physical second = new Physical(
            "ISOLATION-002",
            "Second Book",
            "Second Author",
            "Adventure",
            "Second Description",
            500
        );

        first.saveToDatabase();

        try {
            second.saveToDatabase();

            try {

                first.setTitle("Updated First Book");
                first.setPageCount(450);
                first.updateTuple();

                String stmt = """
                    SELECT b.title, b.author, b.isbn,
                           b.genre, b.description, p.page_count
                    FROM book b
                    JOIN physical p ON b.book_id = p.book_id
                    WHERE b.book_id = ?
                """;

                try (Connection conn =
                        DatabaseManager.getConnection(Physical.class);

                     PreparedStatement pstmt =
                        conn.prepareStatement(stmt)) {

                    pstmt.setInt(1, second.getBookId());

                    try (ResultSet rs = pstmt.executeQuery()) {

                        assertTrue(rs.next());

                        assertEquals("Second Book",
                                     rs.getString("title"));

                        assertEquals("Second Author",
                                     rs.getString("author"));

                        assertEquals("ISOLATION-002",
                                     rs.getString("isbn"));

                        assertEquals("Adventure",
                                     rs.getString("genre"));

                        assertEquals("Second Description",
                                     rs.getString("description"));

                        assertEquals(500,
                                     rs.getInt("page_count"));
                    }
                }

            } finally {
                second.deleteTuple();
            }

        } finally {
            first.deleteTuple();
        }
    }


    @Test
    void failedChildUpdateRollsBackParent() throws SQLException {

        Physical book = new Physical(
            "ROLLBACK-001",
            "Original Title",
            "Test Author",
            "Fiction",
            "Original Description",
            300
        );

        book.saveToDatabase();

        int id = book.getBookId();

        try {

            // Deliberately remove the test book's child record
            try (Connection conn =
                    DatabaseManager.getConnection(Physical.class);

                 PreparedStatement pstmt = conn.prepareStatement(
                    "DELETE FROM physical WHERE book_id = ?")) {

                pstmt.setInt(1, id);
                assertEquals(1, pstmt.executeUpdate());
            }

            // Attempt to update both tables
            book.setTitle("Updated Title");
            book.setPageCount(450);

            assertThrows(SQLException.class, book::updateTuple);

            // Verify that the parent update was rolled back
            try (Connection conn =
                    DatabaseManager.getConnection(Physical.class);

                 PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT title FROM book WHERE book_id = ?")) {

                pstmt.setInt(1, id);

                try (ResultSet rs = pstmt.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals("Original Title",
                                 rs.getString("title"));
                }
            }

        } finally {

            // Remove the remaining parent test record
            try (Connection conn =
                    DatabaseManager.getConnection(Physical.class);

                 PreparedStatement pstmt = conn.prepareStatement(
                    "DELETE FROM book WHERE book_id = ?")) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
        }
    }






}
