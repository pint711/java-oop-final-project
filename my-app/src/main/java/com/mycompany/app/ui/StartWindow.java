
package com.mycompany.app.ui;

import javax.swing.SwingUtilities;

public class StartWindow {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Theme.apply();
            MainFrame window = new MainFrame();
            window.setVisible(true);
        });
    }
}
