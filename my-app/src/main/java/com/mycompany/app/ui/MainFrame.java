
package com.mycompany.app.ui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainFrame extends JFrame {

    public MainFrame() {

        // Set up the main window
        setTitle("Kollekt");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Load the application logo
        JLabel title = new JLabel("Kollekt", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        URL logoURL = getClass().getResource("/images/Kollekt_logo.png");

        if (logoURL != null) {
            ImageIcon logo = new ImageIcon(logoURL);

            Image scaledLogo = logo.getImage().getScaledInstance(
                260, -1, Image.SCALE_SMOOTH
            );

            title.setIcon(new ImageIcon(scaledLogo));
            title.setText("");
        }

        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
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
            "Welcome to Kollekt!",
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
}
