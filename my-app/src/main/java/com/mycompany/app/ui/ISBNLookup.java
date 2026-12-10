package com.mycompany.app.ui;

import com.mycompany.app.model.Audiobook;
import com.mycompany.app.model.Book;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.UpdateOnline;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ISBNLookup {

    private ISBNLookup() {
    }

    public static void lookup(
        Component parent,
        JTextField isbnField,
        Supplier<String> formatSupplier,
        JButton lookupButton,
        Consumer<Book> onBookFetched
    ) {
        Objects.requireNonNull(parent, "parent cannot be null");
        Objects.requireNonNull(isbnField, "isbnField cannot be null");
        Objects.requireNonNull(formatSupplier, "formatSupplier cannot be null");
        Objects.requireNonNull(lookupButton, "lookupButton cannot be null");
        Objects.requireNonNull(onBookFetched, "onBookFetched cannot be null");

        String rawIsbn = isbnField.getText().trim();
        if (rawIsbn.isEmpty()) {
            isbnField.requestFocusInWindow();
            JOptionPane.showMessageDialog(
                parent,
                "Please enter an ISBN first.",
                "Missing ISBN",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String formatSnapshot = formatSupplier.get();
        lookupButton.setEnabled(false);

        new SwingWorker<Book, Void>() {
            @Override
            protected Book doInBackground() throws Exception {
                Book tempBook = switch (formatSnapshot) {
                    case "Ebook" -> new Ebook(rawIsbn, "", "", "", "", 0);
                    case "Audiobook" -> new Audiobook(rawIsbn, "", "", "", "", 0);
                    default -> new Physical(rawIsbn, "", "", "", "", 0);
                };
                UpdateOnline.create(tempBook);
                return tempBook;
            }

            @Override
            protected void done() {
                try {
                    Book fetched = get();
                    onBookFetched.accept(fetched);
                    JOptionPane.showMessageDialog(
                        parent,
                        "Make sure the ISBN corresponds with the selected book format before submitting changes.",
                        "Verify Type",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                        parent,
                        "Could not fetch book details:\n" + cause.getMessage(),
                        "Lookup Failed",
                        JOptionPane.WARNING_MESSAGE
                    );
                } finally {
                    lookupButton.setEnabled(true);
                }
            }
        }.execute();
    }
}