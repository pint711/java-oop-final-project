# Running and Compiling
compile
```
mvn compile 
# or
mvn clean compile
```

run
```
mvn exec:java -Dexec.mainClass="com.mycompany.app.App"
```

run and compile
```
mvn compile exec:java "-Dexec.mainClass=com.mycompany.app.App"
```
- or
```
mvn clean compile exec:java "-Dexec.mainClass=com.mycompany.app.App"
```
test
```
mvn test
```
### Package
```
mvn clean package
```
### ISBN Lookups to use
__Physical__
Harry Potter and the Sorcerer's Stone by J. K. Rowling
`9780545582889`

__Ebook__
Project Hail Mary by Andy Weir
`0593135210`

__AudioBook__
Outlander by Diana Gabaldon
`1440788510`
## Running the Kollekt GUI

Requirements: Java 17 and Apache Maven.

From the root directory of the repository, run:

```bash
cd my-app
mvn compile
java -cp target/classes com.mycompany.app.ui.StartWindow
```

You may get a Database Error when using java -cp so instead:
```
mvn exec:java "-Dexec.mainClass=com.mycompany.app.ui.StartWindow"
```

This launches the Kollekt graphical user interface.

Harry Potter ISBN for openLibrary GUI: 9780545582889

# java-oop-final-project
Team: Team 8

Members: Adachukwu Ikondu, Scarlett Gamboa, Joaquin Becerra, Luiz Cardenas

Tech Stack:
Java
H2: SQL relational database written entirely in Java
Swing: Java-based GUI framework

Project Idea: For our final project, we plan to create a library management GUI application where users can categorize and keep track of their literature collections in one place. We plan to work with the Java programming language and use the Swing GUI library.
Our application will store a user-entered catalog of titles, authors, and format types in an SQL-based H2 database via JDBC (Java Database Connectivity). The interface will feature user logins, allowing members to search through the pre-loaded selection and save items dynamically to their personalized physical, ebook, or audiobook shelves.
Collection information will be obtained from the users. Additional information like covers may be retrieved from online databases/sources like openlibary.org.

Sketch: 
<img width="1080" height="760" alt="image" src="https://github.com/user-attachments/assets/0af9775c-a5ae-4aaf-961e-f3c9dec9e017" />

---

## Library Management Project – Meeting Notes
### 1. Project Overview

Create a Java desktop application using Swing that allows users to:

- Register and log in.
- Browse a shared book catalog.
- Search for books by title, author, or genre.
- Add books to their personal collections.
- Organize books into physical, ebook, and audiobook categories.

Technologies:

- Java – Programming language
- Swing – GUI
- H2 – SQL database
- JDBC – Database connectivity
- GitHub – Collaboration/version control
- VS Code – Code editor
---

### 2. Division of Responsibilities

Each person handles both the front end (GUI) and back end (Java/database) of their feature.

Person 1 – Book Catalog

- Display available books.
- Add, edit, and delete books.
- Store book information in the database.

Person 2 – Search and Book Details

- Search bar and search results.
- Search by title, author, genre, etc.
- Display individual book information.
- Filters.

Person 3 - Filter & Add book features

- Filter option by genre, date, etc
- Add book from results page to personal shelves

Person 4 – Personal Shelves

- Display personal collections.
- remove books.
- Organize by physical, ebook, and audiobook.
- Retrieve collections based on logged-in user.
---

### 3. Database Structure

Books

- book_id (Primary Key)
- isbn
- title
- author
- genre
- description
- format

PhysicalBookDetails

- book_id (Primary Key and Foreign Key)
- page_count
- shelf_location
- availability

EBookDetails

- book_id (Primary Key and Foreign Key)
- file_format
- file_size
- download_url

AudioBookDetails
- book_id (Primary Key and Foreign Key)
- narrator
- duration
- audio_url

The Books table stores information shared by all book formats. The other tables store details specific to each format.

H2 will store the information locally on the device. There will be no user accounts or separate personal collections.
---

### 4. Shared Java Project Structure

Proposed packages:

- "model/" – User.java, Book.java, UserBook.java
- "database/" – DatabaseConnection.java, DatabaseInitializer.java
- "dao/" – UserDAO.java, BookDAO.java, ShelfDAO.java
- "service/" – AuthService.java, CatalogService.java, SearchService.java, ShelfService.java
- "gui/" – LoginFrame.java, MainFrame.java, CatalogPanel.java, SearchPanel.java, ShelfPanel.java

Everyone should use the same shared classes instead of creating separate versions.

---
### 5. OOP Concepts

Aim to demonstrate at least five concepts:

- Classes and Objects – User, Book, Shelf.
- Encapsulation – Private attributes, getters/setters.
- Inheritance – PhysicalBook, EBook, AudioBook extending Book.
- Polymorphism – Overridden methods.
- Abstraction – Abstract Book class or interfaces.
- Static – Shared methods or variables.

---
### Optional additions:

- Book covers through Open Library API.
- GUI styling improvements.
- Reading status or ratings.


### Questions to Discuss During Meeting

1. Are we all agreeing on Java Swing, H2, and JDBC?
2. Who is responsible for each feature?
3. Are we agreeing on the three initial database tables?
4. What shared Java classes will everyone use?
5. Who will coordinate the main GUI and integration?
6. Are we using separate GitHub branches?
7. What features are absolutely required?
8. When should everyone have their first working feature?
9. When should we meet again to integrate and test?

Main goal: Leave the meeting with assigned responsibilities, an agreed project structure, and a clear starting point for development.
