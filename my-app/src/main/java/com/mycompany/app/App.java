package com.mycompany.app;

import java.io.IOException;
import java.sql.SQLException;

import com.mycompany.app.model.Ebook;
import com.mycompany.app.model.Physical;
import com.mycompany.app.model.UpdateOnline;
import com.mycompany.app.ui.MainFrame;

import com.mycompany.app.ui.MainFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        System.out.println("Kollekt - Online Book Lookup & Database Test");
        SwingUtilities.invokeLater(() -> {
            MainFrame gui = new MainFrame();
            gui.setVisible(true);
        });
    }
}