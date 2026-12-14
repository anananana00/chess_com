package ru.chess.gui;

import ru.chess.game.GameEngine;
import ru.chess.model.*;
import ru.chess.pieces.Piece;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;


/** Рисует доску и переводит клики пользователя в команды игровому движку. */
public class ChessBoardPanel extends JPanel {
    private final GameEngine game;
    private final Runnable onStateChanged;
    private Position selected;
    private List<Move> availableMoves = List.of();
    private final JButton[][] squares = new JButton[8][8];

    public ChessBoardPanel(GameEngine game, Runnable onStateChanged) {
        this.game = game;
        this.onStateChanged = onStateChanged;
        setLayout(new GridLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) {
            final int row=r, col=c;
            JButton button = new JButton();
            button.setFocusable(false);
            button.setMargin(new Insets(0,0,0,0));
            button.setFont(new Font("DejaVu Sans", Font.PLAIN, 42));
            button.addActionListener(e -> handleClick(new Position(row,col)));
            squares[r][c]=button;
            add(button);
        }
        refresh();
    }

    private void handleClick(Position position) {
        Piece clicked = game.getBoard().getPiece(position);
        if (selected == null) {
            if (clicked != null && clicked.getColor() == game.getTurn()) {
                selected = position;
                availableMoves = game.getLegalMoves(position);
            }
        } else {
            Move chosen = availableMoves.stream().filter(m -> m.to().equals(position)).findFirst().orElse(null);
            if (chosen != null) {
                if (chosen.promotion() != null) {
                    PieceType type = choosePromotion();
                    if (type == null) { refresh(); return; }
                    chosen = new Move(chosen.from(), chosen.to(), type);
                }
                game.makeMove(chosen);
                selected = null;
                availableMoves = List.of();
                onStateChanged.run();
            } else if (clicked != null && clicked.getColor() == game.getTurn()) {
                selected = position;
                availableMoves = game.getLegalMoves(position);
            } else {
                selected = null;
                availableMoves = List.of();
            }
        }
        refresh();
    }

    private PieceType choosePromotion() {
        String[] options = {"Ферзь", "Ладья", "Слон", "Конь"};
        int answer = JOptionPane.showOptionDialog(this, "Выберите фигуру для превращения:",
                "Превращение пешки", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        return switch (answer) {
            case 0 -> PieceType.QUEEN;
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> null;
        };
    }

    public void clearSelection() {
        selected = null;
        availableMoves = List.of();
    }

    private boolean hasAvailableMove(int row, int col) {
        Position target = new Position(row, col);
        return availableMoves.stream().anyMatch(move -> move.to().equals(target));
    }

    private void refresh() {
        Board board = game.getBoard();
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) {
            JButton button = squares[r][c];
            Piece piece = board.getPiece(new Position(r,c));
            button.setText(piece == null ? "" : piece.getSymbol());
            Color base = (r+c)%2==0 ? new Color(238,238,210) : new Color(115, 86, 60);
            if (selected != null && selected.row()==r && selected.col()==c) base = new Color(246,246,105);
            else if (hasAvailableMove(r, c))
                base = new Color(237, 180, 123);
            button.setBackground(base);
            button.setOpaque(true);
            button.setBorderPainted(false);
        }
    }
}
