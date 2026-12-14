package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class Queen extends Piece {
    public Queen(Color color) { super(color, PieceType.QUEEN); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♕" : "♛";
    }
}
