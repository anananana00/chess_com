package ru.chess.pieces;

import ru.chess.model.Color;
import ru.chess.model.PieceType;

public final class Knight extends Piece {
    public Knight(Color color) { super(color, PieceType.KNIGHT); }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "♘" : "♞";
    }
}
