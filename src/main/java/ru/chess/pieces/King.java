package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class King extends Piece {
    public King(Color color) { super(color, PieceType.KING); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♔" : "♚";
    }
}
