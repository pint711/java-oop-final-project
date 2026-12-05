
package com.mycompany.app.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public final class Theme {

    // Main application colors
    public static final Color BACKGROUND = Color.decode("#FFF8EF");
    public static final Color SIDEBAR = Color.decode("#F4D8BE");
    public static final Color SELECTED = Color.decode("#C9BDD9");
    public static final Color ACCENT = Color.decode("#DFA477");
    public static final Color CARD = Color.decode("#FFFCF8");
    public static final Color TEXT = Color.decode("#514039");

    // Additional styling colors
    public static final Color MUTED = Color.decode("#786358");
    public static final Color BORDER = Color.decode("#E7D5C4");

    // Book format colors
    public static final Color PHYSICAL = SIDEBAR;
    public static final Color EBOOK = SELECTED;
    public static final Color AUDIOBOOK = ACCENT;

    private Theme() {
    }

    // Application-wide tooltip styling
    public static void apply() {

        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);

        UIManager.put(
            "ToolTip.font",
            new Font("SansSerif", Font.PLAIN, 12)
        );

        UIManager.put(
            "ToolTip.border",
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            )
        );
    }

    // Reusable custom scrollbar
    public static void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(BACKGROUND);

        JScrollBar scrollbar = scrollPane.getVerticalScrollBar();

        scrollbar.setPreferredSize(new Dimension(10, 0));
        scrollbar.setUnitIncrement(16);

        scrollbar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = SELECTED;
                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createInvisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createInvisibleButton();
            }

            private JButton createInvisibleButton() {

                JButton button = new JButton();

                Dimension zero = new Dimension(0, 0);

                button.setPreferredSize(zero);
                button.setMinimumSize(zero);
                button.setMaximumSize(zero);

                return button;
            }

            @Override
            protected void paintTrack(
                Graphics g,
                JComponent c,
                Rectangle bounds
            ) {

                g.setColor(BACKGROUND);

                g.fillRect(
                    bounds.x,
                    bounds.y,
                    bounds.width,
                    bounds.height
                );
            }

            @Override
            protected void paintThumb(
                Graphics g,
                JComponent c,
                Rectangle bounds
            ) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                    isThumbRollover()
                        ? ACCENT
                        : SELECTED
                );

                g2.fillRoundRect(
                    bounds.x + 2,
                    bounds.y + 2,
                    Math.max(0, bounds.width - 4),
                    Math.max(0, bounds.height - 4),
                    8,
                    8
                );

                g2.dispose();
            }
        });
    }
}
