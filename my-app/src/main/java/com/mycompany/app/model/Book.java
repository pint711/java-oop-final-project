
package com.mycompany.app.model;

public abstract class Book {

    // Attributes
    private int bookId; // * to be inherited / come from a base class
    private String isbn;
    private String title;  // *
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

    // Abstract method
    public abstract String getFormat();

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
}
