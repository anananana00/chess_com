package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class Rook extends Piece {
    public Rook(Color color) { super(color, PieceType.ROOK); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♖" : "♜";
    }
}
