package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Audiobook;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

public class BookCard extends JPanel {

    private static final Color CARD = Theme.CARD;
    private static final Color TEXT = Theme.TEXT;
    private static final Color MUTED = Theme.MUTED;

    private static final Color PEACH = Theme.PHYSICAL;
    private static final Color LAVENDER = Theme.EBOOK;
    private static final Color ORANGE = Theme.AUDIOBOOK;

    public BookCard(Book book) {
        this(book, null);
    }

    public BookCard(Book book, Consumer<Book> onEdit) {
        this(book, onEdit, null);
    }

    public BookCard(Book book, Consumer<Book> onEdit,
                    Consumer<Book> onDelete) {

        setLayout(new BorderLayout(18, 0));
        setOpaque(false);

        setBorder(new EmptyBorder(15, 15, 15, 15));

        setPreferredSize(new Dimension(600, 155));
        setMinimumSize(new Dimension(300, 155));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        setAlignmentX(Component.LEFT_ALIGNMENT);

        Color formatColor = getFormatColor(book);

        // Book cover placeholder
        JPanel cover = new JPanel(new GridBagLayout());

        cover.setBackground(formatColor);
        cover.setPreferredSize(new Dimension(85, 120));

        JLabel icon = new JLabel(new FormatIcon(book));

        cover.add(icon);

        add(cover, BorderLayout.WEST);

        // Book information
        JPanel information = new JPanel();

        information.setOpaque(false);
        information.setLayout(
            new BoxLayout(information, BoxLayout.Y_AXIS)
        );

        // Title and format label
        JPanel titleRow = new JPanel(new BorderLayout(10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = createLabel(
            displayValue(book.getTitle()), 20, Font.BOLD
        );

        title.setToolTipText(book.getTitle());

        JLabel format = createLabel(
            book.getFormat(), 12, Font.BOLD
        );

        format.setOpaque(true);
        format.setBackground(formatColor);
        format.setBorder(new EmptyBorder(5, 10, 5, 10));

        titleRow.add(title, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(format);
        if (onEdit != null) {
            JButton editButton = new JButton("Edit");
            editButton.setFont(new Font("SansSerif", Font.BOLD, 12));
            editButton.setForeground(TEXT);
            editButton.setBackground(Theme.SIDEBAR);
            editButton.setFocusPainted(false);
            editButton.setContentAreaFilled(false);
            editButton.setOpaque(true);
            editButton.setBorder(new EmptyBorder(5, 10, 5, 10));
            editButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            editButton.addActionListener(e -> onEdit.accept(book));
            actions.add(editButton);
        }
        if (onDelete != null) {
            JButton deleteButton = new JButton("Delete");
            deleteButton.setFont(new Font("SansSerif", Font.BOLD, 12));
            deleteButton.setForeground(new Color(152, 63, 54));
            deleteButton.setBackground(new Color(241, 212, 208));
            deleteButton.setFocusPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setOpaque(true);
            deleteButton.setBorder(new EmptyBorder(5, 10, 5, 10));
            deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            deleteButton.addActionListener(e -> onDelete.accept(book));
            actions.add(deleteButton);
        }
        titleRow.add(actions, BorderLayout.EAST);

        information.add(titleRow);
        information.add(Box.createVerticalStrut(4));

        // Author
        JLabel author = createLabel(
            "by " + displayValue(book.getAuthor()),
            14,
            Font.PLAIN
        );

        author.setForeground(MUTED);
        information.add(author);

        information.add(Box.createVerticalStrut(7));

        // Genre and format-specific details
        information.add(createLabel(
            displayValue(book.getGenre())
                + "  |  " + getBookDetails(book),
            13,
            Font.PLAIN
        ));

        information.add(Box.createVerticalStrut(3));

        // ISBN
        information.add(createLabel(
            "ISBN: " + displayValue(book.getIsbn()),
            12,
            Font.PLAIN
        ));

        information.add(Box.createVerticalStrut(7));

        // Description
        String description = displayValue(
            book.getDescription()
        );

        JLabel descriptionLabel = createLabel(
            description, 12, Font.PLAIN
        );

        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setToolTipText(description);

        information.add(descriptionLabel);

        add(information, BorderLayout.CENTER);
    }

    // Retrieve information unique to each book type
    private String getBookDetails(Book book) {

        if (book instanceof Physical physical) {

            return String.format(
                "%,d pages", physical.getPageCount()
            );

        } else if (book instanceof Ebook ebook) {

            return String.format(
                "%,d words", ebook.getWord_count()
            );

        } else if (book instanceof Audiobook audiobook) {

            int seconds = audiobook.getLength();

            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;

            if (seconds < 60) {
                return seconds + " sec";
            }

            return hours + " hr " + minutes + " min";
        }

        return "Unknown format";
    }

    // Assign a color to each book format
    private Color getFormatColor(Book book) {

        if (book instanceof Physical) {
            return PEACH;
        }

        if (book instanceof Ebook) {
            return LAVENDER;
        }

        if (book instanceof Audiobook) {
            return ORANGE;
        }

        return PEACH;
    }

    // Handle missing book information
    private String displayValue(String value) {

        if (value == null || value.isBlank()) {
            return "Not specified";
        }

        return value;
    }

    // Reusable label styling
    private JLabel createLabel(
        String text, int size, int style
    ) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    // Draw rounded card background
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(CARD);

        g2.fillRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1,
            16, 16
        );

        g2.setColor(Theme.BORDER);

        g2.drawRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1,
            16, 16
        );

        g2.dispose();
    }

    // Draw icons without external image files
    private static class FormatIcon implements Icon {

        private final Book book;

        public FormatIcon(Book book) {
            this.book = book;
        }

        @Override
        public int getIconWidth() {
            return 40;
        }

        @Override
        public int getIconHeight() {
            return 40;
        }

        @Override
        public void paintIcon(
            Component c, Graphics g, int x, int y
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.translate(x, y);

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(TEXT);
            g2.setStroke(new BasicStroke(
                2.2f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));

            if (book instanceof Physical) {

                // Open book
                g2.drawRoundRect(3, 7, 17, 27, 4, 4);
                g2.drawRoundRect(20, 7, 17, 27, 4, 4);

                g2.drawLine(20, 7, 20, 34);

                g2.drawLine(7, 14, 15, 14);
                g2.drawLine(7, 20, 15, 20);

                g2.drawLine(25, 14, 33, 14);
                g2.drawLine(25, 20, 33, 20);

            } else if (book instanceof Ebook) {

                // Electronic reader
                g2.drawRoundRect(8, 3, 24, 34, 5, 5);

                g2.drawLine(13, 11, 27, 11);
                g2.drawLine(13, 17, 27, 17);
                g2.drawLine(13, 23, 27, 23);

                g2.fillOval(18, 30, 4, 4);

            } else if (book instanceof Audiobook) {

                // Headphones
                g2.drawArc(5, 4, 30, 30, 0, 180);

                g2.drawLine(5, 19, 5, 28);
                g2.drawLine(35, 19, 35, 28);

                g2.fillRoundRect(4, 20, 9, 15, 5, 5);
                g2.fillRoundRect(27, 20, 9, 15, 5, 5);
            }

            g2.dispose();
        }
    }
}
