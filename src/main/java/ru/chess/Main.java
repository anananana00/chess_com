package ru.chess;

import ru.chess.gui.ChessWindow;

import javax.swing.SwingUtilities;

/** Точка входа: здесь только запуск графического приложения. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessWindow().setVisible(true));
    }
}
