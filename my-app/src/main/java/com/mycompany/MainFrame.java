package com.mycompany;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {

        // Set up the main window
        setTitle("Library Management");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use BorderLayout to organize the window
        setLayout(new BorderLayout());

        // Create a title
        JLabel title = new JLabel("Library Management System");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Create a panel for navigation buttons
        JPanel navigationPanel = new JPanel();
        navigationPanel.setLayout(new GridLayout(3, 1, 10, 10));

        // Create buttons
        JButton catalogButton = new JButton("Book Catalog");
        JButton searchButton = new JButton("Search Books");
        JButton collectionButton = new JButton("My Collection");

        // Add buttons to navigation panel
        navigationPanel.add(catalogButton);
        navigationPanel.add(searchButton);
        navigationPanel.add(collectionButton);

        add(navigationPanel, BorderLayout.WEST);

        // Create the main content area
        JLabel welcomeLabel = new JLabel(
            "Welcome to your Library!",
            SwingConstants.CENTER
        );

        add(welcomeLabel, BorderLayout.CENTER);

        // Add button actions
        catalogButton.addActionListener(e -> {
            welcomeLabel.setText("Book Catalog - Coming Soon");
        });

        searchButton.addActionListener(e -> {
            welcomeLabel.setText("Search Books - Coming Soon");
        });

        collectionButton.addActionListener(e -> {
            welcomeLabel.setText("My Collection - Coming Soon");
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame window = new MainFrame();
            window.setVisible(true);
        });
    }
}