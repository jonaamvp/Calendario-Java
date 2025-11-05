package com.calendarapp;

import com.calendarapp.ui.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point for Calendar App
 * Run: javac -d out src/com/calendarapp/*.java src/com/calendarapp/*/*.java && java -cp out com.calendarapp.Main
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}
