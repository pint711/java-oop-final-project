package edu.utrgv.model;

public class Book {

    // Attributes
    private int bookId;
    private String title;
    private String author;
    private String genre;
    private String description;

    // Constructor
    public Book(int bookId, String title, String author,
                String genre, String description) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
    }
    
    // Getters
public int getBookId() {
    return bookId;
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