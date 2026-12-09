package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import com.mycompany.app.repositories.SearchCatalog;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SearchCatalogPanel extends JPanel {
    private final SearchCatalog catalog = new SearchCatalog();
    private final JComboBox<String> field = new JComboBox<>(new String[]{"Title", "Author", "ISBN"});
    private final JTextField query = new JTextField();
    private final JTextField genre = new JTextField();
    private final JComboBox<String> format = new JComboBox<>(new String[]{"All formats", "Physical", "Ebook", "Audiobook"});
    private final JLabel count = label("", 13, Font.PLAIN);
    private final ResultsPanel results = new ResultsPanel();
    private SearchCatalog.SearchField activeField = SearchCatalog.SearchField.TITLE;
    private String activeQuery = "", activeGenre = "", activeFormat = null;

    public SearchCatalogPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(30, 35, 20, 35));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(label("Search Catalog", 30, Font.BOLD));
        header.add(Box.createVerticalStrut(5));
        header.add(label("Find books in your personal collection.", 14, Font.PLAIN));
        header.add(Box.createVerticalStrut(12));
        header.add(createSearchForm());
        header.add(Box.createVerticalStrut(10));
        count.setForeground(Theme.MUTED);
        header.add(count);
        add(header, BorderLayout.NORTH);

        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setBackground(Theme.BACKGROUND);
        JScrollPane scroll = new JScrollPane(results);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        query.addActionListener(e -> search());
        genre.addActionListener(e -> search());
    }

    private JPanel createSearchForm() {
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setBackground(Theme.CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        styleField(query);
        styleField(genre);
        field.setForeground(Theme.TEXT);
        format.setForeground(Theme.TEXT);
        searchRow.add(field, BorderLayout.WEST);
        searchRow.add(query, BorderLayout.CENTER);
        form.add(searchRow, BorderLayout.NORTH);

        JPanel filters = new JPanel(new GridLayout(1, 2, 10, 0));
        filters.setOpaque(false);
        filters.add(labeledField("Genre (optional, exact match)", genre));
        filters.add(labeledField("Format", format));
        form.add(filters, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton clear = button("Clear", Theme.SIDEBAR);
        JButton search = button("Search", Theme.ACCENT);
        clear.addActionListener(e -> clearSearch());
        search.addActionListener(e -> search());
        actions.add(clear);
        actions.add(search);
        form.add(actions, BorderLayout.SOUTH);
        return form;
    }

    private JPanel labeledField(String text, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(label(text, 12, Font.BOLD), BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void styleField(JTextField text) {
        text.setFont(new Font("SansSerif", Font.PLAIN, 14));
        text.setForeground(Theme.TEXT);
        text.setBackground(Theme.CARD);
        text.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        text.setPreferredSize(new Dimension(100, 32));
        text.setMinimumSize(new Dimension(40, 32));
    }

    private JLabel label(String text, int size, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Theme.TEXT);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Apply the current search controls.
    private void search() {
        SearchCatalog.SearchField selected = switch (field.getSelectedIndex()) {
            case 1 -> SearchCatalog.SearchField.AUTHOR;
            case 2 -> SearchCatalog.SearchField.ISBN;
            default -> SearchCatalog.SearchField.TITLE;
        };
        if (selected == SearchCatalog.SearchField.ISBN && query.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Enter an ISBN to search.",
                "Search Catalog", JOptionPane.WARNING_MESSAGE);
            return;
        }
        activeField = selected;
        activeQuery = query.getText().trim();
        activeGenre = genre.getText().trim();
        activeFormat = format.getSelectedIndex() == 0 ? null : (String) format.getSelectedItem();
        refreshResults();
    }

    private void clearSearch() {
        field.setSelectedIndex(0);
        query.setText("");
        genre.setText("");
        format.setSelectedIndex(0);
        search();
    }

    // Re-run the last applied search against the current database.
    public void refreshResults() {
        results.removeAll();
        try {
            List<Book> books = catalog.searchBooks(activeField, activeQuery, activeGenre, activeFormat);
            count.setText(books.size() + (books.size() == 1 ? " matching book" : " matching books"));
            for (Book book : books) {
                results.add(new BookCard(book));
                results.add(Box.createVerticalStrut(12));
            }
            if (books.isEmpty()) {
                results.add(label("No matching books. Try a different search or filter.", 14, Font.PLAIN));
            }
        } catch (SQLException e) {
            count.setText("Search unavailable");
            results.add(label("Unable to search your collection.", 14, Font.PLAIN));
            JOptionPane.showMessageDialog(this, e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        results.add(Box.createVerticalGlue());
        results.revalidate();
        results.repaint();
        results.scrollRectToVisible(new Rectangle(0, 0, 1, 1));
    }

    // Keep cards within the viewport when the window is resized.
    private static class ResultsPanel extends JPanel implements Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 16; }
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, visible.height - 16);
        }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
