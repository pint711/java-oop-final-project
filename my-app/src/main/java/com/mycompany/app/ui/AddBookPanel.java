
package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Audiobook;
import com.mycompany.app.model.UpdateOnline;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AddBookPanel extends JPanel {

    private final Runnable onBookAdded;

    // Currently selected book format
    private String selectedFormat = "Physical";

    // Format selection buttons
    private final JButton physicalButton = new JButton();
    private final JButton ebookButton = new JButton();
    private final JButton audiobookButton = new JButton();

    // Book attributes
    private final JTextField titleField = new JTextField();
    private final JTextField isbnField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField genreField = new JTextField();

    // Format-specific attribute
    private final JLabel formatLabel = new JLabel("Page count");
    private final JTextField formatField = new JTextField();

    private final JTextArea descriptionField = new JTextArea();

    // Constructor
    public AddBookPanel(Runnable onBookAdded) {

        this.onBookAdded = onBookAdded;

        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 35, 20, 35)
        );

        add(createHeader(), BorderLayout.NORTH);

        JPanel form = createForm();

        JScrollPane scrollPane = new JScrollPane(form);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.setBackground(Theme.BACKGROUND);

        scrollPane.getViewport().setBackground(
            Theme.BACKGROUND
        );

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        Theme.styleScrollPane(scrollPane);

        add(scrollPane, BorderLayout.CENTER);

        // Keep action buttons outside the scrollable form
        add(createActionPanel(), BorderLayout.SOUTH);
    }

    // --------------------------------------------------
    // Page header
    // --------------------------------------------------

    private JPanel createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Add Book");

        title.setFont(
            new Font("SansSerif", Font.BOLD, 30)
        );

        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Add a new book to your personal collection."
        );

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        subtitle.setForeground(Theme.MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        return header;
    }

    // --------------------------------------------------
    // Main form
    // --------------------------------------------------

    private JPanel createForm() {

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(Theme.CARD);

        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
            )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(4, 0, 4, 0);

        // Book format
        form.add(createLabel("Book format"), gbc);

        gbc.gridy++;

        form.add(createFormatSelector(), gbc);

        gbc.gridy++;

        // Divider
        JSeparator separator = new JSeparator();

        separator.setForeground(Theme.BORDER);

        gbc.insets = new Insets(10, 0, 10, 0);

        form.add(separator, gbc);

        gbc.gridy++;

        gbc.insets = new Insets(4, 0, 4, 0);

        // Full-width title field
        form.add(
            createFieldPanel("Title *", titleField),
            gbc
        );

        gbc.gridy++;

        // Begin two-column layout
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;

        // Author - left column
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 8);

        form.add(
            createFieldPanel("Author", authorField),
            gbc
        );

        // ISBN - right column
        gbc.gridx = 1;
        gbc.insets = new Insets(5, 8, 5, 0);

        form.add(
            createFieldPanel("ISBN *", isbnField),
            gbc
        );

        gbc.gridy++;

        // Genre - left column
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 8);

        form.add(
            createFieldPanel("Genre", genreField),
            gbc
        );

        // Format-specific field - right column
        gbc.gridx = 1;
        gbc.insets = new Insets(5, 8, 5, 0);

        styleLabel(formatLabel);
        styleTextField(formatField);

        JPanel formatPanel = new JPanel(
            new BorderLayout(0, 5)
        );

        formatPanel.setBackground(Theme.CARD);

        formatPanel.add(
            formatLabel,
            BorderLayout.NORTH
        );

        formatPanel.add(
            formatField,
            BorderLayout.CENTER
        );

        form.add(formatPanel, gbc);

        gbc.gridy++;

        // Return to full-width layout
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 4, 0);

        form.add(createLabel("Description"), gbc);

        gbc.gridy++;

        // Description text area
        descriptionField.setRows(3);

        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);

        descriptionField.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        descriptionField.setForeground(Theme.TEXT);
        descriptionField.setBackground(Theme.BACKGROUND);
        descriptionField.setCaretColor(Theme.TEXT);

        descriptionField.setBorder(
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        JScrollPane descriptionScroll =
            new JScrollPane(descriptionField);

        descriptionScroll.setBorder(
            BorderFactory.createLineBorder(Theme.BORDER)
        );

        descriptionScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        form.add(descriptionScroll, gbc);

        gbc.gridy++;

        // Required fields note
        JLabel requiredNote = new JLabel(
            "* Required fields"
        );

        requiredNote.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        requiredNote.setForeground(Theme.MUTED);

        form.add(requiredNote, gbc);

        gbc.gridy++;

        // Keep form content aligned at the top
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        form.add(Box.createVerticalGlue(), gbc);

        updateFormatField();

        return form;
    }

    // --------------------------------------------------
    // Book format selection
    // --------------------------------------------------

    private JPanel createFormatSelector() {

        JPanel panel = new JPanel(
            new GridLayout(1, 3, 10, 0)
        );

        panel.setBackground(Theme.CARD);

        configureFormatButton(
            physicalButton,
            "Physical",
            "Printed book"
        );

        configureFormatButton(
            ebookButton,
            "Ebook",
            "Digital book"
        );

        configureFormatButton(
            audiobookButton,
            "Audiobook",
            "Audio recording"
        );

        panel.add(physicalButton);
        panel.add(ebookButton);
        panel.add(audiobookButton);

        updateFormatButtons();

        return panel;
    }

    private void configureFormatButton(
        JButton button,
        String format,
        String subtitle
    ) {

        button.setText(
            "<html><center><b>"
            + format
            + "</b><br>"
            + "<span style='font-size:10px;'>"
            + subtitle
            + "</span></center></html>"
        );

        button.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        button.setForeground(Theme.TEXT);

        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.setPreferredSize(
            new Dimension(100, 65)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> {

            if (!selectedFormat.equals(format)) {

                selectedFormat = format;

                updateFormatButtons();
                updateFormatField();
            }
        });
    }

    private void updateFormatButtons() {

        styleFormatButton(
            physicalButton,
            "Physical",
            Theme.PHYSICAL
        );

        styleFormatButton(
            ebookButton,
            "Ebook",
            Theme.EBOOK
        );

        styleFormatButton(
            audiobookButton,
            "Audiobook",
            Theme.AUDIOBOOK
        );
    }

    private void styleFormatButton(
        JButton button,
        String format,
        Color selectedColor
    ) {

        boolean selected = selectedFormat.equals(format);

        button.setBackground(
            selected ? selectedColor : Theme.BACKGROUND
        );

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    selected ? Theme.TEXT : Theme.BORDER,
                    selected ? 2 : 1
                ),
                BorderFactory.createEmptyBorder(
                    selected ? 7 : 8,
                    selected ? 4 : 5,
                    selected ? 7 : 8,
                    selected ? 4 : 5
                )
            )
        );
    }

    private void updateFormatField() {

        switch (selectedFormat) {

            case "Physical":
                formatLabel.setText("Page count");
                break;

            case "Ebook":
                formatLabel.setText("Word count");
                break;

            case "Audiobook":
                formatLabel.setText("Duration (seconds)");
                break;
        }

        // Prevent values from carrying over between formats
        formatField.setText("");
    }

    // --------------------------------------------------
    // Input field styling
    // --------------------------------------------------

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        styleLabel(label);

        return label;
    }

    private void styleLabel(JLabel label) {

        label.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        label.setForeground(Theme.TEXT);
    }

    private void styleTextField(JTextField field) {

        field.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.BACKGROUND);
        field.setCaretColor(Theme.TEXT);

        field.setPreferredSize(
            new Dimension(100, 36)
        );

        field.setMinimumSize(
            new Dimension(50, 36)
        );

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            )
        );
    }

    private JPanel createFieldPanel(
        String labelText,
        JTextField field
    ) {

        JPanel panel = new JPanel(
            new BorderLayout(0, 5)
        );

        panel.setBackground(Theme.CARD);

        styleTextField(field);

        panel.add(
            createLabel(labelText),
            BorderLayout.NORTH
        );

        panel.add(
            field,
            BorderLayout.CENTER
        );

        return panel;
    }

    // --------------------------------------------------
    // Action buttons
    // --------------------------------------------------

    private JPanel createActionPanel() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        panel.setBackground(Theme.BACKGROUND);

        JButton clearButton = createButton("Clear",Theme.SIDEBAR);
        JButton lookupButton = createButton("Lookup ISBN", Theme.SIDEBAR);
        JButton saveButton = createButton("Add to Bookshelf",Theme.ACCENT);

        clearButton.addActionListener(e -> clearForm());
        lookupButton.addActionListener(e -> lookupByIsbn(lookupButton));
        saveButton.addActionListener(e -> saveBook());

        panel.add(clearButton);
        panel.add(lookupButton);
        panel.add(saveButton);

        return panel;
    }

    private JButton createButton(
        String text,
        Color background
    ) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        button.setForeground(Theme.TEXT);
        button.setBackground(background);

        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createEmptyBorder(
                12, 20, 12, 20
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // --------------------------------------------------
    // Input validation
    // --------------------------------------------------

    private int parseFormatValue() {

        String value = formatField.getText().trim();

        // Format-specific attributes are optional
        if (value.isEmpty()) {
            return 0;
        }

        int number;

        try {

            number = Integer.parseInt(value);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                formatLabel.getText()
                + " must be a valid whole number."
            );
        }

        if (number < 0) {

            throw new IllegalArgumentException(
                formatLabel.getText()
                + " cannot be negative."
            );
        }

        return number;
    }

    private void validateLength(
        String value,
        int maximum,
        String fieldName
    ) {

        if (value.length() > maximum) {

            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + maximum + " characters."
            );
        }
    }

    // --------------------------------------------------
    // Save book to H2 database
    // --------------------------------------------------

    private void saveBook() {

        String title = titleField.getText().trim();
        String isbn = isbnField.getText().trim();
        String author = authorField.getText().trim();
        String genre = genreField.getText().trim();

        String description =
            descriptionField.getText().trim();

        String format = selectedFormat;

        try {

            // Validate required attributes
            if (title.isEmpty()) {

                titleField.requestFocusInWindow();

                throw new IllegalArgumentException(
                    "Please enter a book title."
                );
            }

            if (isbn.isEmpty()) {

                isbnField.requestFocusInWindow();

                throw new IllegalArgumentException(
                    "Please enter an ISBN."
                );
            }

            // Validate against database column limits
            validateLength(title, 512, "Title");
            validateLength(isbn, 32, "ISBN");
            validateLength(author, 255, "Author");
            validateLength(genre, 128, "Genre");

            validateLength(
                description,
                4000,
                "Description"
            );

            int formatValue = parseFormatValue();

            Book book;

            // Create the appropriate Book subclass
            switch (format) {

                case "Physical":

                    book = new Physical(
                        isbn,
                        title,
                        author,
                        genre,
                        description,
                        formatValue
                    );

                    break;

                case "Ebook":

                    book = new Ebook(
                        isbn,
                        title,
                        author,
                        genre,
                        description,
                        formatValue
                    );

                    break;

                case "Audiobook":

                    book = new Audiobook(
                        isbn,
                        title,
                        author,
                        genre,
                        description,
                        formatValue
                    );

                    break;

                default:

                    throw new IllegalArgumentException(
                        "Invalid book format."
                    );
            }

            // Save using the existing model implementation
            book.saveToDatabase();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
            );

            return;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save the book.\n"
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // The book was successfully saved
        JOptionPane.showMessageDialog(
            this,
            "\"" + title
            + "\" was added to your bookshelf!",
            "Book Added",
            JOptionPane.INFORMATION_MESSAGE
        );

        clearForm();

        // Refresh the bookshelf and return to it
        if (onBookAdded != null) {
            onBookAdded.run();
        }
    }

    // --------------------------------------------------
    // Clear form
    // --------------------------------------------------

    private void clearForm() {

        titleField.setText("");
        isbnField.setText("");
        authorField.setText("");
        genreField.setText("");
        descriptionField.setText("");
        formatField.setText("");

        selectedFormat = "Physical";

        updateFormatButtons();
        updateFormatField();

        titleField.requestFocusInWindow();
    }

    // --------------------------------------------------
    // OpenLibrary information retrieval
    // --------------------------------------------------
    private void lookupByIsbn(JButton lookupButton) {
        String rawIsbn = isbnField.getText().trim();
        if (rawIsbn.isEmpty()) {
            isbnField.requestFocusInWindow();
            JOptionPane.showMessageDialog(
                this,
                "Please enter an ISBN first.",
                "Missing ISBN",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        lookupButton.setEnabled(false);

        new SwingWorker<Book, Void>() {
            @Override
            protected Book doInBackground() throws Exception {
                Book tempBook = switch (selectedFormat) {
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
                    if (fetched.getTitle() != null && !fetched.getTitle().isBlank()) {
                        titleField.setText(fetched.getTitle());
                    }
                    if (fetched.getAuthor() != null && !fetched.getAuthor().isBlank()) {
                        authorField.setText(fetched.getAuthor());
                    }
                    if (fetched.getGenre() != null && !fetched.getGenre().isBlank()) {
                        genreField.setText(fetched.getGenre());
                    }
                    if (fetched.getDescription() != null && !fetched.getDescription().isBlank()) {
                        descriptionField.setText(fetched.getDescription());
                    }
                    if (fetched instanceof Physical physical && physical.getPageCount() > 0) {
                        formatField.setText(Integer.toString(physical.getPageCount()));
                    } else if (fetched instanceof Ebook ebook && ebook.getWord_count() > 0) {
                        formatField.setText(Integer.toString(ebook.getWord_count()));
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                        AddBookPanel.this,
                        "Could not fetch book details:\n" + cause.getMessage(),
                        "Lookup Failed",
                        JOptionPane.WARNING_MESSAGE
                    );
                } finally {
                    lookupButton.setEnabled(true);
                }

                JOptionPane.showMessageDialog(
                    AddBookPanel.this,
                    "Make sure the ISBN# corresponds with the format of your book's type before adding to collection.",
                    "Verify Type",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }.execute();
    }
}
