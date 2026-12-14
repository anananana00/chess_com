package ru.chess.gui;

import ru.chess.game.GameEngine;
import ru.chess.model.*;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/** Главное окно. Отвечает за компоновку и связь панели с игровым движком. */
public class ChessWindow extends JFrame {
    private final GameEngine game = new GameEngine();
    private final JLabel statusLabel = new JLabel("Ход белых", SwingConstants.CENTER);
    private final ChessBoardPanel boardPanel = new ChessBoardPanel(game, this::refreshStatus);

    public ChessWindow() {
        super("Шахматы — Java OOP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(12,8,4,8));
        add(statusLabel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        JButton newGame = new JButton("Новая игра");
        newGame.addActionListener(e -> {
            game.newGame();
            boardPanel.clearSelection();
            boardPanel.repaint();
            refreshStatus();
        });
        JPanel bottom = new JPanel();
        bottom.add(newGame);
        add(bottom, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(560, 640));
        setSize(680, 760);
        setLocationRelativeTo(null);
        refreshStatus();
    }

    private void refreshStatus() {
        String text = switch (game.getStatus()) {
            case ACTIVE -> game.getTurn() == Color.WHITE ? "Ход белых" : "Ход чёрных";
            case CHECK -> (game.getTurn() == Color.WHITE ? "Белые" : "Чёрные") + " — шах!";
            case WHITE_WON -> "Мат! Победили белые.";
            case BLACK_WON -> "Мат! Победили чёрные.";
            case DRAW -> "Пат! Ничья.";
        };
        statusLabel.setText(text);
    }
}
