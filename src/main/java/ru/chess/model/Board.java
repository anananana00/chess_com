package ru.chess.model;

import ru.chess.pieces.*;

public class Board {
    private final Piece[][] cells = new Piece[8][8];

    public Board() { setupInitialPosition(); }

    private Board(boolean empty) { }

    public Piece getPiece(Position p) { return cells[p.row()][p.col()]; }
    public void setPiece(Position p, Piece piece) { cells[p.row()][p.col()] = piece; }

    public Board copy() {
        Board copy = new Board(true);
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                copy.cells[r][c] = cells[r][c] == null ? null : cells[r][c].copy();
        return copy;
    }

    public void setupInitialPosition() {
        for (int c = 0; c < 8; c++) {
            cells[1][c] = new Pawn(Color.BLACK);
            cells[6][c] = new Pawn(Color.WHITE);
        }
        Piece[] back = {new Rook(Color.BLACK), new Knight(Color.BLACK),
                new Bishop(Color.BLACK), new Queen(Color.BLACK),
                new King(Color.BLACK), new Bishop(Color.BLACK),
                new Knight(Color.BLACK), new Rook(Color.BLACK)};
        Piece[] white = {new Rook(Color.WHITE), new Knight(Color.WHITE),
                new Bishop(Color.WHITE), new Queen(Color.WHITE),
                new King(Color.WHITE), new Bishop(Color.WHITE),
                new Knight(Color.WHITE), new Rook(Color.WHITE)};
        for (int c = 0; c < 8; c++) {
            cells[0][c] = back[c];
            cells[7][c] = white[c];
        }
    }

    public Position findKing(Color color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = cells[r][c];
                if (p != null && p.getColor() == color && p.getType() == PieceType.KING)
                    return new Position(r, c);
            }
        throw new IllegalStateException("На доске отсутствует король " + color);
    }
}
