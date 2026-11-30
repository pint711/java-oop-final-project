package com.mycompany.app.repositories;

import com.mycompany.app.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class PersonalCollection {
    public void addBook(Book book) throws SQLException{
        if (book == null || book.getBookId() <= 0) {
            throw new IllegalArgumentException("Only a book saved in the catalog can be added.");
        }

        int id = book.getBookId();
        String sql = "INSERT INTO personal_collection (book_id) VALUES (?)";

        try (Connection connection = DatabaseManager.getConnection(Book.class);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    public void removeBook(Book book) throws SQLException{
        if (book == null || book.getBookId() <= 0) {
            throw new IllegalArgumentException("Only a saved catalog book can be removed.");
        }

        String sql = "DELETE FROM personal_collection WHERE book_id = ?";

        // Remove the collection link only; the catalog book remains in the database.
        try (Connection connection = DatabaseManager.getConnection(Book.class);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, book.getBookId());
            statement.executeUpdate();
        }
    }

    public List<Book> getBooks() throws SQLException{
        List<Book> books = new ArrayList<>();

        // Ensure the tables referenced by the subtype joins exist.
        DatabaseManager.ensureSchemaFor(Book.class);
        DatabaseManager.ensureSchemaFor(Physical.class);
        DatabaseManager.ensureSchemaFor(Ebook.class);
        DatabaseManager.ensureSchemaFor(Audiobook.class);

        String sql = """
            SELECT b.book_id, b.isbn, b.title, b.author, b.genre, b.description, b.format,
                   p.page_count, e.word_count, a.length
            FROM personal_collection pc
            JOIN book b ON b.book_id = pc.book_id
            LEFT JOIN physical p ON p.book_id = b.book_id
            LEFT JOIN ebook e ON e.book_id = b.book_id
            LEFT JOIN audiobook a ON a.book_id = b.book_id
            ORDER BY LOWER(b.title), b.book_id
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String isbn = resultSet.getString("isbn");
                String title = resultSet.getString("title");
                String author = resultSet.getString("author");
                String genre = resultSet.getString("genre");
                String description = resultSet.getString("description");
                Book book;

                // Recreate each row as its concrete Book subtype.
                switch (resultSet.getString("format")) {
                    case "Physical":
                        book = new Physical(
                                isbn, title, author, genre, description,
                                resultSet.getInt("page_count"));
                        break;
                    case "Ebook":
                        book = new Ebook(
                                isbn, title, author, genre, description,
                                resultSet.getInt("word_count"));
                        break;
                    case "Audiobook":
                        book = new Audiobook(
                                isbn, title, author, genre, description,
                                resultSet.getInt("length"));
                        break;
                    default:
                        throw new SQLException("Unknown book format in database.");
                }

                book.setBookId(resultSet.getInt("book_id"));
                books.add(book);
            }
        }

        return books;
    }
}
