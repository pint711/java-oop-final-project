
package com.mycompany.app.ui;

import javax.swing.SwingUtilities;

public class StartWindow {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MainFrame window = new MainFrame();
            window.setVisible(true);
        });
    }
}
