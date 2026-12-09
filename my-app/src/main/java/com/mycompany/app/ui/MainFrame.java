package com.mycompany.app.ui;

import com.mycompany.app.model.Book;
import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final BookshelfPanel bookshelfPanel;
    private final EditBookPanel editBookPanel;
    private final SearchCatalogPanel searchCatalogPanel;

    private JButton bookshelfButton;
    private JButton searchButton;
    private JButton addBookButton;

    public MainFrame() {

        // Main window settings
        setTitle("Kollekt");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create the sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Create the application pages
        contentPanel.setBackground(Theme.BACKGROUND);

        bookshelfPanel = new BookshelfPanel(this::openEditPage);
        editBookPanel = new EditBookPanel(
            this::finishEdit,
            () -> showPage("bookshelf", bookshelfButton)
        );
        contentPanel.add(editBookPanel, "edit");

        contentPanel.add(
            bookshelfPanel,
            "bookshelf"
        );

        searchCatalogPanel = new SearchCatalogPanel();
        contentPanel.add(searchCatalogPanel, "search");

        contentPanel.add(
            new AddBookPanel(() -> {
                bookshelfPanel.refreshBooks();
                showPage("bookshelf", bookshelfButton);
             }),
            "add"
        );

        add(contentPanel, BorderLayout.CENTER);

        // Open the bookshelf by default
        showPage("bookshelf", bookshelfButton);
    }

    private void openEditPage(Book book) {
        editBookPanel.loadBook(book);
        showPage("edit", bookshelfButton);
    }

    private void finishEdit() {
        bookshelfPanel.refreshBooks();
        showPage("bookshelf", bookshelfButton);
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        // Load the original Kollekt logo
        JLabel logoLabel = new JLabel("Kollekt");
        logoLabel.setFont(new Font("Serif", Font.BOLD, 28));
        logoLabel.setForeground(Theme.TEXT);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        URL logoURL = getClass().getResource(
            "/images/Kollekt_logo.png"
        );

        if (logoURL != null) {
            ImageIcon logo = new ImageIcon(logoURL);

            Image scaledLogo = logo.getImage().getScaledInstance(
                190, -1, Image.SCALE_SMOOTH
            );

            logoLabel.setIcon(new ImageIcon(scaledLogo));
            logoLabel.setText("");
        }

        sidebar.add(logoLabel);
        sidebar.add(Box.createVerticalStrut(35));

        // Navigation buttons
        bookshelfButton = createNavButton("My Bookshelf");
        searchButton = createNavButton("Search Catalog");
        addBookButton = createNavButton("Add Book");

        sidebar.add(bookshelfButton);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(searchButton);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(addBookButton);

        // Navigation actions
        bookshelfButton.addActionListener(e ->
            showPage("bookshelf", bookshelfButton)
        );

        searchButton.addActionListener(e ->
            showPage("search", searchButton)
        );

        addBookButton.addActionListener(e ->
            showPage("add", addBookButton)
        );

        // Push footer to the bottom
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Your personal bookshelf");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(Theme.TEXT);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(footer);

        return sidebar;
    }

    private JButton createNavButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Theme.TEXT);
        button.setBackground(Theme.SIDEBAR);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        );

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 48)
        );

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JPanel createPage(String heading, String message) {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(Theme.BACKGROUND);

        page.setBorder(
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // Page heading
        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Theme.TEXT);

        page.add(title, BorderLayout.NORTH);

        // Temporary page content
        JPanel placeholder = new JPanel(new GridBagLayout());
        placeholder.setBackground(Theme.CARD);

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );
        messageLabel.setForeground(Theme.TEXT);

        placeholder.add(messageLabel);

        page.add(placeholder, BorderLayout.CENTER);

        return page;
    }

    private void showPage(String page, JButton selectedButton) {

        // Switch the displayed page
        cardLayout.show(contentPanel, page);

        if ("search".equals(page)) {
            searchCatalogPanel.refreshResults();
        }

        // Reset navigation colors
        bookshelfButton.setBackground(Theme.SIDEBAR);
        searchButton.setBackground(Theme.SIDEBAR);
        addBookButton.setBackground(Theme.SIDEBAR);

        // Highlight the selected page
        selectedButton.setBackground(Theme.SELECTED);
    }
}
