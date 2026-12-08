package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import com.mycompany.app.repositories.SearchCatalog;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;
import java.util.function.Consumer;

public class BookshelfPanel extends JPanel {

    private final Consumer<Book> onEdit;

    private final JPanel booksPanel = new JPanel();

    // Existing repository created by our teammates
    private final SearchCatalog catalog = new SearchCatalog();

    // All books retrieved from the database
    private List<Book> allBooks = new ArrayList<>();

    // Collection counters
    private final JLabel physicalCount = new JLabel("0");
    private final JLabel ebookCount = new JLabel("0");
    private final JLabel audiobookCount = new JLabel("0");

    private final String[] formats = {
        "All Books", "Physical", "E-Books", "Audio"
    };

    private final JButton[] filterButtons =
        new JButton[formats.length];

    private int selectedFilter = 0;

    public BookshelfPanel() {
        this(null);
    }

    public BookshelfPanel(Consumer<Book> onEdit) {
        this.onEdit = onEdit;

        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // Header
        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("My Bookshelf");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Your personal literature collection"
        );

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        subtitle.setForeground(Theme.TEXT);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(15));

        // Collection statistics
        JPanel statistics = createStatisticsPanel();
        statistics.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(statistics);
        header.add(Box.createVerticalStrut(20));

        // Format filters
        JPanel filters = createFilterPanel();
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(filters);

        add(header, BorderLayout.NORTH);

        // Scrollable book collection
        booksPanel.setLayout(
            new BoxLayout(booksPanel, BoxLayout.Y_AXIS)
        );

        booksPanel.setBackground(Theme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(booksPanel);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        Theme.styleScrollPane(scrollPane);
        add(scrollPane, BorderLayout.CENTER);

        // Load actual books from H2
        refreshBooks();
    }

    // Retrieve all books from the local database
    public void refreshBooks() {

        try {

            allBooks = catalog.searchBooks(
                SearchCatalog.SearchField.TITLE,
                "",
                null,
                null
            );

            updateStatistics();
            selectFilter(selectedFilter);

        } catch (SQLException e) {

            e.printStackTrace();

            booksPanel.removeAll();

            JLabel error = new JLabel(
                "Unable to load your book collection."
            );

            error.setForeground(Theme.TEXT);
            error.setAlignmentX(Component.CENTER_ALIGNMENT);

            booksPanel.add(error);
            booksPanel.revalidate();
            booksPanel.repaint();

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Confirm and delete the selected book from H2
    private void deleteBook(Book book) {

        Object[] options = {"Delete", "Cancel"};

        int choice = JOptionPane.showOptionDialog(
            this,
            "Are you sure you want to delete \"" + book.getTitle()
                + "\" from your bookshelf?\nThis action cannot be undone.",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[1]
        );

        if (choice != 0) {
            return;
        }

        try {
            book.deleteTuple();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to delete the book.\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        refreshBooks();

        JOptionPane.showMessageDialog(
            this,
            "\"" + book.getTitle() + "\" was deleted from your bookshelf.",
            "Book Deleted",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Count each book format
    private void updateStatistics() {

        int physical = 0;
        int ebooks = 0;
        int audiobooks = 0;

        for (Book book : allBooks) {

            switch (book.getFormat()) {

                case "Physical":
                    physical++;
                    break;

                case "Ebook":
                    ebooks++;
                    break;

                case "Audiobook":
                    audiobooks++;
                    break;
            }
        }

        physicalCount.setText(String.valueOf(physical));
        ebookCount.setText(String.valueOf(ebooks));
        audiobookCount.setText(String.valueOf(audiobooks));
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
            new GridLayout(1, 3, 15, 0)
        );

        panel.setBackground(Theme.BACKGROUND);

        panel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 100)
        );

        panel.add(createStatisticCard(
            "Physical Books", physicalCount
        ));

        panel.add(createStatisticCard(
            "Ebooks", ebookCount
        ));

        panel.add(createStatisticCard(
            "Audiobooks", audiobookCount
        ));

        return panel;
    }

    private JPanel createStatisticCard(
        String name, JLabel number
    ) {

        JPanel card = new JPanel();

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Theme.CARD);

        card.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        number.setFont(
            new Font("SansSerif", Font.BOLD, 26)
        );

        number.setForeground(Theme.TEXT);
        number.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(name);

        label.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(number);
        card.add(Box.createVerticalStrut(5));
        card.add(label);

        return card;
    }

    private JPanel createFilterPanel() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        panel.setBackground(Theme.BACKGROUND);

        for (int i = 0; i < formats.length; i++) {

            final int index = i;

            JButton button = new JButton(formats[i]);

            button.setFont(
                new Font("SansSerif", Font.BOLD, 13)
            );

            button.setForeground(Theme.TEXT);
            button.setBackground(Theme.SIDEBAR);

            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setOpaque(true);

            button.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
            );

            button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            button.addActionListener(
                e -> selectFilter(index)
            );

            filterButtons[i] = button;

            panel.add(button);
        }

        return panel;
    }

    private void selectFilter(int index) {

        selectedFilter = index;

        // Reset button colors
        for (JButton button : filterButtons) {
            button.setBackground(Theme.SIDEBAR);
        }

        // Highlight selected filter
        filterButtons[index].setBackground(Theme.SELECTED);

        // Display the matching books
        displayBooks();
    }

    // Determine whether a book matches the selected filter
    private boolean matchesFilter(Book book) {

        return switch (selectedFilter) {

            case 0 -> true;

            case 1 -> book.getFormat().equals("Physical");

            case 2 -> book.getFormat().equals("Ebook");

            case 3 -> book.getFormat().equals("Audiobook");

            default -> false;
        };
    }

    // Generate a BookCard for each matching book
    private void displayBooks() {

        booksPanel.removeAll();

        int displayedBooks = 0;

        for (Book book : allBooks) {

            if (matchesFilter(book)) {

                BookCard card = new BookCard(book, onEdit, this::deleteBook);

                booksPanel.add(card);
                booksPanel.add(Box.createVerticalStrut(12));

                displayedBooks++;
            }
        }

        if (displayedBooks == 0) {

            showEmptyCollection(formats[selectedFilter]);

        } else {

            booksPanel.add(Box.createVerticalGlue());
        }

        booksPanel.revalidate();
        booksPanel.repaint();
    }

    private void showEmptyCollection(String format) {

        JPanel emptyPanel = new JPanel();

        emptyPanel.setLayout(
            new BoxLayout(emptyPanel, BoxLayout.Y_AXIS)
        );

        emptyPanel.setBackground(Theme.CARD);

        emptyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emptyPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        String message;

        if (format.equals("All Books")) {

            message = "Your bookshelf is empty";

        } else {

            message = "No " + format.toLowerCase()
                + " in your collection";
        }

        JLabel heading = new JLabel(message);

        heading.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "Books you add to your collection will appear here."
        );

        description.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        description.setForeground(Theme.TEXT);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyPanel.add(Box.createVerticalStrut(70));
        emptyPanel.add(heading);
        emptyPanel.add(Box.createVerticalStrut(10));
        emptyPanel.add(description);
        emptyPanel.add(Box.createVerticalGlue());

        booksPanel.add(emptyPanel);
    }
}
