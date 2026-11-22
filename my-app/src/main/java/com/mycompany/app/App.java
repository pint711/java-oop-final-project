package com.mycompany.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import com.mycompany.app.model.Book;

public class App {
    public static void main(String[] args) {

        Book a = new Book();
        a.databaseCreate();

        System.out.println("testing out maven for this project");

        Physical test1 = new Physical(
            "159-481-726",
            "Test Book 1",
            "Arthur Author", "Fiction",
            "this is a test physical book, the first one in its series",
            500
        );
        try {
            test1.saveToDatabase();
            Physical.printTuples();
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
