
package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Audiobook;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class EditBookPanel extends JPanel {

    private final Runnable onBookUpdated;
    private final Runnable onCancel;

    private Book originalBook;

    // Book attributes
    private final JTextField titleField = new JTextField();
    private final JTextField isbnField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField genreField = new JTextField();

    // Format-specific attribute
    private final JLabel formatLabel = new JLabel();
    private final JTextField formatField = new JTextField();

    private final JLabel formatDisplay = new JLabel();

    private final JTextArea descriptionField = new JTextArea();

    // Constructor
    public EditBookPanel(
        Runnable onBookUpdated,
        Runnable onCancel
    ) {

        this.onBookUpdated = onBookUpdated;
        this.onCancel = onCancel;

        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 35, 20, 35)
        );

        add(createHeader(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(
            createForm()
        );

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

        add(createActionPanel(), BorderLayout.SOUTH);
    }

   //page header

    private JPanel createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Edit Book");

        title.setFont(
            new Font("SansSerif", Font.BOLD, 30)
        );

        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Update your book's information."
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


    // Main form
   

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

        formatDisplay.setOpaque(true);

        formatDisplay.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        formatDisplay.setForeground(Theme.TEXT);
        formatDisplay.setBackground(Theme.PHYSICAL);

        formatDisplay.setBorder(
            BorderFactory.createEmptyBorder(15, 12, 15, 12)
        );

        form.add(formatDisplay, gbc);

        gbc.gridy++;

        JLabel formatNote = new JLabel(
            "Book format cannot be changed when editing."
        );

        formatNote.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        formatNote.setForeground(Theme.MUTED);

        form.add(formatNote, gbc);

        gbc.gridy++;

        // Divider
        JSeparator separator = new JSeparator();

        separator.setForeground(Theme.BORDER);

        gbc.insets = new Insets(10, 0, 10, 0);

        form.add(separator, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 4, 0);

        // Title
        form.add(
            createFieldPanel("Title *", titleField),
            gbc
        );

        gbc.gridy++;

        // Two-column layout
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;

        // Author
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 8);

        form.add(
            createFieldPanel("Author", authorField),
            gbc
        );

        // ISBN
        gbc.gridx = 1;
        gbc.insets = new Insets(5, 8, 5, 0);

        form.add(
            createFieldPanel("ISBN *", isbnField),
            gbc
        );

        gbc.gridy++;

        // Genre
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 8);

        form.add(
            createFieldPanel("Genre", genreField),
            gbc
        );

        // Format-specific attribute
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

        // Description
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

        JLabel requiredNote = new JLabel(
            "* Required fields"
        );

        requiredNote.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        requiredNote.setForeground(Theme.MUTED);

        form.add(requiredNote, gbc);

        gbc.gridy++;

        // Keep content aligned at the top
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        form.add(Box.createVerticalGlue(), gbc);

        return form;
    }


    // Load the selected book


    public void loadBook(Book book) {

        originalBook = book;

        titleField.setText(book.getTitle());
        isbnField.setText(book.getIsbn());
        authorField.setText(book.getAuthor());
        genreField.setText(book.getGenre());

        descriptionField.setText(
            book.getDescription()
        );

        formatDisplay.setText(book.getFormat());

        if (book instanceof Physical physical) {

            formatDisplay.setBackground(Theme.PHYSICAL);

            formatLabel.setText("Page count");

            formatField.setText(
                String.valueOf(physical.getPageCount())
            );

        } else if (book instanceof Ebook ebook) {

            formatDisplay.setBackground(Theme.EBOOK);

            formatLabel.setText("Word count");

            formatField.setText(
                String.valueOf(ebook.getWord_count())
            );

        } else if (book instanceof Audiobook audiobook) {

            formatDisplay.setBackground(Theme.AUDIOBOOK);

            formatLabel.setText("Duration (seconds)");

            formatField.setText(
                String.valueOf(audiobook.getLength())
            );
        }

        descriptionField.setCaretPosition(0);
        titleField.setCaretPosition(0);
    }

    // *************8
    // Input field styling
   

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

        panel.add(field, BorderLayout.CENTER);

        return panel;
    }
    //***********************
    // Action buttons
    

    private JPanel createActionPanel() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        panel.setBackground(Theme.BACKGROUND);

        JButton cancelButton = createButton("Cancel",Theme.SIDEBAR);
        JButton lookupButton = createButton("Lookup ISBN", Theme.SIDEBAR);
        JButton saveButton = createButton("Save Changes", Theme.ACCENT);

        cancelButton.addActionListener(e -> cancelEdit());

        lookupButton.addActionListener(e -> ISBNLookup.lookup(
            this,
            isbnField,
            () -> originalBook != null ? originalBook.getFormat() : "Physical",
            lookupButton,
            fetched -> {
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
            })
        );

        saveButton.addActionListener(e -> saveChanges());

        panel.add(cancelButton);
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

    // ******************
    // Input validation
   

    private int parseFormatValue() {

        String value = formatField.getText().trim();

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

    // ******************
    // Update the existing book


    private void saveChanges() {

        if (originalBook == null) {
            return;
        }

        String title = titleField.getText().trim();
        String isbn = isbnField.getText().trim();
        String author = authorField.getText().trim();
        String genre = genreField.getText().trim();

        String description =
            descriptionField.getText().trim();

        try {

            // Required attributes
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

            // Database column limits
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

            Book updatedBook;

            // Preserve the original book format
            switch (originalBook.getFormat()) {

                case "Physical":

                    updatedBook = new Physical(
                        isbn,
                        title,
                        author,
                        genre,
                        description,
                        formatValue
                    );

                    break;

                case "Ebook":

                    updatedBook = new Ebook(
                        isbn,
                        title,
                        author,
                        genre,
                        description,
                        formatValue
                    );

                    break;

                case "Audiobook":

                    updatedBook = new Audiobook(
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

            // Preserve the original database identity
            updatedBook.setBookId(
                originalBook.getBookId()
            );

            // Update the existing database record
            updatedBook.updateTuple();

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
                "Unable to update the book.\n"
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Update successful
        JOptionPane.showMessageDialog(
            this,
            "\"" + title
            + "\" was successfully updated!",
            "Book Updated",
            JOptionPane.INFORMATION_MESSAGE
        );

        originalBook = null;

        if (onBookUpdated != null) {

            onBookUpdated.run();
        }
    }

    // Cancel editing

    private void cancelEdit() {

        originalBook = null;

        if (onCancel != null) {

            onCancel.run();
        }
    }
}
