package com.mycompany.app;

import com.mycompany.app.model.Audiobook;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Physical;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SavePrintDeleteTest {

    // Physical
    private final List<Physical> physicalFixtures = List.of(
        new Physical(
            "159-481-726",
            "Test Book 1",
            "Arthur Author",
            "Fiction",
            "this is a test physical book, the first one in its series",
            500
        ),
        new Physical(
            "159-957-125",
            "Test Book 2",
            "Arthur Author",
            "Fiction",
            "the second test physical test book. some say it's the worst in the series.",
            550
        ),
        new Physical(
            "162-334-989",
            "Test Book 3",
            "Arthur Author",
            "Fiction",
            "the third installment, not good, this series is going nowhere",
            440
        )
    );

    // Audiobook
    private final List<Audiobook> audiobookFixtures = List.of(
        new Audiobook(
            "125-444-442",
            "My First Audiobook",
            "Arthur Author",
            "Non Fiction",
            "The first audiobok by critically hated author Arthur Author",
            2912
        ),
        new Audiobook(
            "412-54-754345",
            "Where's Waldo",
            "Mister Waldo",
            "Adventure",
            "The goal is to find Waldo, works better in a picture book",
            30000
        )
    );

    // Ebook
    private final List<Ebook> ebookFixtures = List.of(
        new Ebook(
            "45-4444-56",
            "Boring Book",
            "Dylan Daniel",
            "Non Fiction",
            "\"Very boring\" - Every person that has read this book",
            110453
        ),
        new Ebook(
            "345-35231-100",
            "Funny Book",
            "Lila Wheelchair",
            "Comedy Fiction",
            "The main character gets into some CRAAAZY shenanigans",
            33742
        )
    );

    ////////// Happy Paths //////////
    @AfterEach
    void cleanupTestData() {
        for (Physical p : physicalFixtures) {
            try {
                p.deleteTuple();
            } catch (SQLException ignored) {
            }
        }
        for (Audiobook a : audiobookFixtures) {
            try {
                a.deleteTuple();
            } catch (SQLException ignored) {
            }
        }
        for (Ebook e : ebookFixtures) {
            try {
                e.deleteTuple();
            } catch (SQLException ignored) {
            }
        }
    }

    @Test // test that Physical tuples can be saved, printed, and deleted
    void physicalSavePrintAndDelete() {
        assertDoesNotThrow(() -> {
            for (Physical p : physicalFixtures) {
                p.saveToDatabase();
            }
            System.out.println("########## Physical ##########");
            for (Physical p : physicalFixtures) {
                p.printTuple();
            }
            for (Physical p : physicalFixtures) {
                p.deleteTuple();
            }
            System.out.println("########## Physical ##########");
            Physical.printAllTuples(); // should be "Table 'physical' is empty."
        });
    }

    @Test // test that Audiobook tuples can be saved, printed, and deleted
    void audiobookSavePrintAndDelete() {
        assertDoesNotThrow(() -> {
            for (Audiobook a : audiobookFixtures) {
                a.saveToDatabase();
            }
            System.out.println("########## Audiobook ##########");
            for (Audiobook a : audiobookFixtures) {
                a.printTuple();
            }
            for (Audiobook a : audiobookFixtures) {
                a.deleteTuple();
            }
            System.out.println("########## Audiobook ##########");
            Audiobook.printAllTuples(); // should be "Table 'audiobook' is empty."
        });
    }

    @Test // test that Ebook tuples can be saved, printed, and deleted
    void ebookSavePrintAndDelete() {
        assertDoesNotThrow(() -> {
            for (Ebook e : ebookFixtures) {
                e.saveToDatabase();
            }
            System.out.println("########## Ebook ##########");
            for (Ebook e : ebookFixtures) {
                e.printTuple();
            }
            for (Ebook e : ebookFixtures) {
                e.deleteTuple();
            }
            System.out.println("########## Ebook ##########");
            Ebook.printAllTuples(); // should be "Table 'ebook' is empty."
        });
    }
}