package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class Bishop extends Piece {
    public Bishop(Color color) { super(color, PieceType.BISHOP); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♗" : "♝";
    }
}
