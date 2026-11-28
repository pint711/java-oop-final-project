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

## Running the Kollekt GUI

Requirements: Java 17 and Apache Maven.

From the root directory of the repository, run:

```bash
cd my-app
mvn compile
java -cp target/classes com.mycompany.app.ui.StartWindow
```

This launches the Kollekt graphical user interface.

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






Library Management Project – Meeting Notes

1. Project Overview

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

2. Division of Responsibilities

Each person handles both the front end (GUI) and back end (Java/database) of their feature.

Person 1 – User Accounts

- Login and registration.
- User authentication.
- Store/retrieve user accounts.
- Logout and current-user tracking.

Person 2 – Book Catalog

- Display available books.
- Add, edit, and delete books.
- Store book information in the database.

Person 3 – Search and Book Details

- Search bar and search results.
- Search by title, author, genre, etc.
- Display individual book information.
- Filters.

Person 4 – Personal Shelves

- Display personal collections.
- Add/remove books.
- Organize by physical, ebook, and audiobook.
- Retrieve collections based on logged-in user.

3. Database Structure

Proposed initial tables:

Users

- user_id (Primary Key)
- username
- password_hash

Books

- book_id (Primary Key)
- title
- author
- genre
- description

UserBooks

- user_book_id (Primary Key)
- user_id (Foreign Key)
- book_id (Foreign Key)
- format
- date_added

The book catalog is shared, but each user has their own personal collection.

4. Shared Java Project Structure

Proposed packages:

- "model/" – User.java, Book.java, UserBook.java
- "database/" – DatabaseConnection.java, DatabaseInitializer.java
- "dao/" – UserDAO.java, BookDAO.java, ShelfDAO.java
- "service/" – AuthService.java, CatalogService.java, SearchService.java, ShelfService.java
- "gui/" – LoginFrame.java, MainFrame.java, CatalogPanel.java, SearchPanel.java, ShelfPanel.java

Everyone should use the same shared classes instead of creating separate versions.

5. OOP Concepts

Aim to demonstrate at least five concepts:

- Classes and Objects – User, Book, Shelf.
- Encapsulation – Private attributes, getters/setters.
- Inheritance – PhysicalBook, EBook, AudioBook extending Book.
- Polymorphism – Overridden methods.
- Abstraction – Abstract Book class or interfaces.
- Static – Shared methods or variables.

6. GitHub Collaboration

- Create one shared repository.
- Each person works on their own branch.
- Commit and push individual work.
- Use pull requests to merge into main.
- Test after merging features.

Possible branches:

- feature/login
- feature/catalog
- feature/search
- feature/shelves

7. Project Priorities

Must-have features:

- User registration and login.
- Shared book catalog.
- Search functionality.
- Personal shelves.
- Physical, ebook, and audiobook categories.
- Logout.
- H2 database persistence.

Optional additions:

- Book covers through Open Library API.
- Genre filters.
- Book descriptions.
- GUI styling improvements.
- Reading status or ratings.

8. Questions to Discuss During Meeting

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
