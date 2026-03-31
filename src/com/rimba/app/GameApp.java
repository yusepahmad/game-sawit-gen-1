package com.rimba.app;

import com.rimba.core.GameController;

import javax.swing.SwingUtilities;

public class GameApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameController().start());
    }
}
