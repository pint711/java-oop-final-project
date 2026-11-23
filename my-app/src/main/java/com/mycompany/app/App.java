package com.mycompany.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import com.mycompany.app.model.*;

public class App {
    public static void main(String[] args) {
        System.out.println("testing out maven for this project");

        // Physical tuple test
        Physical test1 = new Physical(
            "159-481-726",
            "Test Book 1",
            "Arthur Author", "Fiction",
            "this is a test physical book, the first one in its series",
            500
        );
        Physical test2 = new Physical(
            "159-957-125",
            "Test Book 2",
            "Arthur Author", "Fiction",
            "the second test physical test book. some say it's the worst in the series.",
            550
        );
        Physical test3 = new Physical(
            "162-334-989",
            "Test Book 3",
            "Arthur Author", "Fiction",
            "the third installment, not good, this series is going nowhere",
            440
        );
        try {
            // save to database
            test1.saveToDatabase();
            test2.saveToDatabase();
            test3.saveToDatabase();
            System.out.println("########## Physical ##########");
            Physical.printTuples(); // print

            // delete from database
            test1.deleteTuple();
            test2.deleteTuple();
            test3.deleteTuple();
            System.out.println("########## Physical ##########");
            Physical.printTuples(); // print
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

        // Audiobook tuple test
        Audiobook testa1 = new Audiobook(
            "125-444-442",
            "My First Audiobook",
            "Arthur Author",
            "Non Fiction",
            "The first audiobok by critically hated author Arthur Author",
            2912
        );
        Audiobook testa2 = new Audiobook(
            "412-54-754345",
            "Where's Waldo",
            "Mister Waldo",
            "Adventure",
            "The goal is to find Waldo, works better in a picture book",
            30000
        );
        try {
            // save to database
            testa1.saveToDatabase();
            testa2.saveToDatabase();
            System.out.println("########## Audiobook ##########");
            Audiobook.printTuples(); // print

            // delete from database
            testa1.deleteTuple();
            testa2.deleteTuple();
            System.out.println("########## Audiobook ##########");
            Audiobook.printTuples(); // print
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
