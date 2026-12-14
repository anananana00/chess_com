package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

/** Общая абстракция фигуры. Конкретные фигуры задают свой тип и символ. */
public abstract class Piece {
    private final Color color;
    private final PieceType type;

    protected Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color getColor() { return color; }
    public PieceType getType() { return type; }
    public abstract String getSymbol();

    public Piece copy() {
        return switch (type) {
            case KING -> new King(color);
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            case PAWN -> new Pawn(color);
        };
    }
}
