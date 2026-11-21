package com.mycompany.app;

import java.sql.SQLException;

import com.mycompany.app.model.*;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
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