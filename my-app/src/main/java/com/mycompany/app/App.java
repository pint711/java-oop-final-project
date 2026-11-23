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

        Physical test1 = new Physical(
            "159-481-726",
            "Test Book 1",
            "Arthur Author", "Fiction",
            "this is a test physical book, the first one in its series",
            500
        );
        Physical test2 = new Physical (
            "159-957-125",
            "Test Book 2",
            "Arthur Author", "Fiction",
            "the second test physical test book. some say it's the worst in the series.",
            550
        );
        Physical test3 = new Physical (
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
    }
}
