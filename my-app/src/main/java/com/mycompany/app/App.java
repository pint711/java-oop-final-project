package com.mycompany.app;

import java.io.IOException;
import java.sql.SQLException;

import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.UpdateOnline;

public class App {
    public static void main(String[] args) {
        System.out.println("Kollekt - Online Book Lookup & Database Test");

        // the isbn's were copied from openlibrary.org
        // Harry Potter and the Sorcerer's Stone by J. K. Rowling
        Physical physical = new Physical(
                "9780545582889",
                "",
                "",
                "",
                "",
                0
        );

        // Project Hail Mary by Andy Weir
        Ebook ebook = new Ebook(
                "0593135210",
                "",
                "",
                "",
                "",
                0
        );


        try {
            physical.saveToDatabase();
            ebook.saveToDatabase();

            System.out.println("\n--- ORIGINAL PHYSICAL BOOK ---");
            physical.printTuple();

            System.out.println("\n--- ORIGINAL EBOOK ---");
            ebook.printTuple();

            try {
                UpdateOnline.update(physical);
                physical.updateTuple();
                System.out.println("\n--- UPDATED PHYSICAL BOOK ---");
                physical.printTuple();
            } catch (IOException e) {
                System.err.println("Could not update physical book: " + e.getMessage());
            }

            try {
                UpdateOnline.update(ebook);
                ebook.updateTuple();
                System.out.println("\n--- UPDATED EBOOK ---");
                ebook.printTuple();
            } catch (IOException e) {
                System.err.println("Could not update ebook: " + e.getMessage());
            }
        } catch (SQLException | InterruptedException e) {
            e.printStackTrace();
        } finally {
            try {
                ebook.deleteTuple();
                physical.deleteTuple();
            } catch (SQLException e) {
                System.err.println("Cleanup failed: " + e.getMessage());
            }
        }
    }
}