package com.mycompany.app.repositories;

import com.mycompany.app.model.*;
import java.util.List;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Locale;

public class SearchCatalog{
    public enum SearchField{
        TITLE, ISBN, AUTHOR
    }

    public List<Book> searchBooks(SearchField field, String searchText, String genre, String format) throws SQLException{
        List<Book> books = new ArrayList<>();

        // Map the selected search field to a known database column.
        String searchColumn = switch (field) {
            case TITLE -> "b.title";
            case ISBN -> "b.isbn";
            case AUTHOR -> "b.author";
        };
        boolean partialMatch = field != SearchField.ISBN;

        String searchCondition = partialMatch
                ? "LOWER(" + searchColumn + ") LIKE ?"
                : searchColumn + " = ?";

        // Join the subtype tables so each result can be rebuilt as its actual Book subclass.
        StringBuilder sql = new StringBuilder("""
            SELECT b.book_id, b.isbn, b.title, b.author, b.genre, b.description, b.format,
                   p.page_count, e.word_count, a.length
            FROM book b
            LEFT JOIN physical p ON p.book_id = b.book_id
            LEFT JOIN ebook e ON e.book_id = b.book_id
            LEFT JOIN audiobook a ON a.book_id = b.book_id
            WHERE
            """).append(searchCondition);

        boolean filterByGenre = genre != null && !genre.isBlank();
        boolean filterByFormat = format != null && !format.isBlank();
        if (filterByGenre) {
            sql.append(" AND LOWER(b.genre) = LOWER(?)");
        }
        if (filterByFormat) {
            sql.append(" AND LOWER(b.format) = LOWER(?)");
        }
        sql.append(" ORDER BY b.title, b.book_id");

        DatabaseManager.ensureSchemaFor(Book.class);
        DatabaseManager.ensureSchemaFor(Physical.class);
        DatabaseManager.ensureSchemaFor(Ebook.class);
        DatabaseManager.ensureSchemaFor(Audiobook.class);

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            String normalizedSearchText = searchText.trim();
            if (partialMatch) {
                statement.setString(1, "%" + normalizedSearchText.toLowerCase(Locale.ROOT) + "%");
            } else {
                statement.setString(1, normalizedSearchText);
            }

            int parameterIndex = 2;
            if (filterByGenre) {
                statement.setString(parameterIndex++, genre.trim());
            }
            if (filterByFormat) {
                statement.setString(parameterIndex, format.trim());
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String isbn = resultSet.getString("isbn");
                    String title = resultSet.getString("title");
                    String author = resultSet.getString("author");
                    String bookGenre = resultSet.getString("genre");
                    String description = resultSet.getString("description");
                    Book book;

                    switch (resultSet.getString("format")) {
                        case "Physical":
                            book = new Physical(
                                    isbn, title, author, bookGenre, description,
                                    resultSet.getInt("page_count"));
                            break;
                        case "Ebook":
                            book = new Ebook(
                                    isbn, title, author, bookGenre, description,
                                    resultSet.getInt("word_count"));
                            break;
                        case "Audiobook":
                            book = new Audiobook(
                                    isbn, title, author, bookGenre, description,
                                    resultSet.getInt("length"));
                            break;
                        default:
                            throw new SQLException("Unknown book format in database.");
                    }

                    book.setBookId(resultSet.getInt("book_id"));
                    books.add(book);
                }
            }
        }
        return books;
    }
}
