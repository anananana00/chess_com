package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class Pawn extends Piece {
    public Pawn(Color color) { super(color, PieceType.PAWN); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♙" : "♟";
    }
}
